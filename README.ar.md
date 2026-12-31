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

## 📂 مشاريع دون Gradle
أضف ثلاثة ملفات إلى **المجلد الرئيسي** لمصدرك. تبقى أكوادك ومواردك في أماكنها.

`settings.gradle`: (ملف `settings.gradle` من القسم السابق، دون سطر `include ':app'`)

`build.gradle`
```groovy
plugins {
    id 'com.android.application' version '8.7.3'
}
android {
    namespace 'com.example.myapp'   // package from AndroidManifest.xml
    compileSdk 35
    buildToolsVersion '34.0.0'
    defaultConfig {
        minSdk 21
        targetSdk 24
        versionCode 1
        versionName '1.0'
    }
    sourceSets {
        main {
            // Eclipse / ADT layout
            manifest.srcFile 'AndroidManifest.xml'
            java.srcDirs = ['src']
            resources.srcDirs = ['src']
            aidl.srcDirs = ['src']
            res.srcDirs = ['res']
            assets.srcDirs = ['assets']
            jniLibs.srcDirs = ['libs']
        }
    }
    buildFeatures { aidl true }
}
dependencies {
    implementation fileTree(dir: 'libs', include: ['*.jar'])
}
```

`gradle.properties`
```properties
android.builder.sdkDownload=false
android.nonFinalResIds=false
systemProp.java.net.preferIPv4Stack=true
```

للمصادر المفكوكة من APK، استبدل الأسطر داخل `main { }` بما يلي:
```groovy
            // Decompiled APK (JADX export): use these instead
            manifest.srcFile 'resources/AndroidManifest.xml'
            java.srcDirs = ['sources']
            res.srcDirs = ['resources/res']
            assets.srcDirs = ['resources/assets']
            jniLibs.srcDirs = ['resources/lib']
```

### إذا فشل البناء
- **خطأ `package`:** احذف `package="..."` من ملف manifest وضع الاسم في `namespace`.
- **المصادر المفكوكة:** احذف ملفات `R.java` المولّدة و`res/values/public.xml`.
- **المكتبات الأصلية:** أعد تسمية مجلد `armeabi` إلى `armeabi-v7a`. مكتبات 32 بت لا تعمل على هواتف 64 بت فقط.
- **`org.apache.http` غير موجود:** أضف `useLibrary 'org.apache.http.legacy'` داخل `android { }`.
- **الكاميرا أو الميكروفون أو التخزين:** الأكواد القديمة لا تطلب الأذونات. فعّلها من إعدادات أندرويد أو عدّل الكود.
- **رفع `targetSdk` إلى 31 أو أعلى:** المكوّنات ذات intent filter تحتاج `android:exported`، وقد يلزم تعديل أكثر.

هذا لمصادر Java فقط. ملف APK وحده ليس مصدرًا، والكود المفكوك يحتاج غالبًا إلى إصلاح يدوي، ولا يمكن ترجمة مصادر C/C++.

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
