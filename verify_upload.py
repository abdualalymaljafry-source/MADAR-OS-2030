#!/usr/bin/env python3
"""Verify the immutable v0.5 integration upload against its Git snapshot.

Run at repository root, on feature/v0.5-production-integration. Fetch the base
and main refs from origin before use. This is file-integrity QA, not Android QA.
--generate writes a manifest only after all checks pass. --verify validates every
SHA-256, including the staged .new proposals. --report-only writes the same
report but always exits zero; inspect report.success. No release gate is changed.
"""
import argparse
import hashlib
import json
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path.cwd()
MANIFEST = ROOT / "upload-manifest.json"
REPORT = ROOT / "upload-verification-report.json"
BRANCH = "feature/v0.5-production-integration"
BASE_REF = "origin/development/v0.5-complete-integration"
MAIN_REF = "origin/main"
BASE_COMMIT = "92113297770daee7a0226a2b9dec5f20d45c8170"
UPLOAD_COMMIT = "1ee7ab438c0928e52eb51fb8a6d8660008395e37"
# Main observed immediately before the manifest/verification operation.
# This is not a historical proof about every earlier action on main.
MAIN_COMMIT = "6171c8d7919e8b79e6412cb3bc350c0e001ca7e1"
CATALOG = "app/src/main/assets/content/starter-v1.tsv"
CATALOG_SHA = "8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e"
GATES = "config/recovery-readiness.json"
ORIGINALS = (
    ".circleci/config.yml", ".gitignore", "app/build.gradle.kts",
    "app/proguard-rules.pro", "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/madar/os/MainActivity.kt",
)
JAVA = "app/src/main/java/com/madar/os/"
EXPECTED = tuple(x + ".new" for x in ORIGINALS) + (
    JAVA + "MadarApplication.kt",
    JAVA + "security/DatabaseKeyManager.kt",
    JAVA + "security/SecureDatabase.kt",
    JAVA + "data/Entities.kt",
    JAVA + "data/Daos.kt",
    JAVA + "data/AppDatabase.kt",
    JAVA + "data/Repositories.kt",
    JAVA + "ocr/OcrEngine.kt",
    JAVA + "translation/TranslationEngine.kt",
    JAVA + "products/OpenFoodFactsClient.kt",
    JAVA + "scanner/BarcodeScanner.kt",
    JAVA + "ui/theme/Theme.kt",
    JAVA + "ui/MadarNavHost.kt",
    JAVA + "ui/screens/HomeScreen.kt",
    JAVA + "ui/screens/SectionScreens.kt",
    "app/src/main/assets/tessdata/ara.traineddata",
    "app/src/main/assets/tessdata/eng.traineddata",
    "MADAR_UPLOAD_PACKAGE.md",
    "app/src/main/assets/licenses/tessdata_fast.txt",
)
AUDIT_FILES = {"verify_upload.py", MANIFEST.name, REPORT.name}


def git(*args):
    p = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, timeout=120)
    if p.returncode:
        raise RuntimeError("git " + " ".join(args) + ": " +
                           p.stderr.decode("utf-8", errors="replace").strip())
    return p.stdout


def ref(name):
    return git("rev-parse", "--verify", name).decode().strip()


def tree(commit):
    result = {}
    for line in git("ls-tree", "-r", "-z", "--full-tree", commit).split(b"\0"):
        if not line:
            continue
        meta, path = line.split(b"\t", 1)
        mode, kind, sha = meta.decode().split()
        result[path.decode()] = (mode, kind, sha)
    return result


def digest(data):
    return hashlib.sha256(data).hexdigest()


def blob(commit, path):
    return git("show", f"{commit}:{path}")


def local(path):
    p = ROOT / path
    if p.is_symlink() or not p.is_file():
        raise ValueError("Not an ordinary file: " + path)
    return p.read_bytes()


def stamp():
    return datetime.now(timezone.utc).isoformat()


def write_json(path, obj):
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def inspect():
    errors = []
    result = {"verified_at": stamp(), "errors": errors}
    if Path(git("rev-parse", "--show-toplevel").decode().strip()).resolve() != ROOT.resolve():
        raise RuntimeError("Run from repository root")
    branch = git("rev-parse", "--abbrev-ref", "HEAD").decode().strip()
    head = ref("HEAD")
    base_actual = ref(BASE_REF)
    main_actual = ref(MAIN_REF)
    result.update(branch=branch, head=head, upload_commit=UPLOAD_COMMIT,
                  base_commit=base_actual, main_observed_commit=main_actual)
    if branch != BRANCH:
        errors.append("Unexpected branch: " + branch)
    if base_actual != BASE_COMMIT:
        errors.append("Fetched base ref differs from pinned base")
    if main_actual != MAIN_COMMIT:
        errors.append("Fetched main ref differs from pre-audit observation")
    base, uploaded, current = tree(BASE_COMMIT), tree(UPLOAD_COMMIT), tree(head)
    if git("rev-parse", UPLOAD_COMMIT + "^").decode().strip() != BASE_COMMIT:
        errors.append("Upload parent differs from base")
    if len(EXPECTED) != 25 or len(set(EXPECTED)) != 25:
        raise RuntimeError("Expected inventory must contain 25 unique paths")
    added = set(uploaded) - set(base)
    if added != set(EXPECTED):
        errors.append("Upload path set differs: " + str(sorted(added ^ set(EXPECTED))))
    original_changes = []
    for path, entry in sorted(base.items()):
        if uploaded.get(path) != entry or current.get(path) != entry:
            original_changes.append(path)
            continue
        try:
            if local(path) != blob(BASE_COMMIT, path):
                original_changes.append(path)
        except (OSError, ValueError):
            original_changes.append(path)
    result["original_files"] = {
        "expected": len(base), "unchanged": len(base) - len(original_changes),
        "changes": original_changes,
    }
    if original_changes:
        errors.append("Original files changed: " + ", ".join(original_changes))
    unexpected = sorted(set(current) - set(uploaded) - AUDIT_FILES)
    if unexpected:
        errors.append("Unexpected committed additions since upload: " + ", ".join(unexpected))
    file_results = []
    for path in EXPECTED:
        expected_hash, actual_hash, size = None, None, None
        try:
            expected_hash = digest(blob(UPLOAD_COMMIT, path))
            raw = local(path)
            actual_hash, size = digest(raw), len(raw)
            match = actual_hash == expected_hash and current.get(path) == uploaded.get(path)
        except (RuntimeError, OSError, ValueError):
            match = False
        if not match:
            errors.append("Missing or changed upload file: " + path)
        file_results.append({"path": path, "action": "proposal" if path.endswith(".new") else
                             "binary" if path.endswith(".traineddata") else "create",
                             "hash": actual_hash, "expected_hash": expected_hash,
                             "size_bytes": size, "match": match})
    result["files"] = file_results
    result["matched_files"] = sum(item["match"] for item in file_results)
    result["expected_files_count"] = len(EXPECTED)
    catalog_raw = local(CATALOG)
    rows = catalog_raw.decode("utf-8").splitlines()
    cards = [row.split("\t") for row in rows[1:]]
    unique_ids = len({(row[0], row[1]) for row in cards if len(row) == 7})
    catalog_ok = (rows[0] == "MADAR_STARTER_V1" and len(cards) == 940 and
                  all(len(row) == 7 for row in cards) and unique_ids == 940 and
                  digest(catalog_raw) == CATALOG_SHA and catalog_raw == blob(BASE_COMMIT, CATALOG))
    result["cards"] = {"path": CATALOG, "count": len(cards), "expected_count": 940,
                       "size_bytes": len(catalog_raw), "sha256": digest(catalog_raw),
                       "intact": catalog_ok}
    if not catalog_ok:
        errors.append("Catalog integrity check failed")
    settings_ok = local("settings.gradle.kts") == blob(BASE_COMMIT, "settings.gradle.kts")
    gates_ok = local(GATES) == blob(BASE_COMMIT, GATES)
    ci_ok = local(".circleci/config.yml") == blob(BASE_COMMIT, ".circleci/config.yml")
    original_manifest_ok = local("app/src/main/AndroidManifest.xml") == blob(
        BASE_COMMIT, "app/src/main/AndroidManifest.xml")
    ns = "{http://schemas.android.com/apk/res/android}"
    original_manifest = ElementTree.fromstring(local("app/src/main/AndroidManifest.xml"))
    proposal = ElementTree.fromstring(local("app/src/main/AndroidManifest.xml.new"))
    permissions = {p.get(ns + "name") for p in proposal.findall("uses-permission")}
    required = {"android.permission.CAMERA", "android.permission.INTERNET",
                "android.permission.POST_NOTIFICATIONS"}
    old_activities = [ElementTree.tostring(a) for a in original_manifest.findall("./application/activity")]
    new_activities = [ElementTree.tostring(a) for a in proposal.findall("./application/activity")]
    proposal_ok = (required <= permissions and proposal.find("application").get(ns + "name") ==
                   ".MadarApplication" and old_activities == new_activities)
    result["special_files"] = {
        "settings_unchanged": settings_ok, "readiness_gates_unchanged": gates_ok,
        "active_circleci_unchanged": ci_ok, "active_manifest_unchanged": original_manifest_ok,
        "manifest_proposal_has_required_permissions_and_preserves_activities": proposal_ok,
    }
    if not all(result["special_files"].values()):
        errors.append("Special-file checks failed")
    result["main"] = {"ref": MAIN_REF, "sha": main_actual,
                      "matches_pre_audit_observation": main_actual == MAIN_COMMIT,
                      "on_main": branch == "main",
                      "note": "Fetched ref comparison, not proof of historical main activity."}
    return result


def make_manifest(result):
    return {
        "schema": 1, "generated_at": stamp(), "branch": BRANCH,
        "upload_commit": UPLOAD_COMMIT, "base_commit": BASE_COMMIT,
        "main_observed_commit": MAIN_COMMIT, "expected_cards": 940,
        "expected_files_count": len(EXPECTED),
        "files": {x["path"]: x["hash"] for x in result["files"]},
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    modes = parser.add_mutually_exclusive_group(required=True)
    modes.add_argument("--generate", action="store_true")
    modes.add_argument("--verify", action="store_true")
    modes.add_argument("--report-only", action="store_true")
    parser.add_argument("--manifest", type=Path, default=MANIFEST)
    args = parser.parse_args()
    try:
        result = inspect()
        if args.generate:
            if result["errors"]:
                print(json.dumps(result["errors"], ensure_ascii=False), file=sys.stderr)
                return 1
            write_json(args.manifest, make_manifest(result))
            print(f"Manifest generated: {args.manifest.name}; {len(EXPECTED)}/{len(EXPECTED)} files")
            return 0
        manifest = json.loads(args.manifest.read_text(encoding="utf-8"))
        trusted = make_manifest(result)
        # Never bless an absent, incomplete, unexpected or edited hash.
        if set(manifest) != set(trusted) or any(
                manifest.get(k) != v for k, v in trusted.items() if k != "generated_at"):
            result["errors"].append("Manifest does not match the pinned upload inventory")
        result["manifest"] = args.manifest.name
        result["success"] = not result["errors"]
        write_json(REPORT, result)
        print(f"Files: {result['matched_files']}/{len(EXPECTED)}")
        print(f"Original files unchanged: {result['original_files']['unchanged']}/{result['original_files']['expected']}")
        print(f"Cards: {result['cards']['count']}/940")
        print("Special files:", result["special_files"])
        print("PASS" if result["success"] else "FAIL: " + "; ".join(result["errors"]))
        return 0 if args.report_only or result["success"] else 1
    except (OSError, RuntimeError, ValueError, ElementTree.ParseError, subprocess.TimeoutExpired) as exc:
        error = {"verified_at": stamp(), "success": False, "errors": [str(exc)]}
        print(str(exc), file=sys.stderr)
        if args.report_only:
            try:
                write_json(REPORT, error)
            except OSError:
                pass
            return 0
        return 2


if __name__ == "__main__":
    sys.exit(main())
