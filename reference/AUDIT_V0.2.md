# V0.2 — Source audit (2026-12-26)
Status: partial / no integration approval. Base repository commit: 6171c8d7919e8b79e6412cb3bc350c0e001ca7e1.
The original V0.1 archive was not recovered from the accessible workspace, Library, Drive, or prior context. The 12 SHAs in candidates.json are newly observed default-branch HEAD snapshots, not a replacement for the original pins, not stable release tags, and not approved to integrate.

## Source and dependency screening
| Source | Declared license evidence | Build/compatibility observations | Decision |
|---|---|---|---|
| android-money-manager-ex | License; GPL-3, source notices v3 or later | min API29, compile/target 36, Gradle 9.4.0, Java11 source | behavior reference only; copyleft distribution review |
| oppia-android | LICENSE: Apache-2.0; NOTICE | Bazel 6.6.0, WORKSPACE external Maven and Android rules | evaluate separable learning components only |
| kiwix-android | COPYING, Config source notice: GPL-3 / later | Kotlin, Gradle 9.9.3, API 25 min, compile 37.1, target 37; NDK 27.3.13750724 | ZIM architecture reference; no APK code copying without review |
| getodk/collect | LICENSE.md Apache-2.0 | Gradle 9.8.2, min 26, compile 37, JavaRosa, Firebase build plugins; README says master not production-ready | offline form pattern; select release, avoid forced cloud |
| erpnext | license.txt GPL-3 | Python >=3.14, Frappe >=17.0.0-dev; host Python 3.12 | independent service, not bundled in app |
| decidim | LICENSE-AGPLv3.txt, gemspec AGPL-3.0-or-later | Ruby 3.4.7, Rails gems, 0.33.0.dev | separate optional civic service; review AGPL obligations |
| kolibri | LICENSE MIT | Python package, bundled runtime dependency group, npm assets, 145 LFS files | evaluate standalone offline content service; content licenses separate |
| nowinandroid | LICENSE Apache-2.0 | Gradle 9.7.1, API 24 min, compile 37, target 36; alpha/RC libraries in catalog | reference for modular Kotlin/Compose only; choose stable dependencies |
| argos-translate | LICENSE MIT | Python 1.11.1 package, CTranslate2, SentencePiece, spaCy, language model packages | native Android ABI and model license review needed |
| discourse | LICENSE.txt GPL-2 text | Ruby 4, Rails 8.1, Redis, PostgreSQL | separate optional server; never required for offline |
| civicrm-core | LICENSE, composer.json AGPL-3.0-or-later | PHP ^8.2 and Composer with ext-mysqli, openssl, zip, etc. | separate optional service; AGPL review |
| org.civicrm.volunteer | info.xml declares AGPL-3.0 | 2.4.6; CiviCRM 5.71 compatibility declaration; angularprofiles extension; missing standalone root license text; latest commit mentions SQL injection fix | quarantine until security, dependencies, license full text and compatibility are independently evaluated |

License classification is preliminary engineering screening only. Do not infer licensing of transitive dependencies, language models, article content, fonts, assets or datasets from the root file. Before redistribution, obtain required notices and corresponding-source terms, check all transitive dependencies against the intended MADAR license, and obtain legal review for copyleft/AGPL; service separation alone is not automatic license clearance.

## Evidence
- All 12 candidate repositories shallow-fetched at exact SHA, detached checkout, tracked clean before build, git fsck passed: 72,214 tracked entries. No gitlinks found on these snapshots.
- Kolibri: all 145 LFS objects materialized and `git lfs fsck` passed. Raw archives are not duplicated in MADAR Git; use the reproducible pins.
- integrity-20261226.json records observed actual SHAs, counts, root license-file SHA256 and selected direct dependency manifest SHA256. This is not a full SBOM or a vulnerability scan.
- The retrieval script performs exact-pin and LFS verification; seven isolated unit tests passed and read-only verification completed on all 12 local checkouts. A full re-fetch smoke test is tracked separately.
- Argos: `python3 -m pip wheel --no-deps --no-build-isolation ./upstream/argosopentech__argos-translate -w audit/wheels` exit 0. Wheel `argostranslate-1.11.1-py3-none-any.whl`, 51,282 bytes, SHA256 `9e4f7dc661f53afc96a2776c6990354aee1e25c49b73260dd00d6e660a5c28f5`. ZIP integrity passed. Dependencies not installed and translation not tested.
- Gradle 9.7.1 distribution downloaded and checksum matched published checksum `acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a`. `gradle --version` passed. Now in Android independent `assembleDemoDebug` failed resolving Kotlin DSL plugin 6.7.3 (initial JVM proxy unreachable; curl to plugin POM returned HTTP 200). No source modification, no APK.
- Host has Java 21 runtime, Python 3.12 and Node; lacks full JDK (javac), Android SDK/adb, Bazel, Ruby, PHP and Composer. No independent build success claimed for the other 10 repositories. No Android runtime or airplane-mode test was run. V0.2 gate remains open.

## Reproduce
From this branch (Python 3, Git and Git LFS available):
```sh
python3 -m unittest discover -s tests -v
python3 scripts/source_preflight.py --fetch --sources ../madar-upstream --output ../madar-source-check.json
```
Use `SSL_CERT_FILE` if your environment supplies a trusted CA bundle. Do not disable TLS verification. Fetching public repositories uses disk and bandwidth; source snapshots are not embedded in this private repository.

## V0.3 gate (not started)
1. Recover original V0.1 ZIP and exact pins; compare against newly observed candidates and establish release tags.
2. Build each accepted reference with pinned stable compatible tools in isolated environments; scan resolved dependencies, create SBOM, record security review and applicable attribution.
3. Only then build the MADAR offline-first Android nucleus: Arabic RTL and English, a modular local source of truth (Room/SQLite), Android Keystore-backed encryption, explicit opt-in sync/outbox and PDF reporting. The eight approved section names remain أمانة، نهضة، لسان الأمة، اكتفاء، مدرسة، عقل الأمة، وقف المستقبل، صدقة مهارة. No third-party server must be required for a local operation. Confirm section-level requirements from original V0.1 before implementing them.
4. Data migration, backup/restore, airplane mode and sync conflict tests are release gates; sign the actual APK and verify it.

### Retrieval correction
A fresh Kolibri smoke fetch initially detected non-materialized LFS pointers despite Git objects being present. The fetch tool now initializes local LFS filters before fetch/checkout, without repository hooks, and the repeat on a new directory verified all 145 LFS files. A fresh Argos fetch also passed.

### Android build diagnosis and retry
The `--info` retry confirmed JVM networking used a stale proxy; the exact plugin POM was reachable with curl. I switched Gradle/JVM to the environment-supplied HTTP(S) proxy and imported the supplied CA into a private copy of the Java truststore (no TLS verification disabled). The third attempt successfully resolved Kotlin DSL 6.7.3 and multiple Android/Firebase/Kotlin/Hilt/KSP plugins, then reached further dependency downloads. It hit the defined 120-second time limit (exit 124) during resolution. That supersedes the first connection error; there is still no successful Android build, and a full JDK/SDK is still needed. No dependency versions or upstream source were altered to make a test appear green.
