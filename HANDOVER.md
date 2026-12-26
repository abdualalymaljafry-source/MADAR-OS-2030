# MADAR v0.6 — تسليم الاستئناف
- تاريخ المراجعة: 2026-12-27. Branch: `development/v0.6-open-source-integration`.
- Verified parent: `2cbca8b5f20ac733e08ca7307f88511b138e520d` (PR #3 head); main and all other original branches are ancestors, no unmerged newer refs found during clone.
- أحدث Commit فعلي: `git rev-parse HEAD` أو صفحة الفرع على GitHub؛ لا تضع SHA ثابتًا داخل commit ذاته (يتغير عند الحفظ). لا تستخدم PR #3 القديم كتقرير حالة للتعديلات الجديدة.
- اقرأ [تعليمات المالك الكاملة](MADAR_V06_MASTER_HANDOVER.md)، [PROJECT_STATE.md](PROJECT_STATE.md)، [TASKS.md](TASKS.md)، [OPEN_SOURCE_INTEGRATION_MATRIX.md](OPEN_SOURCE_INTEGRATION_MATRIX.md)، و[TEST_REPORT.md](TEST_REPORT.md).
- أُعيد تنزيل 12 مصدرًا موثقًا في `reference/v06-source-lock.json` (shallow snapshots; no whole source copied into the app). Root license/notice hashes and exact commits retained. لا تعني التنزيلات دمج كل المكونات.
- Basira: ZXing actual source host compilation and six new checks on the exact production adapter. Active launcher routes QR to selectable text, and valid GTIN to prior product workflow. No QR links opened automatically.
- Lisan: existing Tesseract4Android adapter wired to explicit model download and selected local photo; text can populate the existing ML Kit input. English OCR host sample passed; Arabic samples blank on host; Android/UI test pending.
- Preserve both DB files, 940-card asset, app version, budget, and all readiness gates. No schema change, added dataset, purchase, production upload, or merge.
- NEXT: resolve AGP 9.3.2 dependency retrieval without changing version or TLS; compile/test/assemble on approved environment, confirm Android QR/OCR with airplane mode and valid/invalid inputs, investigate Arabic OCR, verify APK size/ABIs/signature. Then prioritize OpenTasks component selection and Grocy read-only API design with privacy and licenses; complete other sections incrementally. Keep all acceptance gates closed until independently verified.
