# Android Visual QA — ضاغط AI

- الاسم: ضاغط AI
- الحزمة: `com.app.ai_compressor`
- النشاط: `com.app.ai_compressor.MainActivity`
- Push يشغّل Quick Build، و`workflow_dispatch` يشغّل Full QA مع R8 والتوقيع والمحاكيات API 28/34/36.
- حلقة الإصلاح: حتى 4 محاولات.
- عتبة المقارنة: 2% normalized mean absolute RGB error.
- Artifacts: `app-release-signed`, `signing-report`, ولقطات `visual-qa-api28/34/36`.
- القواعد: الواجهة Material 3 (material3 1.2.1 + material-icons-extended 1.6.8، ألوان ثابتة بدون dynamic color)، لا كسر RTL، ولا تغيير هوية التطبيق دون سبب موثق.
