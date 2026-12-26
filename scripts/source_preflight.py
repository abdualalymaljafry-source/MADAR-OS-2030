#!/usr/bin/env python3
"""Fetch only pinned upstream snapshots, verify Git/LFS; never run upstream build code."""
import argparse
import concurrent.futures
import json
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
REPO_RE = re.compile(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")
SHA_RE = re.compile(r"[0-9a-f]{40}")
PATH_RE = re.compile(r"[A-Za-z0-9_.-]+(?:/[A-Za-z0-9_.-]+)*")

def validate_manifest(rows, expected_count=12):
    if not isinstance(expected_count, int) or expected_count not in (7, 12, 19):
        raise ValueError("expected count must be 7, 12 or 19")
    if not isinstance(rows, list) or len(rows) != expected_count:
        raise ValueError(f"expected exactly {expected_count} source entries")
    names = set()
    for row in rows:
        if not isinstance(row, dict):
            raise ValueError("invalid source entry")
        name, sha = row.get("repository"), row.get("sha")
        if not isinstance(name, str) or not REPO_RE.fullmatch(name) or any(
            part in {".", ".."} for part in name.split("/")
        ):
            raise ValueError("invalid GitHub repository")
        if not isinstance(sha, str) or not SHA_RE.fullmatch(sha):
            raise ValueError("expected a lowercase 40-character SHA")
        if name.lower() in names:
            raise ValueError("duplicate repository")
        names.add(name.lower())
        submodules = row.get("submodules", [])
        if not isinstance(submodules, list):
            raise ValueError("invalid submodule list")
        paths = set()
        for sub in submodules:
            if not isinstance(sub, dict):
                raise ValueError("invalid submodule entry")
            sp, sr, ss = sub.get("path"), sub.get("repository"), sub.get("sha")
            if not isinstance(sp, str) or not PATH_RE.fullmatch(sp) or any(
                x in {".", "..", ".git"} for x in sp.split("/")
            ) or sp in paths:
                raise ValueError("invalid or duplicate submodule path")
            if not isinstance(sr, str) or not REPO_RE.fullmatch(sr) or any(
                x in {".", ".."} for x in sr.split("/")
            ):
                raise ValueError("invalid submodule repository")
            if not isinstance(ss, str) or not SHA_RE.fullmatch(ss):
                raise ValueError("invalid submodule SHA")
            paths.add(sp)
    return rows

def git(directory, *args, timeout=240):
    env = dict(os.environ, GIT_TERMINAL_PROMPT="0", GIT_LFS_SKIP_SMUDGE="1")
    if os.environ.get("SSL_CERT_FILE"):
        env["GIT_SSL_CAINFO"] = os.environ["SSL_CERT_FILE"]
    result = subprocess.run(
        ["git", "-C", str(directory), "-c", "core.hooksPath=/dev/null",
         "-c", "http.sslVerify=true", *args],
        env=env, text=True, capture_output=True, check=True, timeout=timeout
    )
    return result.stdout.strip()

def verify_submodules(directory, entries, declared, fetch):
    links = {}
    for line in entries:
        if line.startswith("160000 "):
            metadata, path = line.split("\t", 1)
            links[path] = metadata.split()[1]
    if links != {sub["path"]: sub["sha"] for sub in declared}:
        raise ValueError("Git submodule requires independent pin verification")
    results = []
    for sub in declared:
        target = directory.joinpath(*sub["path"].split("/"))
        if target.is_symlink() or not target.resolve().is_relative_to(directory.resolve()):
            raise ValueError("unsafe submodule destination")
        if fetch:
            if not (target / ".git").exists():
                if target.exists() and any(target.iterdir()):
                    raise ValueError("submodule destination is not empty")
                target.mkdir(parents=True, exist_ok=True)
                git(target, "init", "--quiet")
            if git(target, "status", "--porcelain"):
                raise ValueError("submodule destination is not clean")
            git(target, "fetch", "--depth=1", "--no-tags",
                "https://github.com/" + sub["repository"] + ".git", sub["sha"])
            git(target, "checkout", "--detach", "FETCH_HEAD")
        actual = git(target, "rev-parse", "HEAD")
        if actual != sub["sha"]:
            raise ValueError("submodule SHA mismatch: " + sub["path"])
        git(target, "fsck", "--full", "--no-dangling")
        if any(line.startswith("160000 ") for line in git(target, "ls-files", "--stage").splitlines()):
            raise ValueError("nested submodule requires independent pin verification")
        if git(target, "status", "--porcelain", "--untracked-files=no"):
            raise ValueError("submodule tracked files modified")
        if (target / ".gitattributes").is_file() and "filter=lfs" in (target / ".gitattributes").read_text(encoding="utf-8"):
            raise ValueError("submodule LFS requires independent verification")
        results.append({"path": sub["path"], "repository": sub["repository"], "actual_sha": actual, "status": "verified"})
    return results

def process(row, root, fetch):
    name, sha = row["repository"], row["sha"]
    directory = root.joinpath(*name.split("/"))
    result = {"repository": name, "expected_sha": sha}
    try:
        if fetch:
            if directory.exists() and not (directory / ".git").is_dir():
                raise ValueError("destination exists and is not a Git checkout")
            if not directory.exists():
                directory.mkdir(parents=True)
                git(directory, "init", "--quiet")
            if git(directory, "status", "--porcelain"):
                raise ValueError("destination is not clean; will not overwrite")
            git(directory, "fetch", "--depth=1", "--no-tags",
                "https://github.com/" + name + ".git", sha)
            git(directory, "checkout", "--detach", "FETCH_HEAD")
        actual = git(directory, "rev-parse", "HEAD")
        if actual != sha:
            raise ValueError(f"SHA mismatch: {actual}")
        git(directory, "fsck", "--full", "--no-dangling")
        entries = git(directory, "ls-files", "--stage").splitlines()
        verified_submodules = verify_submodules(directory, entries, row.get("submodules", []), fetch)
        if verified_submodules:
            result["submodules"] = verified_submodules
        if (directory / ".gitattributes").is_file() and "filter=lfs" in (
            directory / ".gitattributes").read_text(encoding="utf-8"):
            if fetch:
                git(directory, "lfs", "install", "--local", "--skip-repo")
                git(directory, "lfs", "fetch",
                    "https://github.com/" + name + ".git", sha)
                git(directory, "lfs", "checkout")
            lfs = git(directory, "lfs", "ls-files").splitlines()
            if any(" - " in line for line in lfs):
                raise ValueError("LFS pointer(s) remain unmaterialized")
            git(directory, "lfs", "fsck")
            result["lfs_objects"] = len(lfs)
        if git(directory, "status", "--porcelain", "--untracked-files=no"):
            raise ValueError("tracked files modified")
        result.update(actual_sha=actual, tracked_files=len(entries), status="verified")
    except (ValueError, OSError, subprocess.SubprocessError) as exc:
        result.update(status="failed", error=str(exc))
    return result

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=pathlib.Path,
                        default=ROOT / "reference/candidates.json")
    parser.add_argument("--sources", type=pathlib.Path, required=True)
    parser.add_argument("--output", type=pathlib.Path, required=True)
    parser.add_argument("--fetch", action="store_true", help="retrieve before verification")
    parser.add_argument("--expected-count", type=int, choices=(7, 12, 19), default=12)
    parser.add_argument("--jobs", type=int, choices=(1, 2, 3, 4), default=2,
                        help="limit concurrent operations to conserve bandwidth and memory")
    args = parser.parse_args()
    rows = validate_manifest(json.loads(args.manifest.read_text(encoding="utf-8")), args.expected_count)
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.jobs) as pool:
        results = list(pool.map(lambda row: process(row, args.sources, args.fetch), rows))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    for row in results:
        print(row["repository"], row["status"], row.get("error", ""))
    return 0 if all(row["status"] == "verified" for row in results) else 1

if __name__ == "__main__":
    sys.exit(main())
