# نهضة المسلم | Nahdat Al-Muslim

الاسم السابق: MADAR OS 2030. مرحلة التصميم الحالية: v0.7 — Nahda Royal Experience.
منظومة Android موحدة Offline First، عربية RTL وإنجليزية، تضم أمانة، نهضة، لسان الأمة، اكتفاء، مدرسة، عقل الأمة، وقف المستقبل، صدقة مهارة، وبصيرة.
الحزمة المقترحة com.madar.os. المعمارية Modular، Room/SQLite، تشفير وKeystore، مزامنة اختيارية، تقارير PDF. راجع PROJECT_STATE.md وAGENTS.md. المشروع في مرحلة دمج وتحقق تطويرية، وليس إصدارًا إنتاجيًا معتمدًا.

## V0.3 — تنفيذ النواة
أصبح المستودع يحتوي مشروع Android/Compose وJava core قابلًا لترجمة السورس كود. نجحت ترجمة Debug وRelease دون APK. راجع [توثيق التنفيذ والقيود](docs/IMPLEMENTATION_V0.3.md) وPROJECT_STATE.md. لا تعتبره إصدارًا إنتاجيًا قبل اختبارات الأجهزة والتبعيات والبيانات والتوقيع والحجم.

## v0.6 — Open Source Integration (development)
See [current handover](HANDOVER.md), [owner master instructions](MADAR_V06_MASTER_HANDOVER.md), [integration matrix](OPEN_SOURCE_INTEGRATION_MATRIX.md), [tasks](TASKS.md) and [verification](TEST_REPORT.md). Not a commercial release; source integration and host checks are partial, Android acceptance remains blocked.

Follow-up: source compile, Gradle unit tests and both debug APK builds succeeded; APK size/ABI/content/signature checked. No connected test or production release. See TEST_REPORT.md (latest build result).

## v0.7 — Nahda Royal Experience
راجع [الهوية والتصميم](docs/NAHDA_ROYAL_V0.7.md) و[اختبارات المرحلة](TEST_REPORT.md). لا تغيير في معرّف التطبيق أو البيانات.
