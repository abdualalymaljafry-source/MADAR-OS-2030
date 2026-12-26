#!/usr/bin/env python3
"""Read-only, offline Android build prerequisite report. Never installs or builds."""
import argparse
import json
import os
from pathlib import Path
import shutil

def probe(environ=None, which=None):
    env = os.environ if environ is None else environ
    which = shutil.which if which is None else which
    sdk_raw = env.get("ANDROID_SDK_ROOT") or env.get("ANDROID_HOME")
    sdk = Path(sdk_raw).expanduser() if sdk_raw else None
    java_home = env.get("JAVA_HOME")
    java = which("java") or (str(Path(java_home) / "bin/java") if java_home and (Path(java_home) / "bin/java").is_file() else None)
    javac = which("javac") or (str(Path(java_home) / "bin/javac") if java_home and (Path(java_home) / "bin/javac").is_file() else None)
    platforms = sorted(p.name for p in (sdk / "platforms").glob("android-*") if (p / "android.jar").is_file()) if sdk else []
    build_tools = sorted(p.name for p in (sdk / "build-tools").glob("*") if (p / "aapt2").is_file() and (p / "apksigner").is_file()) if sdk else []
    adb = which("adb") or (str(sdk / "platform-tools/adb") if sdk and (sdk / "platform-tools/adb").is_file() else None)
    gradle_home = env.get("GRADLE_HOME")
    gradle = which("gradle") or (str(Path(gradle_home) / "bin/gradle") if gradle_home and (Path(gradle_home) / "bin/gradle").is_file() else None)
    checks = {
        "java_runtime": bool(java), "jdk_compiler": bool(javac),
        "android_sdk": bool(sdk and sdk.is_dir()),
        "android_platform": bool(platforms), "build_tools": bool(build_tools),
        "gradle_available": bool(gradle),
        "adb_available": bool(adb), "git": bool(which("git")),
        "git_lfs": bool(which("git-lfs")),
    }
    return {"checks": checks, "platforms": platforms, "build_tools": build_tools,
            "missing": [key for key, passed in checks.items() if not passed],
            "android_tooling_present": all(checks[k] for k in ("java_runtime", "jdk_compiler", "android_sdk", "android_platform", "build_tools")),
            "caution": "Presence only; versions, project wrapper, dependency resolution, build and device tests remain unverified."}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--strict", action="store_true", help="non-zero for missing detected tools")
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    report = probe()
    content = json.dumps(report, indent=2) + "\n"
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(content, encoding="utf-8")
    print(content, end="")
    return 1 if args.strict and report["missing"] else 0

if __name__ == "__main__":
    raise SystemExit(main())
