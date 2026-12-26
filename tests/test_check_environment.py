import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("environment", Path(__file__).resolve().parents[1] / "scripts/check_environment.py")
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)

class CheckEnvironmentTests(unittest.TestCase):
    def test_missing_tools_are_not_ready(self):
        report = mod.probe({}, lambda _: None)
        self.assertFalse(report["android_tooling_present"])
        self.assertIn("jdk_compiler", report["missing"])

    def test_runtime_is_not_full_jdk(self):
        report = mod.probe({}, lambda x: "/bin/java" if x == "java" else None)
        self.assertTrue(report["checks"]["java_runtime"])
        self.assertFalse(report["checks"]["jdk_compiler"])

    def test_sdk_presence_without_binaries_is_not_ready(self):
        with tempfile.TemporaryDirectory() as d:
            report = mod.probe({"ANDROID_HOME": d}, lambda _: "/bin/tool")
            self.assertTrue(report["checks"]["android_sdk"])
            self.assertFalse(report["checks"]["android_platform"])
            self.assertFalse(report["android_tooling_present"])

    def test_existing_gradle_home(self):
        with tempfile.TemporaryDirectory() as d:
            path = Path(d) / "bin/gradle"
            path.parent.mkdir()
            path.touch()
            report = mod.probe({"GRADLE_HOME": d}, lambda _: None)
            self.assertTrue(report["checks"]["gradle_available"])

    def test_android_tooling_presence(self):
        with tempfile.TemporaryDirectory() as d:
            for rel in ("platforms/android-36/android.jar", "build-tools/36.0.0/aapt2", "build-tools/36.0.0/apksigner", "platform-tools/adb"):
                p = Path(d) / rel
                p.parent.mkdir(parents=True, exist_ok=True)
                p.touch()
            report = mod.probe({"ANDROID_SDK_ROOT": d}, lambda _: "/bin/tool")
            self.assertTrue(report["android_tooling_present"])
            self.assertIn("android-36", report["platforms"])
            self.assertEqual(report["missing"], [])

if __name__ == "__main__":
    unittest.main()
