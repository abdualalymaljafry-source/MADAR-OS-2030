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
