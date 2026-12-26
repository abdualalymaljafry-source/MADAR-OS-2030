import pathlib
import sys
import tempfile
import unittest
import zipfile

ROOT=pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/"scripts"))
from check_starter_content import check, validate, SOURCE, PATH, SECTIONS

class StarterContentTests(unittest.TestCase):
    def setUp(self):
        self.raw=SOURCE.read_bytes()
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.apk=pathlib.Path(self.temp.name)/"fixture.apk"

    def test_all_nine_real_sections(self):
        report=check(SOURCE)
        self.assertEqual(set(report["sections"]),SECTIONS)
        self.assertGreaterEqual(report["cards"],45)
        self.assertTrue(all(n>=5 for n in report["sections"].values()))

    def test_empty_rejected(self):
        with self.assertRaises(ValueError):validate(b"MADAR_STARTER_V1\n")

    def test_missing_section_rejected(self):
        raw=b"\n".join(x for x in self.raw.splitlines() if not x.startswith(b"BASIRA\t"))+b"\n"
        with self.assertRaises(ValueError):validate(raw)

    def test_duplicate_rejected(self):
        with self.assertRaises(ValueError):validate(self.raw+self.raw.splitlines()[1]+b"\n")

    def test_actual_content_in_apk(self):
        with zipfile.ZipFile(self.apk,"w") as z:z.writestr(PATH,self.raw)
        self.assertTrue(check(SOURCE,self.apk)["apk_verified"])

    def test_missing_asset_in_apk(self):
        with zipfile.ZipFile(self.apk,"w") as z:z.writestr("classes.dex",b"fixture")
        with self.assertRaises(ValueError):check(SOURCE,self.apk)

    def test_changed_asset_in_apk(self):
        with zipfile.ZipFile(self.apk,"w") as z:z.writestr(PATH,self.raw+b"\n")
        with self.assertRaises(ValueError):check(SOURCE,self.apk)

    def test_locked_export(self):
        import subprocess
        result=subprocess.run([sys.executable,str(ROOT/"scripts/check_recovery_readiness.py")],capture_output=True)
        self.assertNotEqual(result.returncode,0)
        self.assertIn(b"APK export blocked",result.stderr)

if __name__=="__main__":unittest.main()
