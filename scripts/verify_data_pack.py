#!/usr/bin/env python3
"""Host-side verification for signed, optional data packs. Never downloads or executes code."""
import argparse
import hashlib
import json
import pathlib
import re
import subprocess
import sys
import tempfile
from urllib.parse import urlsplit

KINDS = {"product_catalog": {".sqlite", ".json"}, "knowledge": {".zim", ".pdf", ".json"}, "translation_model": {".onnx", ".safetensors"}, "ocr_language": {".traineddata"}, "vision_model": {".tflite", ".onnx"}}
MAX_PACK_BYTES = 2_000_000_000
ID = re.compile(r"[a-z0-9][a-z0-9_-]{0,63}")
SHA = re.compile(r"[0-9a-f]{64}")

def reject_duplicate_keys(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError("duplicate JSON key")
        result[key] = value
    return result

def validate_manifest(manifest, catalog_hosts):
    if not isinstance(manifest, dict) or set(manifest) != {"schema", "sequence", "packs"} or type(manifest["schema"]) is not int or manifest["schema"] != 1 or type(manifest["sequence"]) is not int or manifest["sequence"] < 1:
        raise ValueError("unsupported manifest schema")
    packs = manifest["packs"]
    if not isinstance(packs, list) or len(packs) > 1000:
        raise ValueError("invalid pack list")
    result = {}
    for row in packs:
        if not isinstance(row, dict) or set(row) != {"id", "kind", "version", "url", "bytes", "sha256", "filename", "license", "source", "min_app_version"}:
            raise ValueError("invalid pack fields")
        if not isinstance(row["id"], str) or not ID.fullmatch(row["id"]) or row["id"] in result:
            raise ValueError("invalid or duplicate pack id")
        if not isinstance(row["kind"], str) or row["kind"] not in KINDS:
            raise ValueError("invalid pack kind")
        name = row["filename"]
        if not isinstance(name, str) or not re.fullmatch(r"[a-zA-Z0-9_-][a-zA-Z0-9_.-]{0,127}", name) or pathlib.PurePosixPath(name).suffix.lower() not in KINDS[row["kind"]]:
            raise ValueError("invalid data filename or extension")
        for key in ("version", "min_app_version"):
            if type(row[key]) is not int or row[key] < 1:
                raise ValueError("invalid version")
        if type(row["bytes"]) is not int or not 0 < row["bytes"] <= MAX_PACK_BYTES or not isinstance(row["sha256"], str) or not SHA.fullmatch(row["sha256"]):
            raise ValueError("invalid size or digest")
        if not isinstance(row["url"], str) or not isinstance(row["source"], str) or not isinstance(row["license"], str) or not row["license"].strip():
            raise ValueError("missing provenance or license")
        for key in ("url", "source"):
            url = urlsplit(row[key])
            if url.scheme != "https" or not url.hostname or url.username or url.password or url.fragment:
                raise ValueError("invalid HTTPS URL")
            if key == "url" and (url.hostname not in catalog_hosts or url.port not in (None, 443)):
                raise ValueError("untrusted pack host")
        result[row["id"]] = row
    return result

def verify_signature(manifest, signature, public_key):
    result = subprocess.run(["openssl", "pkeyutl", "-verify", "-pubin", "-inkey", str(public_key), "-rawin", "-in", str(manifest), "-sigfile", str(signature)], capture_output=True, timeout=15)
    if result.returncode:
        raise ValueError("catalog signature verification failed")

def verify_payload(row, path):
    path = pathlib.Path(path)
    if path.name != row["filename"] or path.stat().st_size != row["bytes"]:
        raise ValueError("payload filename or size mismatch")
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    if digest.hexdigest() != row["sha256"]:
        raise ValueError("payload SHA256 mismatch")

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("manifest", type=pathlib.Path)
    p.add_argument("signature", type=pathlib.Path)
    p.add_argument("public_key", type=pathlib.Path, help="trusted key from independent configuration, not downloaded with catalog")
    p.add_argument("--host", action="append", required=True)
    p.add_argument("--min-sequence", type=int, required=True)
    p.add_argument("--app-version", type=int, required=True)
    p.add_argument("--pack-id")
    p.add_argument("--payload", type=pathlib.Path)
    a = p.parse_args()
    try:
        if a.manifest.stat().st_size > 2_000_000 or a.signature.stat().st_size != 64:
            raise ValueError("catalog or Ed25519 signature size invalid")
        raw = a.manifest.read_bytes()
        sig = a.signature.read_bytes()
        if len(raw) > 2_000_000 or len(sig) != 64:
            raise ValueError("catalog or signature size invalid")
        # Verify and parse the very same bytes; do not re-read a potentially replaced file.
        with tempfile.TemporaryDirectory() as temp:
            snapshot = pathlib.Path(temp) / "catalog.json"
            signature_snapshot = pathlib.Path(temp) / "catalog.sig"
            snapshot.write_bytes(raw)
            signature_snapshot.write_bytes(sig)
            verify_signature(snapshot, signature_snapshot, a.public_key)
        data = json.loads(raw, object_pairs_hook=reject_duplicate_keys)
        rows = validate_manifest(data, set(a.host))
        if a.min_sequence < 1 or a.app_version < 1 or data["sequence"] < a.min_sequence:
            raise ValueError("catalog replay or invalid app version state")
        if bool(a.pack_id) != bool(a.payload):
            raise ValueError("pack-id and payload must be provided together")
        if a.pack_id:
            row = rows[a.pack_id]
            if row["min_app_version"] > a.app_version:
                raise ValueError("pack is incompatible with this app version")
            verify_payload(row, a.payload)
        print(json.dumps({"passed": True, "sequence": data["sequence"], "pack_count": len(rows), "payload_verified": bool(a.pack_id), "scope": "signature/metadata and optional bytes only; content safety, parser validation and installation are separate"}))
        return 0
    except (OSError, ValueError, KeyError, TypeError, UnicodeError, subprocess.SubprocessError) as exc:
        print(json.dumps({"passed": False, "error": str(exc)}))
        return 1

if __name__ == "__main__":
    sys.exit(main())
