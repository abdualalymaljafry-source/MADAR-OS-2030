import ast
from collections import Counter
from fractions import Fraction
import hashlib
import operator
import re
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
from expand_starter_content import ASSET, reproduce, check_prompts, BASE_BYTES, BASE_SHA, TARGETS, BUDGETS
from check_starter_content import content_inventory

# Independent arithmetic evaluator; only integer arithmetic is accepted.
OPS = {ast.Add: operator.add, ast.Sub: operator.sub, ast.Mult: operator.mul,
       ast.Div: operator.truediv, ast.Pow: operator.pow}

def arithmetic(node):
    if isinstance(node, ast.Constant) and type(node.value) is int:
        return Fraction(node.value)
    if isinstance(node, ast.BinOp) and type(node.op) in OPS:
        return OPS[type(node.op)](arithmetic(node.left), arithmetic(node.right))
    raise ValueError("Unsupported arithmetic")

class ContentExpansionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw = ASSET.read_bytes()
        cls.rows = [line.split("\t") for line in cls.raw.decode().splitlines()[1:]]

    def test_reproducible_and_baseline_intact(self):
        self.assertEqual(hashlib.sha256(self.raw[:BASE_BYTES]).hexdigest(), BASE_SHA)
        self.assertEqual(len(self.raw[:BASE_BYTES].decode().splitlines())-1, 143)
        self.assertEqual(reproduce(self.raw), self.raw)

    def test_targets_and_budgets(self):
        actual = content_inventory(self.raw)
        self.assertEqual(actual["sections"], TARGETS)
        self.assertEqual(actual["cards"], 940)
        self.assertLessEqual(actual["bytes"], 1_000_000)
        for key, count in actual["section_bytes"].items():
            self.assertLessEqual(count, BUDGETS[key])

    def test_added_groups(self):
        added = Counter(r[1].split("-")[1] for r in self.rows[143:])
        self.assertEqual(added, {"vocab":415, "math":142, "guide":240})
        self.assertTrue(all(r[1].startswith("p02-") for r in self.rows[143:]))

    def test_math_answers_independently(self):
        rows = [r for r in self.rows if r[1].startswith("p02-math-")]
        self.assertEqual(len(rows), 142)
        for row in rows:
            with self.subTest(row=row[1]):
                for body, sep in ((row[4], "؛ "), (row[6], "; ")):
                    displayed, equation = body.split(sep)
                    expression, result = equation.split(" = ")
                    expected = arithmetic(ast.parse(expression, mode="eval").body)
                    self.assertEqual(expected, Fraction(result))
                    self.assertEqual(expected, Fraction(displayed.split()[0]))

    def test_math_prompts_match_answers(self):
        for r in self.rows:
            if not r[1].startswith("p02-math-"):
                continue
            topic = r[1].split("-")[2]
            ar_numbers = list(map(int, re.findall(r"\d+", r[3])))
            en_numbers = list(map(int, re.findall(r"\d+", r[5])))
            # English unit conversion also uses the same numeric operands.
            self.assertEqual(ar_numbers, en_numbers)
            n = en_numbers
            if topic == "add": expected = sum(n)
            elif topic == "subtract": expected = n[0]-n[1]
            elif topic in ("multiply", "area"): expected = n[0]*n[1]
            elif topic == "divide": expected = Fraction(n[0], n[1])
            elif topic == "percent": expected = Fraction(n[0]*n[1], 100)
            elif topic == "perimeter": expected = 2*sum(n)
            elif topic == "square": expected = n[0]**2
            elif topic == "mean": expected = Fraction(sum(n), len(n))
            elif topic == "meters": expected = n[0]*100
            elif topic == "minutes": expected = n[0]*60
            elif topic == "cube": expected = n[0]**3
            elif topic == "fraction": expected = Fraction(n[0], 4 if "quarter" in r[5] else 2)
            elif topic == "sequence": expected = 2*n[-1]-n[-2]
            elif topic == "convert": expected = n[0]*1000
            else: self.fail(topic)
            self.assertEqual(expected, Fraction(r[6].split()[0].rstrip(";")), r[1])

    def test_reverse_language_pair(self):
        rows = [r for r in self.rows if r[1].startswith("p02-vocab-")]
        self.assertEqual(len(rows),415)
        for r in rows:
            self.assertEqual(r[3], r[6])
            self.assertEqual(r[4], r[5])

    def test_duplicate_prompt_rejected(self):
        row = self.rows[-1].copy()
        row[1] = "new-id"
        row[3] += " ؟"
        row[4] = "different body"
        extra = ("\t".join(row)+"\n").encode()
        with self.assertRaisesRegex(ValueError,"Duplicate normalized prompt"):
            check_prompts(self.raw+extra)

    def test_changed_original_rejected(self):
        with self.assertRaisesRegex(ValueError,"Original P0-1"):
            reproduce(b"X"+self.raw[1:])

if __name__ == "__main__":
    unittest.main()
