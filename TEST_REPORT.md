# MADAR OS 2030 — P0-2 test report
Date: 2026-12-26. Base d8f70fdd8215d4d97e79ce9ad96976c8607e6ae0.

## Actual host QA
Commands executed from project root:
```sh
mkdir -p p02-classes
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -d p02-classes core/src/main/java/com/madar/core/*.java core/src/test/java/com/madar/core/*.java
java -cp p02-classes com.madar.core.CoreSmoke
java -cp p02-classes com.madar.core.StarterCatalogSmoke
java -cp p02-classes com.madar.core.SectionToolsSmoke
java -cp p02-classes com.madar.core.SectionToolsInventory > p02-classes/runtime-inventory.json
python3 scripts/check_starter_content.py --runtime-report p02-classes/runtime-inventory.json --write-inventory
python3 scripts/check_starter_content.py --runtime-report p02-classes/runtime-inventory.json
python3 scripts/expand_starter_content.py
python3 -m unittest discover -s tests -v
sh -n scripts/test_core.sh
python3 scripts/check_recovery_readiness.py
```
Observed excerpts:
```text
warning: [options] system modules path not set in conjunction with -source 17
PASS 28 Java host domain and backup checks
StarterCatalogSmoke: coverage, Arabic/English search, scope, malformed header, empty, duplicate and unknown section passed; 940 actual cards.
PASS 309 SectionTools checks
P0-2 source verified: 940 cards, 164060 bytes; baseline intact
Ran 68 tests in 0.690s

OK
APK export blocked: licensed_product_catalog_and_provenance, real_translation_knowledge_and_advanced_workflows, android_offline_ui_storage_upgrade_device_acceptance, privacy_security_and_distribution_review
readiness exit=1
```
Inventory verified true, runtime verified true, APK verified false. Content SHA-256 8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e. Added eight Python tests: reproducibility and unchanged baseline; targets and budgets; group counts; arithmetic equation verification; arithmetic prompt verification; reverse language pair; duplicate normalized prompt rejection; changed baseline rejection. Existing 60 tests retained. Arithmetic examples are generated, not a national curriculum. Normalized prompt and exact content deduplication are not proof of semantic uniqueness or editorial quality.

Host toolchain uses Java 21 compiler module with -source/-target 17, not full JDK --release path. Gradle, Android SDK and emulator unavailable in this workspace. Device startup/search UI, APK, runtime performance, external APIs, production signing, security review and independent human language/content validation were NOT performed. No CircleCI run. The release check returning 1 is intentional (fail closed).

## Historical P0-1 report (not current counts)
# MADAR v0.5 P0 — host verification
Date: 2026-12-26.
Scope: reviewed source baseline b53fa4b59f1a32b34deddd3985ed49b44520aec8 plus P0 inventory/validation changes. Full Android toolchain unavailable; Java 21 compiler module available but javac wrapper/ct.sym, Gradle and Android SDK are not available. No APK was created and no CircleCI workflow was started.

## Commands actually executed (from project root)
```sh
mkdir -p p0-classes
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -d p0-classes core/src/main/java/com/madar/core/*.java core/src/test/java/com/madar/core/*.java
java -cp p0-classes com.madar.core.CoreSmoke
java -cp p0-classes com.madar.core.StarterCatalogSmoke
java -cp p0-classes com.madar.core.SectionToolsSmoke
java -cp p0-classes com.madar.core.SectionToolsInventory > p0-classes/runtime-inventory.json
python3 scripts/check_starter_content.py --runtime-report p0-classes/runtime-inventory.json
python3 -m unittest discover -s tests -v
sh -n scripts/test_core.sh
python3 scripts/check_recovery_readiness.py
```
The final command must fail closed while the four gates remain unresolved. Tests executed via direct compiler module, not Gradle, not the full JDK `--release 17` path. Compiler warning: system modules path not set in conjunction with -source 17.

## Actual output excerpts
```text
PASS 28 Java host domain and backup checks
StarterCatalogSmoke: coverage, Arabic/English search, scope, malformed header, empty, duplicate and unknown section passed; 143 actual cards.
PASS 309 SectionTools checks
Ran 60 tests in 0.560s

OK
APK export blocked: licensed_product_catalog_and_provenance, real_translation_knowledge_and_advanced_workflows, android_offline_ui_storage_upgrade_device_acceptance, privacy_security_and_distribution_review
```
Content checker reported `inventory_verified: true`, `runtime_verified: true`, `apk_verified: false`, 143 cards, 27,896 bytes, SHA-256 81c5395224143584781fb26a504327b0d78ac50481bb987ba1a2973b49248486. Actual Java output shows tools 9, drills 144, distinct prompts 144. Full section and kind counts in config/content-inventory.json.

Seven additional Python tests: measured asset totals, stale count rejection, edited text with unchanged count rejection, duplicate content with a different ID rejection, runtime drift rejection, inconsistent runtime count rejection, boolean count rejection. Prior APK export tests use synthetic tool/archive fixtures, not a real APK.

## Reproduction on full JDK 21
Run `JAVA_HOME=/path/to/jdk21 sh scripts/test_core.sh`. Only after intentional source or question changes, recompile Java test sources, emit the runtime report, and run `python3 scripts/check_starter_content.py --runtime-report <runtime-json> --write-inventory`, review the resulting diff, and rerun host QA. Routine verification must not rewrite the committed inventory. No test-pass claim is automatically generated from static content counts.

## Not executed
Android Gradle/Kotlin compilation, connected instrumentation/UI tests, first launch on device, live Open Food Facts request, Android backup/upgrade, security review, APK size/signature. No successful Android release claimed.

## v0.6 checkpoint 1 — 2026-12-27 (new results)
- JDK 21.0.13.1, Gradle 9.7.1 and command-line tools archives verified against existing SHA-256 locks; SDK platform 36/build-tools 36.0.0 and adb restored. `JAVA_HOME=<verified JDK> sh scripts/test_core.sh`: 68 Python passed, 28 Java Core checks passed, 309 SectionTools checks passed; StarterCatalogSmoke/runtime inventory/generator passed (940 cards, 164060 bytes, SHA-256 8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e).
- `JAVA_HOME=<verified JDK> sh scripts/test_offline_barcode.sh <ZXing checkout at 438c36208697bc18759c287beab582d2288ebc21>`: PASS 6 OfflineBarcode checks. Real upstream Java source compiled, adapter used by launcher; QR URL is plain payload, QR numeric GTIN is not misclassified, EAN-13 and EAN-8 valid; invalid dimensions and blank image rejected. JUnit wrapper added but Gradle runner not executed.
- 12 upstream Git connectivity checks passed; root notices hashed; not an application or independent upstream build test.
- Tesseract host CLI version 5.5.0: current bundled source `eng.traineddata` recognized synthetic "MADAR LOCAL OCR" correctly; two Arabic synthetic images yielded empty text despite zero CLI exit. This is a failed Arabic OCR acceptance sample, and host CLI is not Android Tesseract4Android. No new language pack or data substituted.
- Actual Gradle attempt: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --no-daemon` initially failed distribution network. Verified separate Gradle download successfully, then same four tasks invoked through matching `gradle-9.7.1/bin/gradle`, repeated with CA/trusted proxy: root project configuration failed at AGP 9.3.2 plugin artifact `com.android.application:com.android.application.gradle.plugin:9.3.2` unresolved. No tasks completed; no Android compile, Kotlin unit, APK, instrumentation build claimed. `adb devices -l` returned empty; connected tests not run. No CI jobs triggered or costs incurred.
- No new APK, signature, ABI or size evidence. Previous APK size/hash remain historical v0.5.1 evidence only. Production readiness remains blocked.

### OCR follow-up — synthetic host acceptance
`python3 scripts/test_ocr_host.py` (Pillow with RAQM + Tesseract CLI 5.5.0) passed two exact English and Arabic synthetic text samples after using smaller, shaped Arabic text at 300 DPI, automatic page segmentation. At 26/48pt both Arabic lines matched; 36pt missed a line and 60pt returned empty or inaccurate text depending on segmentation. Prior failed samples are retained above. The models are unchanged and both hashes verified. This is a limited host inference success, not Android/UI acceptance or general accuracy assurance.

### SUCCESSFUL Android build — supersedes initial transport failure
Using the exact SHA-256-verified Gradle 9.7.1/JDK 21/SDK36 with dynamic trusted proxy (no change to source repository settings), ran `gradle --no-daemon :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest` on source commit `fc7d16bdab48a2d24ffbe1cf03fe83134a9f092b`. Actual output: **BUILD SUCCESSFUL in 6m 48s; 80 actionable tasks: 80 executed**. JUnit XML: IntegrationRecordsTest 8 tests, OfflineBarcodeTest 1 test, zero failures/errors/skips. The latter repeats the six host adapter assertions; do not count both as independent code coverage.
- Actual debug APK: 65,039,418 bytes, SHA-256 `52c6344377c5b7197c57bf3007ab2af3cf7fc83fd20c2ccfa412ef3d71d2d7ba`.
- Size and archive check passed: target 80,000,000 and hard limit 100,000,000; all four native ABIs present; optional heavy data not packaged. `check_starter_content.py APK` passed 940 cards, 164060 bytes, exact preserved catalog hash. `apksigner verify` passed with debug signature scheme v2. `aapt2 dump badging`: com.madar.os, version 4/0.4.0-recovery intentionally unchanged, min 26 target 36.
- Instrumentation APK assembled successfully; **no Android device or emulator attached, no connected tests run**, no app install, UI, translation inference on Android, OCR on Android or migration acceptance claimed. Native strip warning due to missing NDK strip tools; page-size/device/native compatibility remain open.
- Machine-readable evidence in reference/v06-debug-build-verification.json; no APK/AAB exported/published or production sign. `check_recovery_readiness.py` still returns exit 1; no release gate changed.
- `gradle --offline -I scripts/runtime_sbom.init.gradle :app:madarResolvedRuntimeInventory`: BUILD SUCCESSFUL in 34s, 162 components/163 graph nodes; 161 external Maven resolved runtime coordinates queried via OSV HTTP 200, no vulnerability IDs returned. Separate graph and scan evidence files (see DEPENDENCY_INVENTORY.md); no broad security certification.

### Advanced integrations round — host evidence
- JUnit 4.13.2, JDK 21: 9 new tests against actual lib-recur/Commons CSV artifacts (3 recurrence, 6 CSV), zero failures after correcting the expected fast-forward date (2024-02-29, not 2024-02-28).
- Four additional Grocy snapshot tests against org.json JVM 20250517, all passed after fixing string/numeric field compatibility. These test sources also reside in androidTest; they have NOT been run on Android.
- scripts/test_core.sh: 68 Python, 28 Java core, 309 SectionTools checks passed; 940 starter cards byte-identical (164060 bytes, SHA-256 8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e).
- scripts/test_offline_barcode.sh: 6 checks passed against pinned ZXing source; scripts/test_ocr_host.py: 2 exact synthetic English/Arabic OCR samples passed. No broad accuracy or Android inference claim.
- adb devices returned empty; no connected test executed. New Android vault insert-only test extends isolated device DB test without touching actual user data.
- Two additional repository connectivity checks passed. Six pinned Maven artifacts queried via OSV; no IDs returned; not a safety certification.

### Advanced build acceptance (debug only)
- Exact toolchain Gradle 9.7.1/JDK 21/SDK 36: **BUILD SUCCESSFUL in 8m 13s (80 actionable tasks: 25 executed, 55 up-to-date)** for :app:compileDebugKotlin, :app:testDebugUnitTest, :app:assembleDebug, :app:assembleDebugAndroidTest.
- JUnit XML: 18 tests (8 IntegrationRecords, 1 OfflineBarcode, 9 AdvancedIntegration); zero failures/errors/skips. Nine new tests overlap the independent host run; not counted twice.
- Debug APK **65,731,756 bytes** (692,338 bytes more than previous verified debug APK), SHA-256 c170a0ad130077186a808e920d3bb2c95f88cd464c44382be8054a0d429e47eb. Size target, hard limit, ZIP CRC/structure, exact 940-card content, debug v2 signature, identity and all 4 ABIs verified. Instrumentation APK 1,102,109 bytes assembled but not executed.
- Machine-readable evidence: reference/v06-advanced-build-verification.json. Reproducible independent host check: scripts/test_advanced_host.sh with six SHA-pinned runtime jars plus JUnit/Hamcrest/org.json host tooling. No production artifact published or exported. No device available.
- Runtime SBOM actual task :app:madarResolvedRuntimeInventory: BUILD SUCCESSFUL in 55s. 168 components, 169 graph nodes; 167 external Maven queries OSV returned zero vulnerability IDs.
- Recovery readiness gate still exits 1 (licensed product catalog/provenance, real translation/knowledge/advanced workflows, Android offline/storage/upgrade/device acceptance, privacy/security/distribution review). No gate modification.

## v0.7 — Nahda Royal Experience (2026-12-27)
- `scripts/test_core.sh`: **74 Python tests passed** (68 inherited + six design/source checks); 28 Java Core checks, 309 SectionTools checks and StarterCatalogSmoke passed. Source/embedded 940-card catalog remains precisely 164,060 bytes, SHA-256 8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e.
- First offline Gradle attempt failed resolving un-cached KSP plugin 2.3.16; retry via the current trusted proxy succeeded without version or repository changes. Gradle 9.7.1/JDK21/SDK36: **BUILD SUCCESSFUL in 2m 40s; 80 actionable tasks: 80 executed** for compileDebugKotlin, testDebugUnitTest, assembleDebug, assembleDebugAndroidTest. 18 JUnit tests, zero failures/errors/skips. Warnings: inherited deprecated TabRow and native libraries packaged without stripping.
- Actual debug APK: **65,760,867 bytes**, SHA-256 `0fcb17875526efb4f2cf7dfc1e68379181412546c7e3815f0fc27d77aec67f2e`. Size/ZIP/content and all four ABI checks pass; debug v2 signature verifies; aapt2 confirms Arabic launcher name نهضة المسلم, English Nahdat Al-Muslim and new adaptive icon, unchanged com.madar.os, version 4/0.4.0-recovery, min 26/target 36.
- Added two Android UI test cases (nine destinations and persisted reduced motion). All instrumentation sources built into Android test APK; **not executed**, adb devices empty. No device screenshot, TalkBack, visual animation, upgrade or actual migration acceptance claim.
- Evidence: reference/v07-design-build-verification.json. Readiness still blocked on the four original gates; no release signed or APK exported/published.

## v0.7 — CircleCI #34 failure and follow-up (2026-12-27)
- Actual CircleCI pipeline [#34, android_device_qa #5](https://app.circleci.com/pipelines/gh/abdualalymaljafry-source/MADAR-OS-2030/34/details?useNewPipelines=true&workflowId=b52ecc6b-64c5-430e-b1ef-c0d0a63bb6c7), commit `5e8715a56c34e1cc3d005ad68b30f9c9a978495f`: host regression and API 30 emulator boot succeeded. Device results: 15 tests finished, 1 failed, 0 skipped. `RecoveryUiDeviceTest.firstLaunchAndMathDrill(RecoveryUiDeviceTest.kt:22)`: `java.lang.AssertionError: Failed: assertExists.` Missing Arabic feedback “إجابة صحيحة”. Gradle `:app:connectedDebugAndroidTest FAILED`, BUILD FAILED in 5m 59s. No APK exported.
- Arithmetic kernel independently passes the correct Arabic/Western numeral checks; no evidence of an arithmetic calculation defect. Exact on-device reason for absent feedback not established by the logs. Follow-up explicitly clears input focus after verification, supports IME Done, prevents duplicate evaluation, makes buttons full width, scrolls feedback into view, and strengthens the UI test with real prompt/input/displayed feedback/score assertions for both correct and incorrect answers. No skipped or weakened assertions.
- Follow-up local host check: 74 Python tests, 28 Java checks, 309 SectionTools checks, StarterCatalogSmoke and source/runtime inventory passed. Offline Gradle 9.7.1/JDK21/API36 `compileDebugKotlin testDebugUnitTest assembleDebug assembleDebugAndroidTest`: **BUILD SUCCESSFUL in 43s; 80 actionable tasks: 80 executed**. 18 JUnit tests, 0 failures/errors/skips. Instrumentation assembled but not re-executed locally (no attached device).
- Local debug APK 65,762,895 bytes; SHA-256 `5325c6102de0e4d98c5bee35bb6a8e202fcef5eb03c27defc7d87f5adf506bce`; size/ZIP, debug v2 signature, 4 ABIs, package `com.madar.os`, Arabic/English launcher name and exact 940-card asset verified. Instrumentation APK 1,103,733 bytes. No artifact published or production-signed. All four readiness gates remain blocked. Next: rerun device QA on the follow-up commit, retain failure logs if any.
