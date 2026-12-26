# قائمة الالتزام بـ Material 3

المراجع الرسمية المقروءة: developer.android.com/develop/ui/compose/designsystems/material3 (نظرة عامة على Compose M3، الأدوار، التدرج اللوني، الطباعة، الأشكال، NavigationBar)، وm3.material.io/styles/typography/type-scale-tokens (المقياس الأساسي 15 نمطًا، ارتفاع السطر الخاص بالعربية "medium language height"، وزن brand/plain). تعذر استخراج صفحة m3.material.io/foundations/designing/bidirectionality-rtl (لا محتوى)، فاعتمدت قواعد Compose في developer.android.com/develop/ui/compose/layouts/basics#layout-direction.

## نظام الألوان
- [x] استخدمت الأدوار primary/onPrimary/primaryContainer/onPrimaryContainer وsecondary/tertiary وأدوارها، وbackground/onBackground، وsurface/onSurface، وsurfaceVariant/onSurfaceVariant، وoutline/outlineVariant، وerror/onError/errorContainer/onErrorContainer، بالقيم المحددة حرفيًا.
- [x] darkColorScheme وlightColorScheme ثابتتان، واختيارهما عبر isSystemInDarkTheme().
- [x] لا dynamicColorScheme ولا dynamicLight/DarkColorScheme.

## الطباعة
- [x] Typography M3 كاملة displayLarge..labelSmall بخط IBM Plex Sans Arabic (Regular/Medium/SemiBold/Bold).
- [x] fontFeatureSettings = "tnum" على كل الأنماط، وletterSpacing بوحدة em.
- [x] ارتفاع السطر أعلى بنحو 7% للعربية (medium language height وفق صفحة type-scale-tokens).

## الأشكال
- [x] Shapes(extraSmall=4dp, small=8dp, medium=12dp, large=16dp, extraLarge=24dp).
- [x] البطاقات shapes.medium، والحوار وTabRow بالنمط الافتراضي لـ M3.

## التخطيط والمسافات والمكونات
- [x] Scaffold على مستوى التطبيق (BottomBar = NavigationBar بثلاثة عناصر: المكتبة / تحليل AI / الضغط) ولكل شاشة.
- [x] TopAppBar للعناوين والإجراءات (تحديد، تحديد الكل، إلغاء الكل، إعادة الفحص).
- [x] PrimaryTabRow بثلاثة تبويبات فيديو/صور/موسيقى، وFilterChip للفئات في الضغط.
- [x] Card / BottomAppBar / Button / FilledTonalButton / OutlinedButton / AlertDialog / LinearProgressIndicator / CircularProgressIndicator / SnackbarHost.
- [x] الفراغات بمضاعفات 8dp: 8, 16, 24, 32.

## الاتجاه RTL
- [x] CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) على مستوى الجذر.
- [x] لا استخدام لـ left/right؛ استُخدم start/end (TopStart/TopEnd) وPaddingValues متجانس.
- [x] الأسهم/القوائم عبر Icons.AutoMirrored.Filled.ArrowBack وArrowForward وList.
- [x] الأرقام (6.0 MB) تعرض LTR عبر LtrText/TextDirection.Ltr مع Locale.US، وبيئة الالتقاط تحدد locale اللغة العربية (ar-EG) في CI.

## الأيقونات
- [x] material-icons-extended:1.6.8 لأيقونات الواجهة: VideoLibrary, PhotoLibrary, LibraryMusic, AutoAwesome, Compress, CheckCircle, RadioButtonUnchecked (متاحة), SelectAll, Deselect, Refresh.
- [x] أيقونة Launcher مبنية من Lucide (film + minimize-2 + sparkles) مع Adaptive Icon وmipmap وmonochrome.

## ملاحظة الوصولية
- [x] كل IconButton/Icon له contentDescription عربي أو null الزخرفي، والنصوص على أدوار on- المقابلة لألوان الخلفيات.
