# CircleCI — بناء تجريبي عند الطلب فقط

إعداد الفرع development/v0.2-source-audit للمستودع الخاص MADAR-OS-2030. لم يُشغّل CircleCI أو يُربط الحساب أو يُنشأ APK أثناء إعداد هذه الملفات.

1. افتح https://app.circleci.com/ وسجّل الدخول بحسابك.
2. اربط حساب GitHub واختر المستودع الخاص abdualalymaljafry-source/MADAR-OS-2030 مع أقل الصلاحيات المطلوبة.
3. اختر الفرع development/v0.2-source-audit في Pipeline أو Trigger، لا main (ملف الإعداد محفوظ على فرع التطوير).
4. اختر تشغيل Pipeline يدويًا. المعامل verify_source للقيمة true لتدقيق وترجمة المصدر دون APK، أو build_apk للقيمة true لبناء APK تجريبي. اترك الآخر false لتجنب تشغيل وظيفتين. افتراضيًا كلاهما false ولا تعمل أي workflows.
5. عند نجاح build_debug_on_request افتح job build_debug ثم Artifacts. حمّل MADAR-OS-2030-v0.3-debug.apk وتقرير الحجم والتوقيع والهوية وبصمة SHA256.
6. إذا فشل الفحص لا تعتبر الملف ناجحًا؛ راجع Logs. لا يتم نسخ APK إلى verified-artifacts إلا بعد نجاح فحص الحجم (100,000,000 بايت) وسلامة ZIP والتوقيع وهوية الحزمة وmin/target SDK.

## حدود العمل
- Docker image الرسمي cimg/android:2026.12، JDK21 من الصورة إن توفر وإلا Temurin من toolchain-lock.json مع تحقق SHA256، Android SDK36/build-tools36.0.0، Gradle Wrapper 9.7.1 ببصمته المثبتة. إذا احتاج SDK تراخيص غير مقبولة في الصورة، يفشل التثبيت حتى تُجهز البيئة بدل تجاهل الخطأ.
- لا مفاتيح إنتاج ولا أسرار ولا تسجيل دخول آلي، ولا تغييرات في الفوترة. البناء إن شغّله المستخدم يستهلك موارد CircleCI بحسب خطته.
- ملف APK بنظام Debug للتجربة فقط، لا للإصدار العام. نجاح البناء لا يعني أن الاختبارات على الهاتف أو الميزات المتقدمة قد اكتملت.
- مرجع الإعداد: https://circleci.com/docs/guides/orchestrate/pipeline-variables/ و https://circleci.com/developer/images/image/cimg/android .
