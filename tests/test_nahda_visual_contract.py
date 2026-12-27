"""Source/asset-level design checks; not a substitute for rendered Android QA."""
import hashlib
import json
import pathlib
import re
import unittest
import xml.etree.ElementTree as ET

from test_design_contract import contrast

ROOT = pathlib.Path(__file__).resolve().parents[1]
APP = ROOT / "app/src/main"
SPEC = json.loads((ROOT / "config/design-system.json").read_text())
ANDROID = "{http://schemas.android.com/apk/res/android}"

class NahdaDesignTests(unittest.TestCase):
    def test_each_icon_is_mapped_to_active_section(self):
        source = (APP / "java/com/madar/os/MainActivity.kt").read_text()
        for section in SPEC["sections"]:
            icon = "ic_" + section["icon"].replace("-", "_")
            self.assertIn(f"Section.{section['id'].upper()} to R.drawable.{icon}", source)
            self.assertIn("0xFF" + section["accent"][1:], source)
            self.assertEqual(ET.parse(APP / "res/drawable" / (icon + ".xml")).getroot().tag, "vector")

    def test_hero_and_icon_contrast(self):
        brand = SPEC["brand"]
        for bg in ("night", "emerald", "sapphire"):
            for fg in ("gold", "ivory"):
                self.assertGreaterEqual(contrast(brand[fg], brand[bg]), 4.5)
        for section in SPEC["sections"]:
            for bg in ("night", "sapphire"):
                self.assertGreaterEqual(contrast(section["accent"], brand[bg]), 3.0)

    def test_bilingual_launcher_and_icon(self):
        for locale, directory in (("ar", "values"), ("en", "values-en")):
            root = ET.parse(APP / f"res/{directory}/strings.xml").getroot()
            self.assertEqual(root.find("./string[@name='app_name']").text, SPEC["brand"][locale])
        manifest = ET.parse(APP / "AndroidManifest.xml").getroot()
        application = manifest.find("application")
        self.assertEqual(application.get(ANDROID + "label"), "@string/app_name")
        self.assertEqual(application.get(ANDROID + "icon"), "@mipmap/ic_nahda_launcher")
        self.assertEqual(application.get(ANDROID + "allowBackup"), "false")
        self.assertEqual(application.get(ANDROID + "usesCleartextTraffic"), "false")
        icon = ET.parse(APP / "res/mipmap-anydpi-v26/ic_nahda_launcher.xml").getroot()
        self.assertEqual(icon.tag, "adaptive-icon")
        self.assertTrue((APP / "res/drawable-v26/ic_nahda_foreground.xml").is_file())

    def test_motion_is_bounded_and_optional(self):
        source = (APP / "java/com/madar/os/NahdaVisuals.kt").read_text()
        launcher = (APP / "java/com/madar/os/MainActivity.kt").read_text()
        self.assertNotIn("rememberInfiniteTransition", source)
        self.assertNotIn("infiniteRepeatable", source)
        self.assertIn("if (reduced) snap()", source)
        self.assertIn("LocalReduceNahdaMotion provides reduceMotion", launcher)
        self.assertIn('putBoolean("reduce-motion",it)', launcher)
        self.assertIn("LocalDensity.current.fontScale >= 1.3f", launcher)
        for duration in re.findall(r"tween\((\d+)\)", source):
            self.assertLessEqual(int(duration), SPEC["motion_ms"]["maximum_nonessential"])

    def test_catalog_preserved(self):
        catalog = (APP / "assets/content/starter-v1.tsv").read_bytes()
        self.assertEqual(hashlib.sha256(catalog).hexdigest(), "8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e")

    def test_lucide_resource_integrity(self):
        lock = json.loads((ROOT / "reference/v07-lucide-assets.json").read_text())
        self.assertEqual(lock["commit"], "92e9f3192b35c5ef10375626234e68bf29afde52")
        self.assertTrue((ROOT / lock["license_asset"]).is_file())
        for asset in lock["assets"]:
            path = ROOT / asset["resource"]
            self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(), asset["resource_sha256"])
            self.assertEqual(ET.parse(path).getroot().tag, "vector")
