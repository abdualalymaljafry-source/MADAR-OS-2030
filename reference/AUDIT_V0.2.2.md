# MADAR V0.2.2 — Preparation gate (2026-12-26)
## Replacement V0.1
The user explicitly waived recovery of the missing original package and authorized a fresh, traceable baseline. The approved preparation baseline is `baseline-v0.1-replacement.json`, not a claim of original archive recovery. It records all 12 original audit candidates and 7 Basira candidates without changing their SHAs, plus two exact Tesseract gitlinks. `baseline-recheck-20261226.json` records successful independent Git/LFS/pin validation of all 19 trees. No third-party source or dataset is redistributed here. The missing-original gate is closed for preparation, not proof of equivalence or production approval. The older audit and PREPARE_NEXT_BUILD.md are history; this file supersedes their deferred preparation status.

## Adoption and substitution decisions
| Source(s) | Decision | Integration boundary |
| --- | --- | --- |
| MMEX 5.6.3 / Kiwix 4.1.0 | Retain exact source references | GPL: design/behavior reference only, evaluate licensed ZIM packs separately. |
| Oppia v0.20 / ODK v2026.4.1 | Stable tag candidates, exact SHAs in release report | Select patterns or individually reviewed components; no full app or forced Firebase. |
| ERPNext v15.129.5 / Decidim v0.32.3 / Kolibri v0.19.5 | Stable release candidates instead of development heads | Optional separate services; not APK dependencies. No deployment. |
| Now in Android | Apache-2.0 architecture reference only | Recent source has alpha/RC dependencies and higher SDK; old release not a sensible fallback. No complete UI stack copied. |
| Argos | Retain verified Python wheel 1.11.1 as research | Host wheel built; not a usable Android runtime. Model and ABI licensing/quality still gate. |
| Discourse / CiviCRM core | Numeric tag candidates v2026.12.0 / 6.21.3 | Optional separate services; tag discovery isn't a verified release build. |
| CiviVolunteer | Remove from proposed active dependencies | Missing root license text, compatibility/security burden; use core CiviCRM activities as optional reference and independently implement local volunteer scheduling when building MADAR. Original pin preserved. |
| Smooth App v4.25.0 / OFF Kotlin v1.0.0 | Reference / stable tag candidate | Flutter source not bundled; prefer API adapter or separately vetted Kotlin library. Maintain OFF database attribution and license separation. |
| ZXing Java | Replace old standalone scanner app with stable core zxing-3.6.0 | Java 8 target compiled under JDK21; EAN-13 and QR encode/decode host smoke passed. No Android runtime claim. |
| ZXing-C++ v3.2.2 | Verified alternative source and published AAR | SHA1 sidecar verified, local SHA256 recorded, archive passes ZIP check, 4 ABIs, min API21. CameraX and Kotlin transitive QA needed. Prefer Java core for initial minimal scope; decide native alternative only after device benchmarks. |
| Tesseract | Exact snapshot with two verified submodule pins; stable 5.5.6 candidate | Optional OCR, separately licensed language data. No source build yet (host lacks suitable Leptonica dev package), no Android OCR runtime approval. |
| Open Beauty Facts meta-repo | Replace as executable dependency with shared Open Food Facts product API contract | Server release v2.132.0 candidate, not bundled (AGPL); use public API with applicable data terms and separate local cache. No bulk import. |
| Two boycott datasets | Quarantine; do not import or redistribute without license and claim validation | Replace automatic classification pipeline plan with source-dated evidence records, manual verified citations; Wikidata Toolkit 0.18.0 downloaded/pin verified under Apache-2.0 as optional structured metadata reference, not boycott classifier. Wikidata entity facts/ownership and barcode prefixes cannot independently prove boycott status. Unknown until evidence reviewed. |

No sources were changed, deleted, or silently upgraded. Release candidates are tag discoveries (not all checked out or built). GPL/AGPL server/reference boundaries are not legal approval. The active product code remains to be created only by explicit request.

## Health, product and Yemen data
Separate nutrition facts from medical guidance, equipment/product records, origin/ownership evidence and boycott assessments. Preserve original records and source dates; keep corrections derived and auditable. Show unknown when incomplete; do not declare a product safe for diabetes, obesity, or other conditions based on brand or a single ingredient. Clinician-reviewed guidance and actual Yemen product coverage are still required. No unlicensed database mirrored. Offline local data packs should be opt-in and updateable. No sensitive data sent to cloud by default.

## Evidence and repeatable checks
- `source-inventory-20261226.json`: root license/notice files and dependency manifest SHA256 within 3 path components; not a complete transitive SBOM.
- `release-candidates-20261226.json`: exact discovered tags and pins. 
- `toolchain-lock.json`: verified Linux x86_64 tooling archive URLs and SHA256, SDK Android 36/platform-tools/build-tools packages. JDK compiler 21, Gradle 9.7.1, sdkmanager, adb and build-tools installed locally. This environment may be temporary; recreate from lock. Some original snapshots require newer API versions or different wrappers; do not change upstream to force compatibility.
- `environment-full-20261226.json`: strict prerequisite check passes, not a build or emulator test.
- `independent-checks-20261226.json`: actual Java core smoke, C++ AAR analysis, Argos wheel, two OSV exact-version HTTP 200 results with empty response. Not whole-project vulnerability clearance, dependency SBOM, Android runtime or app tests.
- Python unit tests: 17 passed. Existing manifest and historical evidence remain unchanged.
- To verify baseline anew without building:
  ```sh
  python3 -m unittest discover -s tests -v
  python3 scripts/source_preflight.py --manifest reference/baseline-v0.1-replacement.json --expected-count 19 --fetch --sources ../madar-upstream --output ../madar-baseline-check.json --jobs 2
  python3 scripts/check_environment.py --strict --output ../madar-environment.json
  ```
- To reproduce Java host smoke after checking out exact stable commit separately:
  ```sh
  mkdir -p ../zxing-classes
  find ../zxing-stable/core/src/main/java -name '*.java' > ../zxing-sources.txt
  javac --release 8 -d ../zxing-classes @../zxing-sources.txt tests/BarcodeSmoke.java
  java -cp ../zxing-classes BarcodeSmoke
  ```

## Gates not complete
No MADAR app/Android scaffold, APK, AAB, code signing, emulator/device test or publication was created. No stable production dependency set exists for a nonexistent app; full transitive SBOM/CVE and licenses, Android wrappers, device/ABI QA, offline/migration/security/performance/accessibility, data review and eight section functionality remain gates for subsequent implementation. Reference-only upstream servers, full apps and incompatible runtimes are not required builds for MADAR; no shortage of infrastructure is hidden by treating them as embedded dependencies. Continue V0.3 only when explicitly authorized. No billing or repository visibility changes.
