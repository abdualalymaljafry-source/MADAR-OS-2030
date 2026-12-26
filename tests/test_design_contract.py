import json
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
SPEC = json.loads((ROOT / "config/design-system.json").read_text())

def luminance(hex_color):
    channels = [int(hex_color[i:i+2], 16) / 255 for i in (1, 3, 5)]
    r, g, b = [v/12.92 if v <= 0.04045 else ((v+0.055)/1.055)**2.4 for v in channels]
    return 0.2126*r + 0.7152*g + 0.0722*b

def contrast(a, b):
    x, y = sorted((luminance(a), luminance(b)))
    return (y + 0.05) / (x + 0.05)

class DesignTests(unittest.TestCase):
    def test_semantic_colors(self):
        for name, t in SPEC["themes"].items():
            for bg in ("surface", "card"):
                for fg in ("text", "muted_text", "accent", "success", "warning", "error"):
                    with self.subTest(theme=name, fg=fg, bg=bg):
                        self.assertGreaterEqual(contrast(t[fg],t[bg]), SPEC["contrast_text_minimum"])
            self.assertGreaterEqual(contrast(t["on_accent"],t["accent"]),SPEC["contrast_text_minimum"])

    def test_sections_and_languages(self):
        self.assertEqual(len(SPEC["sections"]),9)
        self.assertEqual(len({item["id"] for item in SPEC["sections"]}),9)
        self.assertEqual(SPEC["direction"],{"ar":"RTL","en":"LTR"})
        self.assertGreaterEqual(SPEC["minimum_touch_target_dp"],48)

    def test_icon_uniqueness(self):
        icons=SPEC["navigation_icons"]+[s["icon"] for s in SPEC["sections"]]
        self.assertEqual(len(icons),len(set(icons)))
        self.assertLessEqual(len(icons),48)

if __name__=="__main__":
    unittest.main()
