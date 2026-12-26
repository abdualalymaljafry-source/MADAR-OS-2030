import copy
import json
import pathlib
import sys
import tempfile
import unittest
import zipfile

ROOT=pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/"scripts"))
from check_starter_content import (check, validate, SOURCE, PATH, SECTIONS,
    INVENTORY, content_inventory, verify_inventory, require_runtime)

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

    def test_inventory_matches_actual_asset(self):
        expected=json.loads(INVENTORY.read_text(encoding="utf-8"))
        actual=content_inventory(self.raw)
        verify_inventory(actual,expected)
        self.assertEqual(sum(actual["section_bytes"].values())+actual["header_bytes"],actual["bytes"])
        self.assertEqual(sum(actual["kinds"].values()),actual["cards"])
        self.assertEqual(sum(sum(counts.values()) for counts in actual["section_kinds"].values()),actual["cards"])

    def test_inventory_rejects_stale_count(self):
        expected=json.loads(INVENTORY.read_text(encoding="utf-8"))
        expected["content"]["cards"]+=1
        with self.assertRaisesRegex(ValueError,"Content inventory stale"):
            verify_inventory(content_inventory(self.raw),expected)

    def test_inventory_rejects_same_count_edited_text(self):
        expected=json.loads(INVENTORY.read_text(encoding="utf-8"))
        lines=self.raw.decode("utf-8").splitlines()
        fields=lines[1].split("\t")
        fields[3]+="!"
        lines[1]="\t".join(fields)
        edited=("\n".join(lines)+"\n").encode("utf-8")
        self.assertEqual(content_inventory(edited)["cards"],expected["content"]["cards"])
        with self.assertRaisesRegex(ValueError,"Content inventory stale"):
            verify_inventory(content_inventory(edited),expected)

    def test_duplicate_content_under_different_id_rejected(self):
        row=self.raw.decode("utf-8").splitlines()[1].split("\t")
        row[1]="different-id"
        duplicate=self.raw+("\t".join(row)+"\n").encode("utf-8")
        with self.assertRaisesRegex(ValueError,"Duplicate card content"):
            validate(duplicate)

    def test_runtime_inventory_rejects_stale_counts(self):
        expected=json.loads(INVENTORY.read_text(encoding="utf-8"))
        measured=copy.deepcopy(expected["runtime"])
        measured["tools"]+=1
        measured["tools_by_section"]["AMANAH"]+=1
        with self.assertRaisesRegex(ValueError,"Runtime inventory stale"):
            verify_inventory(content_inventory(self.raw),expected,measured)

    def test_runtime_inventory_rejects_inconsistent_counts(self):
        runtime=json.loads(INVENTORY.read_text(encoding="utf-8"))["runtime"]
        runtime["drills_total"]+=1
        with self.assertRaisesRegex(ValueError,"Inconsistent runtime counts"):
            require_runtime(runtime)

    def test_runtime_inventory_rejects_boolean_counts(self):
        runtime=json.loads(INVENTORY.read_text(encoding="utf-8"))["runtime"]
        runtime["tools_by_section"]["AMANAH"]=True
        with self.assertRaisesRegex(ValueError,"Invalid runtime counts"):
            require_runtime(runtime)

    def test_locked_export(self):
        import subprocess
        result=subprocess.run([sys.executable,str(ROOT/"scripts/check_recovery_readiness.py")],capture_output=True)
        self.assertNotEqual(result.returncode,0)
        self.assertIn(b"APK export blocked",result.stderr)

if __name__=="__main__":unittest.main()
