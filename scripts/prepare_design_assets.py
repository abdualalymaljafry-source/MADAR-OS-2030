#!/usr/bin/env python3
"""Stage exactly the pinned icon SVGs and selected font, including original license notices."""
import argparse
import hashlib
import json
import pathlib
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]

def checked(data, digest):
    if hashlib.sha256(data).hexdigest() != digest:
        raise ValueError("asset SHA256 mismatch")
    return data

def prepare(source, output, lock):
    if output.exists():
        raise FileExistsError("refusing to overwrite existing destination")
    for row in lock["sources"]:
        path = source / row["checkout_folder"]
        actual = subprocess.check_output(["git", "-C", str(path), "rev-parse", "HEAD"], text=True).strip()
        if actual != row["commit"]:
            raise ValueError("source pin mismatch: " + row["repository"])
        checked((path / row["license_path"]).read_bytes(), row["license_sha256"])
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as temp:
        staged = pathlib.Path(temp) / "assets"
        staged.mkdir()
        (staged / "icons").mkdir()
        (staged / "fonts").mkdir()
        (staged / "licenses").mkdir()
        for row in lock["icons"]:
            p = pathlib.PurePosixPath(row["path"])
            if len(p.parts) != 2 or p.parts[0] != "icons" or p.suffix != ".svg" or ".." in p.parts:
                raise ValueError("unsafe icon path")
            data = checked((source / "lucide" / p).read_bytes(), row["sha256"])
            if len(data) != row["bytes"]:
                raise ValueError("icon size mismatch")
            (staged / p).write_bytes(data)
        f = lock["font_artifact"]
        archive = source / "artifacts" / f["archive_filename"]
        # Font release archive has bounded known size; read only named members, never extract ZIP paths.
        if archive.stat().st_size != f["archive_bytes"]:
            raise ValueError("font archive size mismatch")
        checked(archive.read_bytes(), f["archive_sha256_local"])
        with zipfile.ZipFile(archive) as z:
            font = checked(z.read(f["member"]), f["member_sha256"])
            if len(font) != f["member_bytes"]:
                raise ValueError("font size mismatch")
            (staged / "fonts" / "NotoSansArabic.ttf").write_bytes(font)
            (staged / "licenses" / "NotoSansArabic-OFL.txt").write_bytes(checked(z.read(f["license_member"]), f["license_sha256"]))
        for row in lock["sources"]:
            shutil.copyfile(source / row["checkout_folder"] / row["license_path"], staged / "licenses" / (row["checkout_folder"] + "-LICENSE.txt"))
        staged.rename(output)
    return {"icons": len(lock["icons"]), "icon_bytes": lock["icon_bytes"], "font_bytes": f["member_bytes"], "destination": str(output), "scope": "staged sources, not Android resource conversion or runtime test"}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--sources", type=pathlib.Path, required=True)
    p.add_argument("--output", type=pathlib.Path, required=True)
    p.add_argument("--lock", type=pathlib.Path, default=ROOT / "reference/design-source-lock-20261226.json")
    args=p.parse_args()
    try:
        print(json.dumps(prepare(args.sources, args.output, json.loads(args.lock.read_text())), indent=2))
        return 0
    except (OSError, ValueError, KeyError, subprocess.SubprocessError, zipfile.BadZipFile) as exc:
        print(json.dumps({"passed": False, "error": str(exc)}))
        return 1

if __name__=="__main__":
    sys.exit(main())
