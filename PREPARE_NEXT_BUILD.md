# MADAR OS 2030 — V0.2.1 low-cost preparation
Date: 2026-12-26. Continuation of development/v0.2-source-audit, not a new app.
User instruction for this session: preserve upstream data unchanged unless necessary; use inexpensive checks; defer long downloads, SDK setup, full builds, APK creation and costly work. No billing/visibility changes or new application generated.

## Completed and verified
- The original 12 candidate pins remain byte-for-byte unchanged (`reference/candidates.json`).
- Reverified the 12 already present local source snapshots and their LFS materialization, without fetching them again; results in `reference/recheck-20261226.json`.
- Recorded seven supplemental Basira source HEAD pins in separate `reference/basira-candidates.json`. At each pin, fetched README and checked root LICENSE; evidence in `reference/basira-evidence-20261226.json`. These are metadata checks, not 7 locally downloaded builds or approved releases.
- Four supplemental root licenses declare Apache-2.0. The two TechForPalestine dataset repositories and Open Beauty Facts meta-project returned 404 for root LICENSE; do not redistribute data or source from these without finding the applicable license or explicit permission.
- ZXing README confirms maintenance mode and the old scanner app is not compatible with Android 14. Evaluate the core decoding library in MADAR's own future camera flow, not the obsolete application.
- Extended pin validation to support separate manifests (12 or 7) and explicit combined manifest (19), with low concurrency default 2. No automatic refresh or floating dependencies.
- New offline, read-only prerequisite checker; Gradle 9.7.1 exists locally from previous audit, but JDK compiler, Android SDK/platform/build-tools and adb remain absent. Presence is not a build success.
- Added local artifact and credential ignore rules. No secrets or upstream data embedded.
- 15/15 Python unit tests passed. No Android compilation, application generation, API model training, or APK packaging performed in this session.

## Proposed architecture and integration boundaries (not implemented)
Keep app id com.madar.os, Arabic RTL / English and the approved eight sections, plus Basira as an independently togglable feature. Preserve original source trees outside MADAR Git. Prefer a single native Android Kotlin app with local Room/SQLite source of truth, Keystore-backed encryption, explicit opt-in sync and PDF reporting. Do not hard-code a final min/target/compile SDK until device scope and stable tooling are checked.
- Now in Android / Oppia / ODK Collect: select stable compatible components/patterns, avoid bringing complete UI stacks and mandatory Firebase.
- Money Manager Ex / Kiwix: GPL screening; independently implement needed behavior unless license and distribution obligations are approved; Kiwix content remains a separate downloadable pack.
- ERPNext / Decidim / Kolibri / Discourse / CiviCRM / Volunteer: no embedding server runtimes in APK. Evaluate optional service adapters with their own licensing; keep local feature operations possible with no server.
- Argos: wheel build already verified, not Android runtime; evaluate native on-device model/ABI or optional independent service when authorized.
- Basira: OFF Smooth App is Flutter reference, Kotlin/HTTP data adapter candidate; use ZXing core if validated; Tesseract optional OCR and individually licensed language assets. Open Beauty Facts is a meta-repository; use data API under applicable data terms, not treat it as a complete standalone app.
- Product, nutrition and trade records must have distinct version/provenance fields. Keep raw imported records immutable with derived local normalization and corrections separated; no unverified claims, no assumptions from barcode prefixes, no medical diagnoses or blanket safe/unsafe verdicts. Show serving size and total carbohydrates, missing information, source dates and clinician-reviewed informational rules. Do not import the two boycott datasets until license and claim verification are resolved. User reports require moderation.
- Default offline; locally cached or licensed verified data; if product/claim is unknown, display unknown. No personal profiles or scanned photos uploaded by default. Maintain attribution and data terms (Open Food Facts database vs code license are distinct). Data and model downloads should be opt-in and separate from base APK.
- Do not bundle complete reference repos into APK. 85 MB is a planning target, not measured; confirm by analyzing an actual signed artifact later.

## Deferred in cost-saving mode / ordered resume
| Gate | Status | Next action |
| --- | --- | --- |
| Original V0.1 archive and pins | BLOCKED: not found | User attaches original archive or explicitly approves fresh candidate baseline after comparison. Never fabricate. |
| Additional 7 full checkouts | DEFERRED | Fetch exact pins only when needed; no change to source/data. Review licenses before redistribution. |
| Stable release selection and dependency SBOM | DEFERRED | Decide specific stable release versions, check transitive licenses and CVEs; original pins remain as evidence. |
| Full JDK / SDK / adb / platform tools | DEFERRED: absent | Prepare isolated Android build environment upon explicit build authorization; avoid binary downloads now. |
| Independent reference builds | DEFERRED | Resume only accepted components, not every entire upstream app; Gradle proxy fix previously documented; rerun with adequate time budget. |
| MADAR Core and eight sections + Basira | DEFERRED | User requested no application creation during this session. Confirm section features from original specification. |
| Nutrition / trade verification | DEFERRED | Validate data licenses, source provenance, carefully reviewed rules and manual coverage for Yemen. |
| Security, data migration, performance, accessibility, offline device QA | DEFERRED | Test actual implementation, including encryption, backup/restore, opt-in sync and conflict handling, permission denial and airplane mode. |
| APK signing, packaging, install, test, distribution | DEFERRED | No building or signing before explicit authorization. Verify package id, ABI, signatures, install/upgrade and SHA256. Do not modify billing. |

## Quick resume commands (not build commands)
```sh
python3 -m unittest discover -s tests -v
python3 scripts/check_environment.py --strict --output ../madar-tooling-status.json
python3 scripts/source_preflight.py --sources ../madar-upstream --output ../madar-source-check.json --jobs 1
```
Use the following only if supplemental source download is approved (may consume bandwidth and storage):
```sh
python3 scripts/source_preflight.py --manifest reference/basira-candidates.json --expected-count 7 --fetch --sources ../madar-upstream --output ../madar-basira-check.json --jobs 1
```
No build is started by these commands. Failures must be documented rather than bypassed.
