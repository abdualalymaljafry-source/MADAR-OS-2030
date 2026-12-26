#!/usr/bin/env python3
"""Inspect the real release ZIP/APK without creating or building an Android app."""
import argparse
import json
import pathlib
import re
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]

def inspect_apk(path, policy):
    path = pathlib.Path(path)
    size = path.stat().st_size
    errors = []
    if size > policy["universal_apk_hard_limit_bytes"]:
        errors.append("APK exceeds hard byte limit")
    if sum(policy["category_targets_bytes"].values()) != policy["engineering_target_bytes"] or policy["engineering_target_bytes"] + policy["reserve_bytes"] != policy["universal_apk_hard_limit_bytes"]:
        errors.append("inconsistent budget")
    abis, names, groups = set(), set(), {}
    total = 0
    with zipfile.ZipFile(path) as apk:
        for member in apk.infolist():
            name = member.filename
            parts = name.rstrip("/").split("/")
            if not name or "\\" in name or name.startswith("/") or any(p in ("", ".", "..") for p in parts):
                errors.append("unsafe ZIP entry: " + name)
            if name in names:
                errors.append("duplicate ZIP entry: " + name)
            names.add(name)
            if member.flag_bits & 1:
                errors.append("encrypted ZIP entry: " + name)
            if member.is_dir():
                continue
            total += member.file_size
            group = "dex" if re.fullmatch(r"classes(?:[0-9]+)?\.dex", name) else name.split("/")[0]
            groups[group] = groups.get(group, 0) + member.compress_size
            if len(parts) == 3 and parts[0] == "lib" and name.endswith(".so"):
                abis.add(parts[1])
            if name.startswith(("assets/", "res/raw/")) and pathlib.PurePosixPath(name).suffix.lower() in policy["optional_data_extensions"]:
                errors.append("optional payload bundled: " + name)
        if "AndroidManifest.xml" not in names or "classes.dex" not in names:
            errors.append("missing Android manifest or primary DEX")
        if total > policy["max_uncompressed_apk_bytes"]:
            errors.append("uncompressed safety limit exceeded")
        if abis and abis != set(policy["supported_native_abis_if_present"]):
            errors.append("native ABI set does not match universal release scope")
        # Avoid expanding an over-budget/unsafe archive. CRC check is streamed.
        if not errors:
            bad = apk.testzip()
            if bad:
                errors.append("corrupt ZIP member: " + bad)
    return {"bytes": size, "target_bytes": policy["engineering_target_bytes"], "hard_limit_bytes": policy["universal_apk_hard_limit_bytes"], "target_met": size <= policy["engineering_target_bytes"], "uncompressed_bytes": total, "native_abis": sorted(abis), "compressed_entry_groups": groups, "errors": errors, "passed": not errors, "scope": "size and archive structure only; signature, package id, compatibility and device QA are separate release gates"}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("apk", type=pathlib.Path)
    p.add_argument("--policy", type=pathlib.Path, default=ROOT / "config/release-budget.json")
    args = p.parse_args()
    try:
        result = inspect_apk(args.apk, json.loads(args.policy.read_text()))
    except (OSError, ValueError, KeyError, zipfile.BadZipFile, RuntimeError) as exc:
        print(json.dumps({"passed": False, "error": str(exc)}))
        return 1
    print(json.dumps(result, indent=2))
    return 0 if result["passed"] else 1

if __name__ == "__main__":
    sys.exit(main())
