# JaafarCapsule 2027 — كبسولة جعفر 2027

<p align="center">
  <img src="docs/app_icon.png" width="144" alt="JaafarCapsule 2027 Icon" />
</p>

<p align="center">
  <strong>تطبيق كبسولة زمنية يومية خاص ومقفل حتى دخول 2028</strong><br/>
  ثانية واحدة يومياً بدقة 1080p/30fps، مشفّرة محلياً بدون إنترنت، بدون معاينة، وبدون أي تسرّب للمعرض أو السحابة.
</p>

---

## المميزات الأساسية

- **100% أوفلاين وخصوصية مطلقة:** بدون صلاحية `INTERNET` نهائياً، مع إزالة الصلاحية صراحةً في `AndroidManifest.xml` (`tools:node="remove"`).
- **تسجيل ثانية واحدة فقط:** CameraX بدقة `1080p / 30fps` (HEVC مع تحويل تلقائي إلى H.264) وإيقاف آلي صارم عند `1000ms` بدون معاينة أو إعادة.
- **خزنة مشفّرة بالعتاد:** `AES-256-GCM` بنظام التدفّق (64 KB chunks) ومفتاح غير قابل للتصدير داخل `Android Keystore` (`StrongBox` مع بديل `TEE`).
- **فصل تام على مستوى المترجم (Compile-Time Domain Separation):** الشاشات قبل الفتح تستقبل `CapsuleMetadata` فقط (صفر مسارات ملفات أو URIs).
- **قفل حتى منتصف ليل 2028 (`Asia/Damascus`):** مع حارس ساعة ضد إرجاع الزمن (`SystemClock.elapsedRealtime()` + High-Watermark).
- **تذكير يومي عشوائي موثوق:** `AlarmManager` + `WorkManager` + دليل تحسين البطارية المخصص لهواتف **Samsung Galaxy S24 Ultra (One UI)**.
- **عدّادات الزمن الحيّة:** عدّادات للسنة، الشهر، الأسبوع، اليوم + نسبة مئوية دقيقة لما انقضى من 2027.
- **نظام تصميم Apple Liquid Glass (15 لوحة ألوان × فاتح/داكن × 3 أنواع سواد):**
  - 5 فئات ثقافية (3 ألوان لكل فئة): **عصري** · **عربي** · **غربي** · **شرقي** · **إلاهي**.
  - 3 أنماط للوضع الداكن: **أسود عادي** · **أوليد OLED (`#000000`)** · **أسود ميت (`#0B0B0C`)**.
  - وضع **نهاري** دافئ ملوّن بخفّة (2–4%) لكل لوحة مع تحقق آلي من تباين **WCAG ≥ 4.5:1** في جميع الـ 60 تركيبة.
- **خط عربي مدمج بالكامل:** `IBM Plex Sans Arabic` بأوزان متعددة وأرقام متساوية العرض (`tnum`).
- **ملخص نهاية السنة (بعد الفتح فقط):** دمج أوفلاين عبر `Media3 Transformer` بدقة `1080×1920 @ 30fps` وتوحيد صوت `-16 LUFS` وبطاقات Liquid Glass سفلية + منحنى مزاج + مفاجأة سرية مخفية تُفتح ليلة 2028.

---

## تحميل ملفات الـ APK

> **ملاحظة مهمة:** لا يحتوي هذا المستودع العام على أي ملفات `APK` أو مفاتيح توقيع (`*.jks` / `*.keystore`).  
> يتم توزيع نسخ `APK` المبنية والموقّعة بشكل خاص عبر رابط Google Drive مقفل المشاركة يملكه صاحب المشروع فقط.

---

## البناء محلياً

يتطلب Android Studio / JDK 17–21 و Android SDK 35:

```bash
# بناء نسخة Debug للاختبار (تتضمن وضع المطور للاختبار فقط)
./gradlew assembleDebug

# تشغيل اختبارات الوحدة وتدقيق تباين WCAG لكل الـ 60 تركيبة ألوان
./gradlew testDebugUnitTest

# بناء نسخة Release مقفلة (ALLOW_DEBUG_UNLOCK=false + R8 full mode)
export JAAFAR_SIGNING_PROPS=/path/to/signing.properties
./gradlew assembleRelease
```

---

## تحذير الأمان والنسخ الاحتياطي

`android:allowBackup="false"` و `data_extraction_rules.xml` يستثنيان مجلد `vault/` وقاعدة بيانات Room بالكامل من النسخ الاحتياطي السحابي ونقل الجهاز.  
**حذف التطبيق أو مسح بياناته يمسح ذكريات 2027 نهائياً.**

## البنية المعمارية

```text
app/src/main/java/com/jaafar/capsule2027/
├── core/
│   ├── clock/           # VaultClock, SystemVaultClock, CountdownCalculator
│   ├── designsystem/    # 15 themes × Light/Dark × 3 Black modes, Liquid Glass, Springs, Haptics
│   └── navigation/      # Floating glass bottom nav + ACTION_QUICK_CAPTURE fast-path
├── data/
│   ├── local/           # Room DB (CapsuleEntryEntity, CapsuleDao)
│   ├── preferences/     # DataStore (UserSettings, SettingsRepository)
│   ├── vault/           # StrongBox AES-256-GCM crypto, .nomedia storage, VaultLockGuard
│   └── recap/           # Media3 Transformer, -16 LUFS processor, Lower-third overlay, Export
├── domain/model/        # Mood, CapsuleMetadata (safe), UnlockedCapsuleClip, CountdownSnapshot
├── notifications/       # RandomScheduleCalculator, AlarmManager, WorkManager, Samsung One UI helper
└── ui/                  # Onboarding, Home, Capture (<500ms), Calendar, Settings, Recap
```
