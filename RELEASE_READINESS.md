# MADAR OS 2030 — release readiness (P0-2)
Date: 2026-12-26.

**Not approved for APK export or production distribution.** Development branch v0.5, app version unchanged.

| Acceptance area | Status |
|---|---|
| Bundled source coverage | 940 cards / 164,060 B; verified on host; original 143 unchanged. |
| Content QA | Exact normalized duplicates rejected, reproducibility and arithmetic verification passed; independent human editorial/translation review pending. |
| Host QA | 68 Python tests, 28 Java core checks, 309 SectionTools checks, StarterCatalogSmoke passed. |
| External content licensing | No external dataset approved or imported; see LICENSE_REPORT.md. |
| Android Gradle/UI/device | Not run. |
| Production release; identity/signature/ABI/actual size | Not verified; no APK created. |

All four recovery gates are false; export deliberately blocked. 100,000,000-byte APK ceiling unchanged. The TSV byte count is not APK size. No original 100 MB package recovered. Stop before problem 3.

## Historical P0-1 (statistics only)
# MADAR OS 2030 — release readiness (P0 statistics)
Date: 2026-12-26.

**Not approved for APK release or production distribution.**
The version name remains 0.4.0-recovery; the v0.5 branch is a development branch, not a release.

| Acceptance area | Status | Evidence |
|---|---|---|
| Source inventory | Verified on host | config/content-inventory.json; TEST_REPORT.md |
| Java and Python host QA | Verified on host | 28 core checks, 309 tool checks, StarterCatalogSmoke, 60 Python tests |
| Kotlin/Gradle Android compilation | Not run | Android SDK/Gradle unavailable |
| Android emulator / offline first launch / data upgrades | Not run | Instrumented tests not executed |
| Licensed product data and provenance | Blocked | No approved local catalog or validated live coverage |
| Free-text translation, AI, OCR, full knowledge/advanced workflows | Blocked | Not completed or device-tested |
| Privacy/security and distribution review | Blocked | Not completed |
| APK size, ABI, identity and release signing | Not verified | No new APK or production signing |

The authoritative release gate remains config/recovery-readiness.json, all four gates false. Existing 100,000,000 byte ceiling remains; 27,896 bytes is the bundled TSV source size, not APK size. No gate changed or bypassed. Historical v0.3 debug artifact is not a v0.5 production artifact. Do not trigger export until documented acceptance and explicit authorization; no CircleCI costs incurred in P0.

Next: await approval for problem 2. See PROGRESS.md.

## Current v0.6 checkpoint (2026-12-27)
Host/core/ZXing adapter and catalog checks passed; Android configuration failed resolving AGP 9.3.2, Arabic CLI OCR sample failed, no device attached. New UI not verified. Therefore all four gates remain false, hard limit remains 100000000 bytes, previous 65198689-byte APK is historical only. No APK/AAB generated or distributed in this checkpoint. Do not merge draft until build and acceptance pass.

Follow-up: Arabic and English now pass two exact synthetic host CLI tests, but prior failures at other sample sizes and absent device acceptance remain blockers; OSV direct query is preliminary, not full security clearance.

### Latest build status (supersedes earlier failed attempt)
Debug build and instrumentation build now succeeded; 9 Gradle unit tests passed. Actual APK 65039418 bytes, target and hard ceiling achieved, signature scheme v2 debug, all four ABIs and exact 940 cards verified. No attached Android target, no connected tests or commercial release. Existing release gates remain false: product data, advanced workflows, device/upgrade, privacy/security. New debug acceptance evidence: reference/v06-debug-build-verification.json. Native strip and page-size compatibility remain pending; do not export or merge to prior approved branch.

### Advanced round
Release remains blocked: new recurrence/CSV/Grocy host tests pass, but no device or emulator attached. No production approval, no changed gate, no new schema or permissions. Verify Android UI, SAF, offline behavior, upgrade/restore, and native compatibility before release.
Advanced debug build passes size, package identity, catalog, signature and four-ABI checks; Android test APK assembled. No release gate promoted due to missing device acceptance and owner approval.

## v0.7 design checkpoint
Debug compilation, unit tests, debug APK and instrumentation APK builds passed; actual debug APK 65,760,867 bytes (four ABIs, 940 cards, verified package and debug signature). The four pre-existing readiness gates remain unchanged and blocked. Visual device acceptance, accessibility, motion behavior, upgrade/backup/restore and security/distribution acceptance still required. No production APK, AAB, signing or publication. See reference/v07-design-build-verification.json.

### v0.7 CircleCI #34
Actual device test failure supersedes the initial pending-device status: 14/15 passed, 1 failed (arithmetic feedback). Follow-up local compile, unit, debug APK and instrumentation APK build passed; new debug APK 65,762,895 bytes, content/ABI/identity/debug signature verified. Device re-test pending. All four gates remain false; no production signing or artifact export.
