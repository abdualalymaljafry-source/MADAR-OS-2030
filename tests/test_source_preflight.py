import importlib.util
import pathlib
import unittest
from unittest.mock import patch

path = pathlib.Path(__file__).resolve().parents[1] / "scripts/source_preflight.py"
spec = importlib.util.spec_from_file_location("preflight", path)
preflight = importlib.util.module_from_spec(spec)
spec.loader.exec_module(preflight)

class ManifestTests(unittest.TestCase):
    def entries(self):
        return [{"repository": f"owner/repo{i}", "sha": "a"*40} for i in range(12)]

    def test_valid(self):
        rows = self.entries()
        self.assertEqual(preflight.validate_manifest(rows), rows)

    def test_seven_supplemental_sources(self):
        rows = self.entries()[:7]
        self.assertEqual(preflight.validate_manifest(rows, 7), rows)
        with self.assertRaises(ValueError):
            preflight.validate_manifest(rows)

    def test_nineteen_combined_sources(self):
        rows = self.entries() + [{"repository": f"extra/repo{i}", "sha": "b"*40} for i in range(7)]
        self.assertEqual(preflight.validate_manifest(rows, 19), rows)

    def test_unsupported_count(self):
        with self.assertRaises(ValueError):
            preflight.validate_manifest([], 0)

    def test_invalid_count(self):
        with self.assertRaises(ValueError):
            preflight.validate_manifest(self.entries()[:-1])

    def test_duplicate_case_insensitive(self):
        rows = self.entries()
        rows[-1]["repository"] = "OWNER/REPO0"
        with self.assertRaises(ValueError):
            preflight.validate_manifest(rows)

    def test_path_traversal(self):
        for invalid in ("../repo", "owner/..", "owner/repo/extra", "https://github.com/a/b"):
            rows = self.entries()
            rows[0]["repository"] = invalid
            with self.subTest(invalid=invalid), self.assertRaises(ValueError):
                preflight.validate_manifest(rows)

    def test_invalid_sha(self):
        for invalid in ("main", "a"*39, "g"*40, "A"*40):
            rows = self.entries()
            rows[0]["sha"] = invalid
            with self.subTest(invalid=invalid), self.assertRaises(ValueError):
                preflight.validate_manifest(rows)

    def test_mismatched_sha_fails(self):
        with patch.object(preflight, "git", return_value="b"*40):
            result = preflight.process(self.entries()[0], pathlib.Path("/tmp"), False)
        self.assertEqual(result["status"], "failed")
        self.assertIn("SHA mismatch", result["error"])

    def test_bad_submodule_path(self):
        rows = self.entries()
        rows[0]["submodules"] = [{"path": "../escape", "repository": "owner/sub", "sha": "b"*40}]
        with self.assertRaises(ValueError):
            preflight.validate_manifest(rows)

    def test_declared_submodule_pin_mismatch_fails(self):
        declared = [{"path": "sub", "repository": "owner/sub", "sha": "b"*40}]
        with self.assertRaises(ValueError):
            preflight.verify_submodules(pathlib.Path("/tmp"), ["160000 "+"c"*40+" 0\tsub"], declared, False)

    def test_gitlink_fails_closed(self):
        with patch.object(preflight, "git", side_effect=["a"*40, "", "160000 x 0\tsubmodule"]):
            result = preflight.process(self.entries()[0], pathlib.Path("/tmp"), False)
        self.assertEqual(result["status"], "failed")
        self.assertIn("submodule", result["error"])

if __name__ == "__main__":
    unittest.main()
