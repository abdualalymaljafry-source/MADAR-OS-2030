# MADAR content sources — P0-2, 2026-12-26

## Bundled source (actual)
- `app/src/main/assets/content/starter-v1.tsv`: UTF-8, 940 bilingual cards, 164,060 bytes.
- Original 143 rows retained byte-for-byte (27,896-byte prefix, SHA-256 81c5395224143584781fb26a504327b0d78ac50481bb987ba1a2973b49248486), inherited from d8f70fdd8215d4d97e79ce9ad96976c8607e6ae0.
- New rows carry `p02-` IDs:
  - `p02-vocab-*` (415): 83 editorial Arabic/English vocabulary pairs, each with a vocabulary card and four phrase practice variants. Source: `content/p02-vocabulary.tsv`. This is not a dictionary corpus or free-text translation engine.
  - `p02-math-*` (142): original parameterized arithmetic flashcards, with numerical answers and workings; distinct from the pre-existing 144 runtime drills. Source: `scripts/expand_starter_content.py`. Not aligned to a national curriculum.
  - `p02-guide-*` (240): original bilingual micro-guides, including 80 general knowledge definitions. Source: `content/p02-guides.tsv`. No encyclopedia articles, user records, product catalog, real opportunities, or donation records.
- These additions are AI-assisted editorial writing, not extracted from an upstream collection. The source tables and deterministic generator are retained for review. No external corpus, product record, image, executable model, or third-party code was imported. Automated checks do not certify translation or pedagogical quality; independent bilingual/editorial review remains outstanding.
- The generated TSV is the runtime asset; editorial source tables are outside Android assets and are not additional bundled content.

## Content budget — decimal bytes, source only
| Section | Previous | Actual | Measured bytes | Planning ceiling |
|---|---:|---:|---:|---:|
| AMANAH | 5 | 30 | 8420 | 300000 |
| NAHDA | 5 | 30 | 7555 | 300000 |
| LISAN | 85 | 500 | 71502 | 1500000 |
| IKTIFA | 5 | 40 | 9917 | 400000 |
| MADRASA | 8 | 150 | 18538 | 2000000 |
| AQL | 20 | 100 | 24753 | 1500000 |
| WAQF | 5 | 25 | 6244 | 300000 |
| SADAQA | 5 | 25 | 6377 | 300000 |
| BASIRA | 5 | 40 | 10737 | 400000 |
| Header | — | — | 17 | — |
| Total | 143 | 940 | 164060 | 7000000 |

The existing stricter 1,000,000-byte TSV cap and 1,000-card limit are retained; no relaxation. The 7 MB planning allocation is within the existing 8 MB starter-data budget, not a required size target. No APK size is measured.

## Optional packs — proposed only, not bundled or implemented
| Candidate | Intended section / content | Current decision |
|---|---|---|
| Open Food Facts | BASIRA, attributed product records | Defer bulk snapshot; existing live lookup unchanged and not tested here. |
| Kiwix/Wikimedia | AQL, selected Arabic knowledge ZIM | Defer; select a specific archive and inspect per-resource rights and actual size. |
| Kolibri | MADRASA, curated educational materials | Defer; approve channel/resource-level permissions and curriculum suitability. |
| Oppia | MADRASA, selected lessons | Defer; specific lesson rights and media compatibility not cleared. |
| Licensed bilingual dictionary / language model | LISAN | Defer; no exact edition, Android runtime or license approved. |

Official licensing references and conditions in LICENSE_REPORT.md. Future packs require explicit user download, version, locale, measured download/install size, origin, license notices, SHA-256, signed manifest, import validation and offline tests. No executable code via content packs; no pack downloader, signing key or production pack delivered in P0-2. Larger packs stay outside the universal APK. The original missing 100 MB artifact is not restored.

## v0.6 checkpoint 1
Source catalog is unchanged: 940 cards / 164060 bytes / SHA-256 `8f7a17ec25aa1fc8a4faea272e93d230711c929fdcacb80fa180e32141b7223e`; runtime inventory and generator rechecked. No new external product records, curriculum, ZIM, model binary or database was added. Original two OCR file hashes unchanged; OCR model download still explicit. Downloaded upstream code trees outside APK are documented in reference/v06-source-lock.json; no content license is inferred from code license.

### Advanced round
No new bundled data or externally sourced personal records. Imported CSV and Grocy snapshots are user-selected local files; Grocy source schema reference is v4.8.1, no database or server embedded. 940-card catalog remains unchanged (164060 bytes, exact previous SHA-256).
