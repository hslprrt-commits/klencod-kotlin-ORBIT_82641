# ORBIT CORE — Android Preview 0.1.0

منصة مجتمعات رقمية بهوية سوداء وأزرق كهربائي. هذه الحزمة تحتوي مشروع Android Studio مبنيًا بـ Kotlin وJetpack Compose.

## الموجود في هذه النسخة
- تسجيل حساب محلي وتسجيل دخول محلي.
- تخزين كلمات المرور باستخدام PBKDF2-HMAC-SHA256 مع salt عشوائي لكل حساب.
- قاعدة SQLite محلية.
- ملف شخصي وتعديل النبذة.
- إنشاء منشورات وعرضها.
- استكشاف قائمة مجتمعات تجريبية.
- واجهة عربية داكنة ومتجاوبة مع شاشات Android.

## حدود النسخة الحالية
هذه نسخة MVP محلية على جهاز واحد، وليست خدمة اجتماعية منشورة متعددة المستخدمين. الحسابات والمنشورات والنبذات لا تتزامن بين الأجهزة، ولا يوجد Backend أو رفع ملفات أو رسائل فورية أو عضوية فعلية بالمجتمعات بعد. أعداد أعضاء المجتمعات المعروضة بيانات تجريبية وليست إحصاءات حقيقية. تسجيل الخروج لا يحذف الحساب المحلي.

## فتح المشروع
1. فك ضغط الملف.
2. افتح مجلد `ORBIT` باستخدام Android Studio حديث يدعم AGP 8.7.3 وKotlin 2.0.21.
3. اسمح بمزامنة Gradle وتنزيل الاعتماديات من Google Maven وMaven Central.
4. شغّل التطبيق على محاكي أو جهاز Android 8.0 (API 26) فما فوق.

> ملاحظة: لم يتم تضمين `gradle-wrapper.jar` في هذه الحزمة. افتح المشروع عبر Android Studio أو أنشئ Gradle Wrapper محلياً من تثبيت Gradle 8.9 باستخدام `gradle wrapper --gradle-version 8.9`.

## إعدادات البناء
- Application ID: `com.orbit.app`
- Min SDK: 26
- Compile / Target SDK: 35
- Java target: 17
- Version: 0.1.0

## بنية الملفات
```text
ORBIT/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/orbit/app/
│           ├── MainActivity.kt
│           └── data/OrbitDatabase.kt
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## الخطوة التالية قبل الإطلاق العام
ربط Backend مستضاف مع مصادقة آمنة، قاعدة بيانات مشتركة، سياسات صلاحيات على الخادم، تخزين ملفات، إشعارات، بلاغات وإدارة محتوى. لا تضع مفاتيح API أو أسراراً داخل تطبيق Android؛ استخدم إعدادات خادم آمنة.

## Profile privacy and settings (0.1.1)
The profile no longer displays the account email or internal local-preview build label. The settings screen includes local preferences for private profile, online status, messages, and notifications, plus logout confirmation. These preferences are currently stored on-device. They are not server-enforced privacy controls until a backend with authorization rules is implemented.

## Build note
The source was updated, but an APK build was not verified in this environment because Gradle/Android SDK tooling is unavailable. Open the project in Android Studio and allow Gradle sync before building.

## Visual identity (0.1.1)
The ORBIT mark is authored as Android Vector Drawable XML in `app/src/main/res/drawable/orbit_mark.xml`. Adaptive launcher resources are in `mipmap-anydpi-v26/`, with a legacy vector fallback in `mipmap/`. The mark uses the product's electric-blue orbital motif on a near-black background and does not rely on a downloaded bitmap logo.
