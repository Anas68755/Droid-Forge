# ⚒ DroidForge

[English](README.md) | العربية

**ابنِ تطبيقات أندرويد على هاتفك: دون حاسوب أو خادم أو روت.**

يشغّل DroidForge نظام Ubuntu وGradle وأدوات بناء أندرويد داخل تطبيق واحد، وقد بنى نفسه على الهاتف.

## ✨ لماذا DroidForge
- 📱 **الهاتف يكفي:** استورد ملفاتك، اضغط بناء، ثم احفظ ملف APK.
- 🔓 **دون روت:** يعتمد على PRoot ولا يغيّر نظام هاتفك.
- 📦 **أنت تختار الأدوات:** تستورد SDK وJDK وGradle بنفسك.
- 🌍 **يعمل مع المرايا:** مفيد حيث تكون خوادم Google محجوبة.
- 🎨 **العربية والإنجليزية:** مع قائمة ملفات وشريط تقدم وسجل قابل للنسخ.

## 📥 التنزيلات

| زر الاستيراد | التنزيل |
|---|---|
| `rootfs.tar.gz` | [Ubuntu Base 24.04](https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/) (اختر ملف **arm64** بصيغة `.tar.gz`) |
| `jdk.tar.gz` | [Temurin JDK 17, Linux aarch64](https://api.adoptium.net/v3/binary/latest/17/ga/linux/aarch64/jdk/hotspot/normal/eclipse) |
| `gradle.zip` | [Gradle 8.9](https://services.gradle.org/distributions/gradle-8.9-bin.zip) |
| `platform.zip` | [Android platform 35](https://mirrors.cloud.tencent.com/AndroidSDK/platform-35_r01.zip) |
| `build-tools.zip` | [Build tools 34](https://mirrors.cloud.tencent.com/AndroidSDK/build-tools_r34-linux.zip) |
| `arm-tools.zip` | [ARM64 static tools 35.0.2](https://github.com/lzhiyong/android-sdk-tools/releases/download/35.0.2/android-sdk-tools-static-aarch64.zip) |
| `project.zip` | مشروعك، وملف `settings.gradle` في أعلى مستوى |

روابط المنصة وأدوات البناء من مرآة Tencent، وهي مصدر خارجي. استخدام Android SDK خاضع لترخيص Google.

## 🚀 البدء السريع
1. استورد الملفات السبعة.
2. اضغط **تجهيز البيئة**.
3. اضغط **بناء APK**.
4. اضغط **حفظ APK** ثم ثبّته.

التطبيق يبدأ بالإنجليزية، ويمكنك التبديل بزر 🌐.

## 🌍 ملفات المشروع
أضف هذه الملفات إلى مشروعك ليتمكن DroidForge من بنائه. استبدل `MyApp` و`com.example.myapp` بأسمائك. في مشروع موجود، أبقِ قسم `dependencies` وباقي الإعدادات وغيّر الأسطر المقابلة فقط. هذه لتطبيقات Java بملفات Groovy من نوع `.gradle`.

### `settings.gradle`
```groovy
pluginManagement {
    repositories {
        maven { url 'https://maven.aliyun.com/repository/google' }
        maven { url 'https://maven.aliyun.com/repository/public' }
        maven { url 'https://maven.aliyun.com/repository/gradle-plugin' }
    }
}
dependencyResolutionManagement {
    repositories {
        maven { url 'https://maven.aliyun.com/repository/google' }
        maven { url 'https://maven.aliyun.com/repository/public' }
    }
}
rootProject.name = 'MyApp'
include ':app'
```

### `build.gradle`
```groovy
plugins {
    id 'com.android.application' version '8.7.3' apply false
}
```

### `app/build.gradle`
```groovy
plugins {
    id 'com.android.application'
}
android {
    namespace 'com.example.myapp'
    compileSdk 35
    buildToolsVersion '34.0.0'
    defaultConfig {
        applicationId 'com.example.myapp'
        minSdk 26
        targetSdk 35
        versionCode 1
        versionName '1.0'
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}
```

### `gradle.properties`
```properties
android.useAndroidX=true
android.builder.sdkDownload=false
systemProp.java.net.preferIPv4Stack=true
```

## 📋 المتطلبات
- هاتف ARM64 بنظام Android 8 أو أحدث
- نحو 5 GB من المساحة الحرة، ويُفضّل 6 GB ذاكرة أو أكثر
- اتصال بالإنترنت لأول عملية بناء

## ⚠️ ملاحظات
- استخدم Android Gradle Plugin 8.7.3 و`compileSdk 35`.
- ترجمة أكواد NDK/C++ غير مدعومة.
- أبقِ التطبيق مفتوحًا أثناء البناء.
- التثبيت يدوي فقط، لأنه يستهدف API 28 الذي لا يقبله Google Play.

## 🙏 يعتمد على
[PRoot for Android](https://github.com/green-green-avk/build-proot-android) و[android-sdk-tools](https://github.com/lzhiyong/android-sdk-tools).

## ❤ التبرّع

| العملة | الرابط أو العنوان |
|---|---|
| CTC (Polygon) | https://nc-wallet.com/pay/donatee |
| BTC (Bitcoin) | https://nc-wallet.com/pay/anasqutaro6 |
| ETH (ERC-20) | `0x204f7c93a45b92044bf32d340ada62dce05b8488` |
| USDT (TRC-20) | https://nc-wallet.com/pay/anas68 |
