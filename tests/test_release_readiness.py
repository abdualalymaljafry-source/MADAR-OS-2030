import copy
import hashlib
import json
import pathlib
import subprocess
import sys
import tempfile
import unittest
import warnings
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
from check_release_size import inspect_apk
from verify_data_pack import validate_manifest, verify_payload, verify_signature, reject_duplicate_keys

POLICY = json.loads((ROOT / "config/release-budget.json").read_text())
HOST = "assets.example.invalid"

class SizeTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.path = pathlib.Path(self.tmp.name) / "fixture.zip"

    def fixture(self, extras=()):
        with zipfile.ZipFile(self.path, "w", compression=zipfile.ZIP_DEFLATED) as out:
            out.writestr("AndroidManifest.xml", b"synthetic")
            out.writestr("classes.dex", b"synthetic")
            for name, data in extras:
                out.writestr(name, data)
        return self.path

    def test_size_budget(self):
        self.assertEqual(sum(POLICY["category_targets_bytes"].values()), 80_000_000)
        self.assertEqual(POLICY["engineering_target_bytes"] + POLICY["reserve_bytes"], 100_000_000)

    def test_basic(self):
        self.assertTrue(inspect_apk(self.fixture(), POLICY)["passed"])

    def test_oversized(self):
        policy = copy.deepcopy(POLICY)
        policy["universal_apk_hard_limit_bytes"] = 1
        self.assertIn("APK exceeds hard byte limit", inspect_apk(self.fixture(), policy)["errors"])

    def test_archive_traversal(self):
        self.assertFalse(inspect_apk(self.fixture([("../escape", b"x")]), POLICY)["passed"])

    def test_duplicate(self):
        with warnings.catch_warnings():
            warnings.simplefilter("ignore")
            path = self.fixture([("classes.dex", b"duplicate")])
        self.assertFalse(inspect_apk(path, POLICY)["passed"])

    def test_model_rejected(self):
        self.assertFalse(inspect_apk(self.fixture([("assets/large.onnx", b"x")]), POLICY)["passed"])

    def test_partial_abi_rejected(self):
        self.assertFalse(inspect_apk(self.fixture([("lib/arm64-v8a/libfoo.so", b"x")]), POLICY)["passed"])

    def test_four_native_abis(self):
        abis = ("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        self.assertEqual(set(POLICY["supported_native_abis_if_present"]), set(abis))
        self.assertTrue(inspect_apk(self.fixture([(f"lib/{abi}/libfoo.so", b"x") for abi in abis]), POLICY)["passed"])

    def test_arm_only_abi_rejected(self):
        self.assertFalse(inspect_apk(self.fixture([(f"lib/{abi}/libfoo.so", b"x") for abi in ("arm64-v8a", "armeabi-v7a")]), POLICY)["passed"])

    def test_unexpected_abi_rejected(self):
        abis = (*POLICY["supported_native_abis_if_present"], "unexpected")
        self.assertFalse(inspect_apk(self.fixture([(f"lib/{abi}/libfoo.so", b"x") for abi in abis]), POLICY)["passed"])

    def test_invalid_archive(self):
        self.path.write_bytes(b"invalid")
        with self.assertRaises(zipfile.BadZipFile):
            inspect_apk(self.path, POLICY)

class PackTests(unittest.TestCase):
    def manifest(self):
        return {"schema": 1, "sequence": 1, "packs": [{"id":"demo","kind":"product_catalog","version":1,"url":"https://"+HOST+"/demo.json","bytes":2,"sha256":hashlib.sha256(b"{}").hexdigest(),"filename":"demo.json","license":"TEST ONLY","source":"https://example.invalid/source","min_app_version":1}]}

    def test_valid(self):
        self.assertEqual(list(validate_manifest(self.manifest(), {HOST})), ["demo"])

    def test_forbidden_executable(self):
        m = self.manifest()
        m["packs"][0]["filename"] = "demo.apk"
        with self.assertRaises(ValueError):
            validate_manifest(m, {HOST})

    def test_reject_untrusted_host(self):
        m = self.manifest()
        m["packs"][0]["url"] = "https://example.invalid/demo.json"
        with self.assertRaises(ValueError):
            validate_manifest(m, {HOST})

    def test_reject_http(self):
        m = self.manifest()
        m["packs"][0]["url"] = "http://"+HOST+"/demo.json"
        with self.assertRaises(ValueError):
            validate_manifest(m, {HOST})

    def test_reject_duplicate_pack(self):
        m = self.manifest()
        m["packs"].append(m["packs"][0])
        with self.assertRaises(ValueError):
            validate_manifest(m, {HOST})

    def test_duplicate_json_key(self):
        with self.assertRaises(ValueError):
            json.loads('{"schema":1,"schema":2}', object_pairs_hook=reject_duplicate_keys)

    def test_payload_integrity(self):
        row = self.manifest()["packs"][0]
        with tempfile.TemporaryDirectory() as tmp:
            path = pathlib.Path(tmp) / "demo.json"
            path.write_bytes(b"{}")
            verify_payload(row, path)
            path.write_bytes(b"[]")
            with self.assertRaises(ValueError):
                verify_payload(row, path)

    def test_real_ed25519_and_tamper(self):
        with tempfile.TemporaryDirectory() as tmp:
            base = pathlib.Path(tmp)
            key, pub, data, sig = (base / name for name in ("key.pem", "pub.pem", "catalog.json", "catalog.sig"))
            data.write_text(json.dumps(self.manifest()))
            subprocess.run(["openssl", "genpkey", "-algorithm", "ED25519", "-out", str(key)], check=True, capture_output=True)
            subprocess.run(["openssl", "pkey", "-in", str(key), "-pubout", "-out", str(pub)], check=True, capture_output=True)
            subprocess.run(["openssl", "pkeyutl", "-sign", "-inkey", str(key), "-rawin", "-in", str(data), "-out", str(sig)], check=True, capture_output=True)
            verify_signature(data, sig, pub)
            cmd = [sys.executable,str(ROOT / "scripts/verify_data_pack.py"), str(data), str(sig), str(pub), "--host", HOST, "--min-sequence", "2", "--app-version", "1"]
            replay = subprocess.run(cmd, capture_output=True)
            self.assertNotEqual(replay.returncode, 0)
            self.assertIn(b"replay", replay.stdout)
            data.write_text("{}")
            with self.assertRaises(ValueError):
                verify_signature(data, sig, pub)

if __name__ == "__main__":
    unittest.main()
