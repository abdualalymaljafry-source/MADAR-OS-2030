# Content license review — P0-2 (2026-12-26)
Scope: content additions only; not a certification of all app code, third-party dependencies, trademarks, privacy, educational or distribution rights.

## Bundled
- Existing 143 editorial cards: provenance inherited from recovery; unchanged. Recovery describes them as original editorial content.
- New 797 cards: original AI-assisted editorial text and arithmetic examples prepared for MADAR, with editable sources identified in DATA_SOURCES.md. No third-party dataset, article, course, image or code was imported. No license for the project as a whole is assigned or changed in this work. Project owner should confirm distribution terms and human editorial approval before production. No claim of exclusive human authorship, exhaustive copyright clearance or independent review.

## External candidates, reviewed for future selection only
| Source | Licensing information / conditions | Decision |
|---|---|---|
| Open Food Facts | [Official API documentation](https://openfoodfacts.github.io/openfoodfacts-server/api/): ODbL for database, DbCL for individual contents, CC BY-SA for product images (possible additional rights). Review attribution, database share-alike obligations and separate personal data. The linked detailed terms page could not be read here (robots restriction). | No new import, images, live calls or bulk cache. |
| Kiwix / Wikimedia | [Kiwix format](https://get.kiwix.org/en/faq-items/how-does-kiwix-work/), [Kiwix catalog](https://get.kiwix.org/en/solutions/catalog/), [Wikimedia developer guidelines](https://foundation.wikimedia.org/wiki/Legal:Wikimedia_Developer_App_Guidelines): Wikipedia text generally CC BY-SA 4.0; some also GFDL; media can differ. Credit authors, preserve equivalent license for adaptations, indicate modifications; inspect specific archive and per-file terms. ZIM is a format, not a blanket content license. | No specific ZIM selected or imported. |
| Kolibri | [Learning Equality channel sharing guidance](https://community.learningequality.org/t/read-me-first-sharing-your-own-channels/2038): verify permission to redistribute offline and label each resource's license. No single license for all channel resources. | No channel or resources imported; no Yemeni curriculum coverage asserted. |
| Oppia | [Terms](https://www.oppia.org/terms) search result describes educational content, but full terms were not readable through the retrieval route; precise lesson/media permissions not confirmed. [Project site](https://www.oppia.org/) describes lessons. | No lesson, media or code imported until specific licensing is verified. |

No external candidate was cleared for bundling or distribution in this phase. All four release gates remain false. Before external import, record precise version/URL, item or archive checksum, original attribution, license text, redistribution/adaptation terms, media exceptions, modifications, compatibility and review decision. No upstream license notices changed or removed.

## v0.6 checkpoint 1
Twelve official repository root license/notice files inspected and hashed (reference/v06-source-lock.json). ZXing Apache-2.0 and Tesseract4Android Apache-2.0 notices additionally preserved in app assets; previous notices unchanged. Existing library dependencies reused through MADAR adapters, no GPL/AGPL source copied. MMEX/Kiwix direct GPL integration deferred; CiviCRM/Decidim AGPL separate service candidates only. Grocy MIT and OpenTasks/Oppia Apache-2.0, Kolibri MIT are candidates, not completed integrations. Review exact transitive licenses/data terms and CVEs before distribution; this is not legal clearance. No content licenses changed and no new external data imported.
