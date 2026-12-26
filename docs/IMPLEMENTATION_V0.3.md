# MADAR V0.3 — compiled source milestone, not a release
Date: 2026-12-26. Resumes V0.2.3 on development/v0.2-source-audit. The user approved implementation of the planned app source and previously withheld APK creation. No APK, AAB, signing or distribution was performed.

## Implemented
- Native Kotlin/Jetpack Compose app and pure Java core module, package com.madar.os, version 0.3.0-dev; Android min API26, compile/target API36. No INTERNET or broad storage/device permissions in the manifest. The application has no mandatory account or server. Gradle Wrapper 9.7.1 generated from verified local Gradle; distribution SHA256 pinned. AGP 9.3.2 / Compose compiler 2.3.0 / stable Compose BOM 2025.09.01; Java17 sources; JDK21 host. Release R8 and resource shrinking configured, not run.
- Arabic RTL/English LTR, dark/light themes, local UI preferences, two-column layout, search and navigation, expandable motion, original MADAR launcher orbit, nine converted Lucide vector icons and verified Noto Sans Arabic font embedded; 34 prepared icons remain in reference lock. No copy of complete upstream apps. Compose-native animations, no Lottie runtime dependency in current source.
- Typed entries and common create/read/update/delete/search/status for all nine destinations. Actual section capabilities:
  - أمانة: income/expense in YER, USD, SAR, exact decimal currency-separated totals (no currency exchange conversion).
  - نهضة: locally recorded tasks/projects/goals and completion.
  - لسان الأمة: saved phrase/translation flashcards, no machine translation model yet.
  - اكتفاء: local inventory quantities and needs.
  - مدرسة: study cards with answer reveal and completion.
  - عقل الأمة: searchable local knowledge notes.
  - وقف المستقبل: personal initiative/endowment records, not financial administration or collection.
  - صدقة مهارة: personal skills/volunteer records; no remote matching platform.
  - بصيرة: local product records, GTIN checksum, selected-image barcode reading using ZXing core; exact local lookup. Product source/label notes are user supplied. Unknown health/ownership/boycott status shown explicitly; no unverified imported data, camera live scan or AI recognition claims.
- SQLite database with per-record AES-256-GCM encryption for title, detail, value, tag and state; Android Keystore key; associated data binds ID, section and update timestamp. ID/section/timestamps are stored as metadata and not encrypted. No destructive migration. When existing ciphertext cannot be decrypted, fail rather than delete or regenerate keys. Up to 10,000 local records; performance with that many records must be measured.
- Portable encrypted backup: PBKDF2-HMAC-SHA256 (600,000 iterations), random 16-byte salt and 12-byte IV, AES-GCM with versioned header, password minimum 10, max payload 8 MB, explicit system file picker. Restore validates all entries transactionally and merges only missing IDs, never overwrites existing records. User must retain password. No plaintext backup auto-export. Android auto-backup disabled to avoid unusable Keystore-dependent backups.
- Explicit unencrypted PDF summary with warning and system document picker (counts and currency totals, no private notes). Rendering and file interaction not device-tested.
- Isolated instrumented test source for encrypted persistence and non-destructive restore with separate test databases/keys; not executed, since it requires a test APK/device.
- Reference-side release budget and signed-pack checks from V0.2.3 preserved. APK cap 100 MB remains a gate, not measured.

## Actual verification
1. Initial Gradle plugin resolution failed twice due unreachable proxy / dependency marker retrieval. Explicit JVM proxy configuration and repository content filtering resolved dependency and compiled source, without disabling TLS.
2. Gradle :app:compileDebugKotlin :app:compileDebugJavaWithJavac :app:compileReleaseKotlin :app:compileReleaseJavaWithJavac --offline succeeded (exit 0) after resolving dependencies, no APK/AAB. Compiled both source variants, and generated only intermediate resource/classes, not a signed package.
3. Java domain/backup CoreSmoke host checks: 28 passed (all nine section models, arithmetic, search, valid/invalid GTIN, invalid fields, password backup round-trip, wrong key, tamper, salt randomness). Previous Python tests: 37/37 passed. Total 65 host checks; no device UI or SQLite runtime claim.
4. Java Android storage and PDF classes independently compiled against installed android-36.jar; AAPT2 compiled 12 UI resources including nine Lucide vectors, one original launcher vector, font and string/style resources. Resources and source compile not equivalent to runtime test.
5. Verified generated wrapper files. No .apk or .aab exists in the project when checked. Toolchain is local; reconstruct using reference/toolchain-lock.json and wrapper.

## Next gates before distribution — not implemented or tested
- The user approved full execution, but this milestone implements a local-record foundation with section-specific functions, not full advanced applications. Actual device acceptance, screen-reader/200% font scaling/RTL, camera/gallery decoder orientation and quality, process recreation, encrypted storage/recovery, offline first launch and migrations, backup/picker/PDF, battery/low-RAM/performance, signed release R8, actual APK size, supported ABI/device installations and updates remain mandatory. App minimum API26 is a design choice; verify devices in Yemen. No guaranteed error-free operation.
- Real AI and on-device translation models, OCR, public licensed catalog/ownership/clinical data, sourced boycott assessments, data pack Android downloader and update workflow, remote community, optional synchronization/conflict resolution, reliable reminders, device authentication and more advanced per-section domain workflows remain unimplemented. No production data-pack URL/signing key exists; no network permission in this build. Never silently substitute fake content. The static catalog verifier is host-only.
- Full resolved runtime SBOM, transitive license/security vulnerability review and dependency locking/verification across all configurations remain release gates. Upstream source licenses and selected icon/font/ZXing license text included. Review AndroidX/other transitive notices and license obligations.
- Keep all APK creation withheld until the user explicitly requests it. At next release step, device test (including the instrumented test), release build/sign using owner's key, inspect real universal APK against scripts/check_release_size.py, apksigner and aapt2 badging; do not publish if any P0 fails.
- No upstream source was overwritten; original manifests and audits retained. No billing or visibility changes.

## Reproduce without APK
    export JAVA_HOME=/path/to/verified/jdk21
    export ANDROID_SDK_ROOT=/path/to/android-sdk
    sh scripts/test_core.sh
    ./gradlew :app:compileDebugKotlin :app:compileDebugJavaWithJavac :app:compileReleaseKotlin :app:compileReleaseJavaWithJavac

When the local verified Gradle is already installed, use scripts/gradle_madar.sh with GRADLE_HOME pointing to it. No assemble, bundle or package APK command is run in these checks.
