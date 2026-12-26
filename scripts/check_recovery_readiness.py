#!/usr/bin/env python3
"""Fail closed on incomplete recovery. This gate does not claim to verify device evidence."""
import json
from pathlib import Path
import sys
p=Path(__file__).resolve().parents[1]/"config/recovery-readiness.json"
required={"licensed_product_catalog_and_provenance","real_translation_knowledge_and_advanced_workflows","android_offline_ui_storage_upgrade_device_acceptance","privacy_security_and_distribution_review"}
try:
    state=json.loads(p.read_text())
    rows=state["gates"]
    if state["schema"]!=1 or len(rows)!=len(required) or {r["id"] for r in rows}!=required:
        raise ValueError("Missing or invalid readiness gates")
    blocked=[r["id"] for r in rows if r["passed"] is not True or not isinstance(r["evidence"],str) or not r["evidence"].strip()]
    if blocked:
        print("APK export blocked: "+", ".join(blocked),file=sys.stderr)
        sys.exit(1)
    print("Recorded release review gates cleared; actual APK integrity/content/signature checks still required.")
except (OSError,ValueError,KeyError,TypeError) as exc:
    print("APK export blocked: "+str(exc),file=sys.stderr)
    sys.exit(1)
