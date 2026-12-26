#!/usr/bin/env python3
"""Verify the *actual* starter content in source or APK; refuse missing or altered assets."""
import argparse
import pathlib
import re
import sys
import zipfile
import hashlib
import json
import unicodedata

ROOT=pathlib.Path(__file__).resolve().parents[1]
PATH="assets/content/starter-v1.tsv"
SOURCE=ROOT/"app/src/main"/PATH
SECTIONS={"AMANAH","NAHDA","LISAN","IKTIFA","MADRASA","AQL","WAQF","SADAQA","BASIRA"}
INVENTORY=ROOT/"config/content-inventory.json"
KINDS={"GUIDE","CHECKLIST","FLASHCARD"}

def validate(raw):
    if len(raw)>1_000_000:
        raise ValueError("Starter content too large")
    lines=raw.decode("utf-8").splitlines()
    if not lines or lines[0]!="MADAR_STARTER_V1":
        raise ValueError("Missing starter header")
    counts=dict.fromkeys(SECTIONS,0)
    ids=set()
    content_keys=set()
    if len(lines)>1001:
        raise ValueError("Too many cards")
    for line in lines[1:]:
        f=line.split("\t")
        if len(line)>4000 or len(f)!=7 or not all(s.strip() and "\ufffd" not in s for s in f):
            raise ValueError("Malformed content card")
        section,ident,kind,*_ = f
        if section not in SECTIONS or not re.fullmatch(r"[a-z0-9][a-z0-9-]{0,63}",ident) or kind not in KINDS:
            raise ValueError("Invalid card metadata")
        key=(section,ident)
        if key in ids:
            raise ValueError("Duplicate card")
        ids.add(key)
        # Detect the same bilingual content under a different ID within a section.
        # Normalize whitespace, case and Unicode compatibility forms, not semantic meaning.
        content_key=(section,*(unicodedata.normalize("NFKC"," ".join(x.split())).casefold() for x in f[3:]))
        if content_key in content_keys:
            raise ValueError("Duplicate card content")
        content_keys.add(content_key)
        counts[section]+=1
    missing=[s for s,n in counts.items() if n<5]
    if missing:
        raise ValueError("Missing content: "+", ".join(sorted(missing)))
    return counts

def content_inventory(raw):
    counts=validate(raw)
    # Header and row bytes sum exactly to the immutable, UTF-8 source asset.
    lines=raw.decode("utf-8").splitlines(keepends=True)
    kinds=dict.fromkeys(sorted(KINDS),0)
    section_bytes=dict.fromkeys(sorted(SECTIONS),0)
    section_kinds={section:dict.fromkeys(sorted(KINDS),0) for section in sorted(SECTIONS)}
    for line in lines[1:]:
        section,_,kind,*_=line.rstrip("\r\n").split("\t")
        kinds[kind]+=1
        section_kinds[section][kind]+=1
        section_bytes[section]+=len(line.encode("utf-8"))
    return {"cards":sum(counts.values()),"bytes":len(raw),"header_bytes":len(lines[0].encode("utf-8")),
            "sections":counts,"section_bytes":section_bytes,"kinds":kinds,"section_kinds":section_kinds,
            "sha256":hashlib.sha256(raw).hexdigest()}

def require_runtime(runtime):
    expected={"tools","tools_by_section","drills_by_level","drills_total","distinct_drill_prompts"}
    if not isinstance(runtime,dict) or set(runtime)!=expected:
        raise ValueError("Invalid Java runtime inventory schema")
    sections=runtime["tools_by_section"]
    levels=runtime["drills_by_level"]
    if not isinstance(sections,dict) or set(sections)!=SECTIONS or not isinstance(levels,dict) or set(levels)!={"1","2","3"}:
        raise ValueError("Invalid runtime sections or levels")
    values=[runtime["tools"],runtime["drills_total"],runtime["distinct_drill_prompts"],*sections.values(),*levels.values()]
    if any(type(n) is not int or n<0 for n in values):
        raise ValueError("Invalid runtime counts")
    if (runtime["tools"]!=sum(sections.values()) or runtime["drills_total"]!=sum(levels.values()) or
        runtime["distinct_drill_prompts"]>runtime["drills_total"]):
        raise ValueError("Inconsistent runtime counts")
    return runtime

def canonical(value):
    return json.dumps(value,ensure_ascii=False,sort_keys=True,separators=(",",":"))

def verify_inventory(actual,expected,runtime=None):
    if not isinstance(expected,dict) or set(expected)!={"schema","content","runtime"} or type(expected["schema"]) is not int or expected["schema"]!=1:
        raise ValueError("Invalid inventory schema")
    if canonical(actual)!=canonical(expected["content"]):
        raise ValueError("Content inventory stale; regenerate after reviewing the actual source")
    require_runtime(expected["runtime"])
    if runtime is not None and canonical(require_runtime(runtime))!=canonical(expected["runtime"]):
        raise ValueError("Runtime inventory stale; regenerate after reviewing actual Java output")

def check(source,apk=None):
    raw=source.read_bytes()
    actual=content_inventory(raw)
    if apk:
        with zipfile.ZipFile(apk) as z:
            if z.namelist().count(PATH)!=1:
                raise ValueError("Missing or duplicate bundled content asset")
            if z.getinfo(PATH).file_size>1_000_000 or z.read(PATH)!=raw:
                raise ValueError("APK content differs from approved source")
    return {**actual,"apk_verified":bool(apk)}

def main():
    p=argparse.ArgumentParser()
    p.add_argument("apk",nargs="?",type=pathlib.Path)
    p.add_argument("--inventory",type=pathlib.Path,default=INVENTORY)
    p.add_argument("--runtime-report",type=pathlib.Path,help="JSON emitted by compiled SectionToolsInventory")
    p.add_argument("--write-inventory",action="store_true",help="explicitly regenerate checked-in inventory")
    a=p.parse_args()
    try:
        report=check(SOURCE,a.apk)
        actual={key:value for key,value in report.items() if key!="apk_verified"}
        runtime=require_runtime(json.loads(a.runtime_report.read_text())) if a.runtime_report else None
        if a.write_inventory:
            if runtime is None or a.apk:
                raise ValueError("Regeneration requires measured Java runtime report and no APK argument")
            a.inventory.write_text(json.dumps({"schema":1,"content":actual,"runtime":runtime},ensure_ascii=False,sort_keys=True,indent=2)+"\n",encoding="utf-8")
        else:
            verify_inventory(actual,json.loads(a.inventory.read_text(encoding="utf-8")),runtime)
        report["inventory_verified"]=not a.write_inventory
        report["inventory_generated"]=a.write_inventory
        report["runtime_verified"]=runtime is not None
        print(json.dumps(report,ensure_ascii=False,sort_keys=True))
    except (OSError,ValueError,UnicodeError,zipfile.BadZipFile) as e:
        print("STARTER CONTENT FAILED: "+str(e),file=sys.stderr)
        return 1
    return 0

if __name__=="__main__":
    sys.exit(main())
