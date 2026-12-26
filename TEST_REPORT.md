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
