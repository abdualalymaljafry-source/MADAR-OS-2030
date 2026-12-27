# v0.6 direct dependency inventory

Direct declarations from app/build.gradle.kts; transitive SBOM is **not** generated (Gradle resolution failed). Pinned upstream repository details, root license notice hashes and tracked source size: reference/v06-source-lock.json. No dependency version change in this checkpoint.

| Type | Coordinate |
|---|---|
| implementation | `androidx.compose:compose-bom:2025.09.01` |
| implementation | `androidx.activity:activity-compose:1.10.1` |
| implementation | `androidx.compose.ui:ui` |
| implementation | `androidx.compose.foundation:foundation` |
| implementation | `androidx.compose.animation:animation` |
| implementation | `androidx.compose.material3:material3` |
| implementation | `com.google.zxing:core:3.6.0` |
| testImplementation | `junit:junit:4.13.2` |
| androidTestImplementation | `androidx.compose:compose-bom:2025.09.01` |
| androidTestImplementation | `androidx.compose.ui:ui-test-junit4` |
| androidTestImplementation | `androidx.test:runner:1.6.2` |
| androidTestImplementation | `androidx.test.ext:junit:1.2.1` |
| implementation | `androidx.room:room-runtime:2.8.5` |
| implementation | `androidx.room:room-ktx:2.8.5` |
| ksp | `androidx.room:room-compiler:2.8.5` |
| implementation | `net.zetetic:android-database-sqlcipher:4.5.4` |
| implementation | `androidx.sqlite:sqlite-ktx:2.4.0` |
| implementation | `androidx.security:security-crypto:1.1.0-alpha06` |
| implementation | `com.google.mlkit:translate:17.0.3` |
| implementation | `com.google.android.gms:play-services-mlkit-text-recognition:19.0.2` |
| implementation | `cz.adaptech.tesseract4android:tesseract4android:4.7.0` |
| implementation | `androidx.camera:camera-camera2:1.4.0` |
| implementation | `androidx.camera:camera-lifecycle:1.4.0` |
| implementation | `androidx.camera:camera-view:1.4.0` |
| implementation | `com.google.android.gms:play-services-mlkit-barcode-scanning:18.3.1` |
| implementation | `com.squareup.okhttp3:okhttp:4.12.0` |
| implementation | `androidx.lifecycle:lifecycle-runtime-compose:2.8.6` |
| implementation | `androidx.compose.material:material-icons-core` |
| implementation | `androidx.navigation:navigation-compose:2.8.3` |

Plugins: AGP 9.3.2; Kotlin Compose plugin 2.3.0; KSP 2.3.16. Gradle 9.7.1. Local module `:core` unchanged.

Activated path: ZXing 3.6.0, Apache-2.0, original upstream commit 438c36208697bc18759c287beab582d2288ebc21; no source modification to the library. Uses core MultiFormatReader and MultiFormatWriter in tests; new adapter `OfflineBarcode.java`. License retained and NOTICE bundled. Tesseract4Android 4.7.0 f19e6d378c9695f0357258d5875f0dd40e011c24 root Apache-2.0; existing OcrEngine with unchanged models and new OcrInputPanel. No AAR size measurement or native compatibility evidence in this checkpoint.

ML Kit translation and Open Food Facts API remain existing integrations with separate provider/data terms; no new external content data. Complete SBOM, artifact versions, vulnerability review and SDK terms are pending; a direct dependency list is not a complete SBOM.

Follow-up: 19 direct explicitly versioned Maven declaration queries returned no OSV vulnerability IDs (HTTP 200; reference/v06-direct-osv.json). This is not the complete dependency graph or SBOM.

## Latest resolved debug runtime SBOM (supersedes direct-only state)
Successfully executed `gradle --offline -I scripts/runtime_sbom.init.gradle :app:madarResolvedRuntimeInventory`: 162 components (161 external Maven coordinates plus local :core), 163 dependency nodes including app root, no unresolved runtime dependencies. CycloneDX 1.6 JSON: `reference/v06-debug-runtime-bom.cdx.json`. It is a resolved graph, not a full artifact/native/license SBOM. OSV batch query of all 161 resolved Maven coordinates returned HTTP 200 with no vulnerability IDs; exact query evidence `reference/v06-runtime-osv.json`. Native binaries, plugin/compiler and test graphs, artifact hashes/licensing and SDK privacy are not covered. Do not infer zero security risk.

### Advanced dependency delta
See reference/v06-advanced-source-lock.json for versions, source commits, JAR sizes/hashes and license inventory. Two direct libraries: org.dmfs:lib-recur:0.17.1 and org.apache.commons:commons-csv:1.14.1; artifact POM dependencies: rfc5545-datetime:0.3, jems2:2.23.1, commons-io:2.20.0, commons-codec:1.19.0. All Apache-2.0. Grocy snapshot uses Android platform org.json; host verification only uses external org.json 20250517 in temporary tooling, not a shipped dependency. Previous SBOM is historical pending reconciling the new resolved graph.
Updated resolved runtime SBOM succeeded in 55s: 168 components, 169 graph nodes including the app, 167 external Maven coordinates (six more than the prior scan). Current graph: reference/v06-advanced-runtime-bom.cdx.json. OSV batch query for all 167: no vulnerability IDs returned (reference/v06-advanced-runtime-osv.json). Scope remains resolved debug Maven graph, not native/plugin/SDK analysis.
