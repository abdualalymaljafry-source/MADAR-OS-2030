import copy
import hashlib
import json
import os
import shutil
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

class ExportGateTests(unittest.TestCase):
    """Exercise the full shell export flow using synthetic APK/tool output."""
    def verify(self, minimum, package="com.madar.os", target="36", signature=True):
        with tempfile.TemporaryDirectory() as tmp:
            base = pathlib.Path(tmp)
            for directory in ("scripts", "config", "app/build/outputs/apk/debug", "sdk/build-tools/36.0.0"):
                (base / directory).mkdir(parents=True)
            for filename in ("circleci_verify_apk.sh", "check_release_size.py", "check_starter_content.py", "check_recovery_readiness.py"):
                shutil.copyfile(ROOT / "scripts" / filename, base / "scripts" / filename)
            shutil.copyfile(ROOT / "config/release-budget.json", base / "config/release-budget.json")
            shutil.copyfile(ROOT / "config/content-inventory.json", base / "config/content-inventory.json")
            readiness = json.loads((ROOT / "config/recovery-readiness.json").read_text())
            # Synthetic test-only evidence for exercising later export checks.
            for row in readiness["gates"]:
                row["passed"] = True
                row["evidence"] = "synthetic test fixture, not release evidence"
            (base / "config/recovery-readiness.json").write_text(json.dumps(readiness))
            starter = ROOT / "app/src/main/assets/content/starter-v1.tsv"
            starter_target = base / "app/src/main/assets/content/starter-v1.tsv"
            starter_target.parent.mkdir(parents=True)
            shutil.copyfile(starter, starter_target)
            with zipfile.ZipFile(base / "app/build/outputs/apk/debug/app-debug.apk", "w") as apk:
                apk.writestr("assets/content/starter-v1.tsv", starter.read_bytes())
                apk.writestr("AndroidManifest.xml", b"synthetic")
                apk.writestr("classes.dex", b"synthetic")
                for abi in POLICY["supported_native_abis_if_present"]:
                    apk.writestr(f"lib/{abi}/libfixture.so", b"synthetic")
            tools = base / "sdk/build-tools/36.0.0"
            (tools / "apksigner").write_text("#!/bin/sh\necho 'Verifies'\nexit " + ("0" if signature else "1") + "\n")
            (tools / "aapt2").write_text("#!/bin/sh\ncat <<'REPORT'\n" + f"package: name='{package}' versionCode='4' versionName='0.4.0-recovery'\n{minimum}\ntargetSdkVersion:'{target}'\nREPORT\n")
            for path in tools.iterdir():
                path.chmod(0o755)
            # CircleCI sources BASH_ENV for every noninteractive bash, overriding
            # the fixture SDK with the real SDK if inherited. Isolate the mock.
            env = {**os.environ, "ANDROID_SDK_ROOT": str(base / "sdk")}
            env.pop("BASH_ENV", None)
            env.pop("ENV", None)
            result = subprocess.run(["bash", "scripts/circleci_verify_apk.sh"], cwd=base, env=env, capture_output=True)
            exported = (base / "verified-artifacts/MADAR-OS-2030-v0.4-recovery-debug.apk").exists()
            self.assertEqual(result.returncode == 0, exported, result.stdout.decode() + result.stderr.decode())
            if minimum in ("minSdkVersion:'26'", "sdkVersion:'26'") and package == "com.madar.os" and target == "36" and signature:
                self.assertTrue(exported, result.stdout.decode() + result.stderr.decode())
            return exported

    def test_aapt2_modern_min_sdk(self):
        self.assertTrue(self.verify("minSdkVersion:'26'"))

    def test_aapt2_legacy_min_sdk(self):
        self.assertTrue(self.verify("sdkVersion:'26'"))

    def test_reject_wrong_min_sdk(self):
        self.assertFalse(self.verify("minSdkVersion:'25'"))

    def test_reject_wrong_target_sdk(self):
        self.assertFalse(self.verify("minSdkVersion:'26'", target="35"))

    def test_reject_wrong_identity(self):
        self.assertFalse(self.verify("minSdkVersion:'26'", package="other.app"))

    def test_reject_signature_failure(self):
        self.assertFalse(self.verify("minSdkVersion:'26'", signature=False))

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
