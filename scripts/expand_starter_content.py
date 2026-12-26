#!/usr/bin/env python3
"""Reproduce P0-2 additions; keep the P0-1 prefix immutable."""
import argparse
import hashlib
from collections import Counter
from pathlib import Path
from check_starter_content import content_inventory
import unicodedata

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/content/starter-v1.tsv"
BASE_BYTES = 27896
BASE_SHA = "81c5395224143584781fb26a504327b0d78ac50481bb987ba1a2973b49248486"
TARGETS = dict(AMANAH=30, NAHDA=30, LISAN=500, IKTIFA=40, MADRASA=150,
               AQL=100, WAQF=25, SADAQA=25, BASIRA=40)
BUDGETS = dict(AMANAH=300000, NAHDA=300000, LISAN=1500000, IKTIFA=400000,
               MADRASA=2000000, AQL=1500000, WAQF=300000, SADAQA=300000, BASIRA=400000)

def card(section, ident, kind, ar_title, ar_body, en_title, en_body):
    return "\t".join((section, ident, kind, ar_title, ar_body, en_title, en_body)) + "\n"

def flash(section, ident, ar, en):
    return card(section, ident, "FLASHCARD", ar, en, en, ar)

def math_rows():
    # All examples are synthetic arithmetic exercises, not textbook extracts.
    for i in range(1, 11):
        a, b = i+12, i+3
        cases = [
            ("add", f"{a} + {b}", f"{a} + {b}", a+b, f"{a}+{b}"),
            ("subtract", f"{a} − {b}", f"{a} − {b}", a-b, f"{a}-{b}"),
            ("multiply", f"{i+3} × 12", f"{i+3} × 12", (i+3)*12, f"{i+3}*12"),
            ("divide", f"{a*4} ÷ 4", f"{a*4} ÷ 4", a, f"{a*4}/4"),
            ("percent", f"10% من {a*10}", f"10% of {a*10}", a, f"{a*10}/10"),
            ("area", f"مساحة مستطيل {a} × {b}", f"Rectangle area {a} × {b}", a*b, f"{a}*{b}"),
            ("perimeter", f"محيط مستطيل {a} × {b}", f"Rectangle perimeter {a} × {b}", 2*(a+b), f"2*({a}+{b})"),
            ("square", f"مساحة مربع ضلعه {a}", f"Square area, side {a}", a*a, f"{a}**2"),
            ("mean", f"متوسط {a}، {a+2}، {a+4}", f"Mean of {a}, {a+2}, {a+4}", a+2, f"({a}+{a+2}+{a+4})/3"),
            ("meters", f"{a} مترًا كم سنتيمترًا", f"Centimeters in {a} meters", a*100, f"{a}*100"),
            ("minutes", f"{a} ساعة كم دقيقة", f"Minutes in {a} hours", a*60, f"{a}*60"),
            ("cube", f"حجم مكعب ضلعه {i+1}", f"Cube volume, side {i+1}", (i+1)**3, f"{i+1}**3"),
            ("fraction", f"نصف {a*2}", f"Half of {a*2}", a, f"{a*2}/2"),
            ("sequence", f"العدد التالي: {a}، {a+3}، {a+6}", f"Next number: {a}, {a+3}, {a+6}", a+9, f"{a+6}+3"),
        ]
        for topic, ar, en, answer, formula in cases:
            # Fraction 36 was already in the original catalog; substitute a distinct value.
            if topic == "fraction" and a == 18:
                ar, en, answer, formula = "نصف 54", "Half of 54", 27, "54/2"
            yield (f"p02-math-{topic}-{i:02}", ar, en, answer, formula)
    yield ("p02-math-fraction-11", "ربع 84", "One quarter of 84", 21, "84/4")
    yield ("p02-math-convert-01", "كم غرامًا في 3 كيلوغرامات", "Grams in 3 kilograms", 3000, "3*1000")

def additions():
    for i, line in enumerate((ROOT/"content/p02-vocabulary.tsv").read_text(encoding="utf-8").splitlines(), 1):
        en, ar = line.split("\t")
        # Use definite noun forms consistently and avoid gender-dependent constructions.
        variants = [(ar, "the " + en),
                    ("أحتاج إلى " + ar, "I need the " + en),
                    ("أين يمكنني العثور على " + ar + "؟", "Where can I find the " + en + "?"),
                    ("هل لديك " + ar + "؟", "Do you have the " + en + "?"),
                    ("أبحث عن " + ar, "I am looking for the " + en)]
        for j, (a, e) in enumerate(variants, 1):
            yield flash("LISAN", f"p02-vocab-{i:03}-{j}", a, e)
    for ident, ar, en, answer, formula in math_rows():
        topic = ident.split("-")[2]
        units = {
            "area": (" وحدة مربعة", " square units"),
            "perimeter": (" وحدة طول", " length units"),
            "square": (" وحدة مربعة", " square units"),
            "cube": (" وحدة مكعبة", " cubic units"),
            "meters": (" سم", " cm"),
            "minutes": (" دقيقة", " minutes"),
            "convert": (" غرام", " grams"),
        }
        ar_unit, en_unit = units.get(topic, ("", ""))
        yield card("MADRASA", ident, "FLASHCARD", ar+"؟", f"{answer}{ar_unit}؛ {formula} = {answer}",
                   en+"?", f"{answer}{en_unit}; {formula} = {answer}")
    counts = Counter()
    for line in (ROOT/"content/p02-guides.tsv").read_text(encoding="utf-8").splitlines():
        section, ar, ar_body, en, en_body = line.split("|")
        counts[section] += 1
        yield card(section, f"p02-guide-{counts[section]:03}", "GUIDE", ar, ar_body, en, en_body)

def check_prompts(raw):
    seen = set()
    for line in raw.decode("utf-8").splitlines()[1:]:
        fields = line.split("\t")
        for lang, value in (("ar", fields[3]), ("en", fields[5])):
            normalized = unicodedata.normalize("NFKC", value).casefold().translate(
                str.maketrans("٠١٢٣٤٥٦٧٨٩۰۱۲۳۴۵۶۷۸۹", "01234567890123456789"))
            normalized = "".join(c for c in normalized if not unicodedata.combining(c))
            key = (fields[0], lang, " ".join(normalized.rstrip("؟?! .").split()))
            if key in seen:
                raise ValueError("Duplicate normalized prompt: " + str(key))
            seen.add(key)

def reproduce(raw):
    prefix = raw[:BASE_BYTES]
    if hashlib.sha256(prefix).hexdigest() != BASE_SHA or not prefix.endswith(b"\n"):
        raise ValueError("Original P0-1 catalog changed")
    result = prefix + "".join(additions()).encode("utf-8")
    measured = content_inventory(result)
    check_prompts(result)
    if measured["sections"] != TARGETS:
        raise ValueError("Unexpected section totals")
    if any(measured["section_bytes"][s] > BUDGETS[s] for s in TARGETS):
        raise ValueError("Section content budget exceeded")
    # The existing stricter parser cap of 1,000,000 bytes remains enforced.
    return result

def main():
    p = argparse.ArgumentParser()
    p.add_argument("--write", action="store_true")
    args = p.parse_args()
    raw = ASSET.read_bytes()
    expected = reproduce(raw)
    if args.write:
        ASSET.write_bytes(expected)
    elif raw != expected:
        raise SystemExit("P0-2 catalog does not match editorial sources")
    print(f"P0-2 source verified: {sum(TARGETS.values())} cards, {len(expected)} bytes; baseline intact")

if __name__ == "__main__":
    main()
