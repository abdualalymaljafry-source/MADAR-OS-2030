# MADAR OS 2030 — v0.5.1 integration verification

- Parent: `a2aee89662330fd6f5b317b2dee8bdb22e130945`
- Target: `feature/v0.5-production-integration`; no merge into main or development.
- Scope: critical fixes 1–5, developer/debug verification, not commercial release acceptance.
- Android API: min 26, target/compile 36; applicationId `com.madar.os`; existing versionCode 4 and versionName 0.4.0-recovery retained.
- Kotlin 2.3.0, AGP 9.3.2, Gradle 9.7.1, KSP 2.3.16, Room runtime/ktx/compiler 2.8.5, Compose BOM 2025.09.01.

## Actual changes
- Room 2.8.5 resolves the previously observed KSP `unexpected jvm signature V` failure. Scoped Google Maven groups and JitPack Tesseract module only; no TLS bypass or repository policy relaxation.
- Real ML Kit inference with explicit Wi-Fi model download, model inventory check, closed translator resources and explicit local save. Available from the launcher Lisan UI, alongside existing phrasebooks; ONNX placeholder cannot return input as a translation.
- SQLCipher Room database is separate from legacy `madar.db`; explicit migrations only, no destructive fallback, no implicit key replacement. Current launcher continues using the existing encrypted LocalStore for all personal records. Room preview navigation and entities are not activated for personal data migration; schema/data migration and device acceptance remain pending.
- Lifecycle-aware collection in candidate screens; fix invalid Compose tab API and history constructor.
- Existing strict TSV loader used in launcher and candidate Madrasa UI (150 school cards out of 940 total); existing private lessons preserved. Added source-attributed opt-in product save without replacing existing local records, exact legacy-decimal transaction filters, and candidate Room transaction route.
- Preserve original traineddata files in Git. Existing release-budget policy forbids optional model files in APK: excluded traineddata from packaging, selected official unbundled Google Play services OCR/barcode libraries, kept first-run offline ZXing decoder, compressed native libraries. The OCR pack downloader pins an immutable repository commit, exact byte length and SHA-256, installs atomically; both download URLs independently retrieved and compared to repository source. OCR and live camera UI remain outside this fix package. No automatic model downloads added to app startup.

## Executed checks (2026-12-26)
```text
:app:dependencies --configuration debugRuntimeClasspath
BUILD SUCCESSFUL in 44s
No FAILED markers in the dependency report.

:app:compileDebugKotlin (Room/KSP fix before UI integration)
> Task :app:kspDebugKotlin
> Task :app:compileDebugKotlin
BUILD SUCCESSFUL in 1m 14s

./gradlew :app:compileDebugKotlin :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest --no-daemon --stacktrace
> Task :app:compileDebugKotlin
> Task :app:assembleDebug
> Task :app:testDebugUnitTest
> Task :app:assembleDebugAndroidTest
BUILD SUCCESSFUL in 54s
79 actionable tasks: 47 executed, 32 up-to-date

IntegrationRecordsTest: tests=8, failures=0, errors=0, skipped=0
PASS 28 Java host domain and backup checks
StarterCatalogSmoke: coverage, Arabic/English search, scope, malformed header, empty, duplicate and unknown section passed; 940 actual cards.
PASS 309 SectionTools checks
Ran 68 tests
OK
```

Debug APK locally verified (not published or exported):
- Bytes: **65198689**; budget 100000000; engineering target 80000000 also met.
- SHA-256: `31d13efa372716c3dd88dde8851a3180192ba94423d892e6e30975155c68ffae`
- `check_release_size.py`: passed=true, errors=[], native_abis=[arm64-v8a, armeabi-v7a, x86, x86_64].
- `check_starter_content.py APK`: apk_verified=true, 940 cards / 164060 bytes; catalog SHA-256 `8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e`.
- `apksigner verify`: Verifies, scheme v2 true, Android Debug signer only.
- `aapt2 dump badging`: com.madar.os, minSdk 26, targetSdk 36, four ABIs.
- OCR source files: ara 1432056 bytes, eng 4113088 bytes, SHA-256 respectively `e3206d3dc87fd50c24a0fb9f01838615911d25168f4e64415244b67d2bb3e729` and `7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2`; exact byte comparison with pinned remote downloads passed.
- Protected original paths, owner-maintained documents, catalogs, and existing files preserved. The prior upload manifest is historical; intentionally changed integration files no longer match that earlier snapshot.

## Remaining acceptance gates (NOT passed)
- No Android device/emulator attached; the Android-test APK compiled but no instrumentation/device tests executed. No live translation inference, OCR, device upgrade/migration, live product lookup or UI acceptance claimed. Three new device tests are compiled, not executed.
- Native library strip warning (some libraries packaged as supplied); compatibility, native page-size, complete third-party license/security and SDK privacy review still pending.
- No release signing or release APK, no release or APK upload; no CircleCI execution or PR merge. No change to original readiness gates. Actual `check_recovery_readiness.py` exit 1:
```
APK export blocked: licensed_product_catalog_and_provenance, real_translation_knowledge_and_advanced_workflows, android_offline_ui_storage_upgrade_device_acceptance, privacy_security_and_distribution_review
```
- No full AI/RAG, bulk licensed product database, production Room migration or remaining advanced feature acceptance. This is an integration repair, not a declaration of completion of the entire commercial roadmap.

Official references: https://developer.android.com/jetpack/androidx/releases/room ; https://github.com/google/ksp/releases/tag/2.3.16 ; https://developers.google.com/ml-kit/vision/text-recognition/v2/android ; https://developers.google.com/ml-kit/vision/barcode-scanning/android ; https://developers.google.com/ml-kit/language/translation/android .
