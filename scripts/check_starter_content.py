#!/usr/bin/env python3
"""Verify the *actual* starter content in source or APK; refuse missing or altered assets."""
import argparse
import pathlib
import re
import sys
import zipfile
import hashlib
import json

ROOT=pathlib.Path(__file__).resolve().parents[1]
PATH="assets/content/starter-v1.tsv"
SOURCE=ROOT/"app/src/main"/PATH
SECTIONS={"AMANAH","NAHDA","LISAN","IKTIFA","MADRASA","AQL","WAQF","SADAQA","BASIRA"}

def validate(raw):
    if len(raw)>1_000_000:
        raise ValueError("Starter content too large")
    lines=raw.decode("utf-8").splitlines()
    if not lines or lines[0]!="MADAR_STARTER_V1":
        raise ValueError("Missing starter header")
    counts=dict.fromkeys(SECTIONS,0)
    ids=set()
    if len(lines)>1001:
        raise ValueError("Too many cards")
    for line in lines[1:]:
        f=line.split("\t")
        if len(line)>4000 or len(f)!=7 or not all(s.strip() and "\ufffd" not in s for s in f):
            raise ValueError("Malformed content card")
        section,ident,kind,*_ = f
        if section not in SECTIONS or not re.fullmatch(r"[a-z0-9][a-z0-9-]{0,63}",ident) or kind not in {"GUIDE","CHECKLIST","FLASHCARD"}:
            raise ValueError("Invalid card metadata")
        key=(section,ident)
        if key in ids:
            raise ValueError("Duplicate card")
        ids.add(key)
        counts[section]+=1
    missing=[s for s,n in counts.items() if n<5]
    if missing:
        raise ValueError("Missing content: "+", ".join(sorted(missing)))
    return counts

def check(source,apk=None):
    raw=source.read_bytes()
    counts=validate(raw)
    if apk:
        with zipfile.ZipFile(apk) as z:
            if z.namelist().count(PATH)!=1:
                raise ValueError("Missing or duplicate bundled content asset")
            if z.getinfo(PATH).file_size>1_000_000 or z.read(PATH)!=raw:
                raise ValueError("APK content differs from approved source")
    return {"cards":sum(counts.values()),"sections":counts,"sha256":hashlib.sha256(raw).hexdigest(),"apk_verified":bool(apk)}

def main():
    p=argparse.ArgumentParser()
    p.add_argument("apk",nargs="?",type=pathlib.Path)
    a=p.parse_args()
    try:
        print(json.dumps(check(SOURCE,a.apk),ensure_ascii=False,sort_keys=True))
    except (OSError,ValueError,UnicodeError,zipfile.BadZipFile) as e:
        print("STARTER CONTENT FAILED: "+str(e),file=sys.stderr)
        return 1
    return 0

if __name__=="__main__":
    sys.exit(main())
