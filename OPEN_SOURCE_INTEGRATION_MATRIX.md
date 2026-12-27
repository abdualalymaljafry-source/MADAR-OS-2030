# v0.6 — source integration matrix (initial checkpoint)
Exact downloaded refs, byte counts, root license/notice hashes and Git connectivity results: `reference/v06-source-lock.json`. Root licenses are preliminary, not a transitive legal or vulnerability review. Pinned tags are selected compatible/reference candidates; not all are proven latest stable. All twelve shallow checkouts are local; no whole application bundled.

| Section | Source and root license | Method and current status | Next actual acceptance |
|---|---|---|---|
| أمانة | Android MMEX 5.6.3 GPL-3.0, min API29 | Rejected direct incorporation pending distribution obligations/API26; existing BigDecimal vault remains | Select permissive ledger/CSV component, exact currency unit tests, report reconciliation; evaluate optional separate service |
| نهضة | OpenTasks 3ccb6f9 Apache-2.0; NOTICE present | Source Code Reuse candidate, not imported; Android provider/model dependencies need isolation | Select pure task recurrence or priority component with its required license/deps; test scheduling and no loss of tasks |
| لسان | Tesseract 5.5.6, Tesseract4Android 4.7.0 Apache-2.0 | Library Dependency already declared; newly wired OCR image picker to ML Kit input, no new binary dependency. Optional Content Pack (two pinned traineddata files, explicit integrity checks); Android not verified | English/Arabic device inference, text language switching, translation offline, improve Arabic failed host samples; TTS/STT and spaced repetition pending |
| اكتفاء | Grocy v4.8.1 MIT | API Integration candidate only; PHP server/SQL architecture not embedded | Design opt-in read-only API mapping and conflict rules or select native component; verify minimum stock, dates, units and prices |
| مدرسة | Oppia v0.20 Apache-2.0; Kolibri v0.19.5 MIT | Optional Content Pack candidate, no content approved; Bazel/native versus Python services | Verify course/media redistribution separately; quizzes, progress, pack importer |
| عقل | Kiwix 4.1.0 GPL-3.0 | Optional Content Pack / Separate Service candidate; no ZIM runtime or archive approved | Select compatible ZIM reader and licensed archive; profile resources and locally test inference before AI claims |
| وقف | Decidim v0.32.3 AGPL-3.0 | Separate Service candidate; Rails app not embedded, no deployment/fundraising | Review API/consent/AGPL boundary; local milestones and impact acceptance |
| صدقة | CiviCRM 6.21.3 AGPL-3.0 | Separate Service candidate; PHP not embedded | Consent, API auth, actual verified opportunities/hours; no fake records |
| بصيرة | ZXing zxing-3.6.0 Apache-2.0; OFF Kotlin v1.0.0 Apache-2.0 | Library Dependency (ZXing core unchanged; new OfflineBarcode adapter compiled against its pinned source, six host checks); prior OFF API Integration retained; OFF Kotlin not imported | Android image QR/GTIN tests, live camera, OCR labels, licensed catalog, source attribution; network lookup remains explicit |

No GPL/AGPL source is incorporated in MADAR in this checkpoint. Commercial use is not prohibited merely because a project is copyleft; distribution/source obligations need owner/legal acceptance. No external datasets, content media, or ZIM packs added. The direct app build remains unverified for new Kotlin wiring; no PR merge.

Latest follow-up: Android code compiles, 9 Gradle unit tests passed and both APK builds succeeded; new OCR panel and QR routing are included in the compiled app. No device inference/UI behavior tested. English and Arabic synthetic host samples passed with accuracy limitations documented. All other section integration methods remain candidates unless explicitly marked otherwise.

### Advanced functions round (2026-12-27)
| Section | Integration | Verification boundary |
|---|---|---|
| Nahda | Library Dependency: OpenTasks' recurrence engine family, lib-recur 0.17.1 (OpenTasks snapshot uses 0.12.2). RFC 5545 all-day daily/weekly/monthly/yearly, interval, upcoming preview and deterministic insert-only occurrences; no copied OpenTasks provider/UI. | 3 new host tests; no device UI or notification acceptance. |
| Amanah | Library Dependency: Apache Commons CSV 1.14.1; MADAR v1 CSV exchange, exact Domain decimals, Arabic multiline quoting, formula escaping, bounded import, explicit preview and insert-only transaction. | 6 new host tests; no MMEX-format claim or automatic sync; SAF and vault device acceptance pending. |
| Iktifa | API Integration (offline response-format subset only): official Grocy GET /api/stock JSON snapshot; temporary local preview, search, below-minimum quantity, next due date. No server, network, writes, or credentials. | 4 synthetic host tests against org.json JVM implementation; Android parser/SAF acceptance pending; no live Grocy API verification. |
Other sections retain the previous integrations. Two additional upstream source checkouts with exact pins and six new runtime artifact hashes in reference/v06-advanced-source-lock.json. No new content packs.
