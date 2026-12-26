# التقرير النهائي — ضاغط AI

## المعلومات الأساسية
- اسم التطبيق: ضاغط AI
- الحزمة: `com.app.ai_compressor`
- minSdk: 28 | targetSdk: 34 | compileSdk: 36
- المعماريات: arm64-v8a + armeabi-v7a

## المستودع والبناء
- Workflow: `.github/workflows/android-visual-qa.yml`
- Run ID: لم يتم تشغيل GitHub Actions بعد.
- APK النهائي: لم يتم تنزيله بعد.
- R8 وResource Shrinking: مفعّلان في Release.

## النماذج
- Silero VAD، U2-Net، PP-OCRv4، RAFT، PixelMind.
- `lpips_feature.onnx` بديل اختياري، مع اعتماد SSIM عبر FFmpeg للتحقق البصري.

## الفحص البصري
- API 28: لم يُشغّل بعد.
- API 34: لم يُشغّل بعد.
- API 36: لم يُشغّل بعد.
- Goldens الحالية هي ملفات تمهيدية فقط، وستظل النتائج `no_baseline` حتى اعتماد لقطات مرجعية.

## الملاحظات
- لم يتم تشغيل أي build داخل الساندبوكس.
- يتطلب النشر العام ورفع أسرار التوقيع تأكيدًا صريحًا قبل التنفيذ.
