# Reference sources — V0.2
These are development/head candidates observed on 2026-12-26, not the unavailable original V0.1 pins. Do not use them as approved dependencies. `candidates.json` is the reproducible manifest; `integrity-20261226.json` is the initial observed evidence; `AUDIT_V0.2.md` explains screening, limitations and build status.

Download and verify with `python3 scripts/source_preflight.py --fetch --sources ../madar-upstream --output ../madar-source-check.json` from the repository root. The reference trees are kept outside the MADAR repository. No third-party source has been copied into MADAR; their respective license and notices remain part of their original Git checkouts.

## V0.2.2 (current preparation baseline)
The user authorized replacing the missing original V0.1 archive with a traceable fresh baseline. Use [baseline-v0.1-replacement.json](baseline-v0.1-replacement.json) and [AUDIT_V0.2.2.md](AUDIT_V0.2.2.md), not the older 12-entry manifest as the full baseline. All 19 pins and two explicitly pinned submodules passed recheck. This replaces the missing-original **preparation gate**, not the original bytes or production dependency approval.
