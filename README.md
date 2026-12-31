# ⚒ DroidForge

English | [العربية](README.ar.md)

**Build Android apps on your Android phone. No PC, no server, no root.**

DroidForge runs Ubuntu, Gradle and the Android build tools inside one app. It has already built itself on a phone.

## ✨ Why DroidForge
- 📱 **Phone only:** import your files, tap Build, save your APK.
- 🔓 **No root:** it uses PRoot, so your system stays untouched.
- 📦 **You choose the tools:** import the SDK, JDK and Gradle yourself.
- 🌍 **Works with mirrors:** useful where Google’s servers are blocked.
- 🎨 **English and Arabic:** file checklist, progress bar and copyable log.

## 📥 Downloads

| Import button | Download |
|---|---|
| `rootfs.tar.gz` | [Ubuntu Base 24.04](https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/) (pick the **arm64** `.tar.gz`) |
| `jdk.tar.gz` | [Temurin JDK 17, Linux aarch64](https://api.adoptium.net/v3/binary/latest/17/ga/linux/aarch64/jdk/hotspot/normal/eclipse) |
| `gradle.zip` | [Gradle 8.9](https://services.gradle.org/distributions/gradle-8.9-bin.zip) |
| `platform.zip` | [Android platform 35](https://mirrors.cloud.tencent.com/AndroidSDK/platform-35_r01.zip) |
| `build-tools.zip` | [Build tools 34](https://mirrors.cloud.tencent.com/AndroidSDK/build-tools_r34-linux.zip) |
| `arm-tools.zip` | [ARM64 static tools 35.0.2](https://github.com/lzhiyong/android-sdk-tools/releases/download/35.0.2/android-sdk-tools-static-aarch64.zip) |
| `project.zip` | Your project, with `settings.gradle` at the top level |

The platform and build tools links are Tencent’s mirror, a third-party source. Use of the Android SDK is subject to Google’s license.

## 🚀 Quick start
1. Import all seven files.
2. Tap **Set up environment**.
3. Tap **Build APK**.
4. Tap **Save APK** and install.

## 🌍 Project files
Add these to your project so DroidForge can build it. Replace `MyApp` and `com.example.myapp` with your own names. For an existing project, keep your `dependencies` and other settings, and change only the matching lines. These are for Java apps using Groovy `.gradle` files.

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

## 📂 Projects without Gradle
Add three files to the **top folder** of your source. Your code and resources stay where they are.

`settings.gradle`: (the `settings.gradle` from the section above, without the `include ':app'` line)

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

For decompiled sources, replace the lines inside `main { }` with:
```groovy
            // Decompiled APK (JADX export): use these instead
            manifest.srcFile 'resources/AndroidManifest.xml'
            java.srcDirs = ['sources']
            res.srcDirs = ['resources/res']
            assets.srcDirs = ['resources/assets']
            jniLibs.srcDirs = ['resources/lib']
```

### If the build fails
- **`package` error:** remove `package="..."` from the manifest and put that name in `namespace`.
- **Decompiled sources:** delete the generated `R.java` files and `res/values/public.xml`.
- **Native libraries:** rename an `armeabi` folder to `armeabi-v7a`. 32-bit libraries won’t run on 64-bit-only phones.
- **`org.apache.http` not found:** add `useLibrary 'org.apache.http.legacy'` inside `android { }`.
- **Camera, microphone or storage:** old code doesn’t ask for permissions. Allow them in Android settings, or update the code.
- **Raising `targetSdk` to 31 or higher:** components with intent filters need `android:exported`, and more code changes may be needed.

This works for Java source only. An APK file alone isn’t source, decompiled code often needs manual fixes, and C/C++ source can’t be compiled.

## 📋 Requirements
- ARM64 Android 8 or newer
- About 5 GB of free storage, 6 GB of RAM or more recommended
- Internet for the first build

## ⚠️ Good to know
- Use Android Gradle Plugin 8.7.3 and `compileSdk 35`.
- NDK/C++ compilation is not supported.
- Keep the app open while building.
- Sideload only: it targets API 28, which Google Play does not accept.

## 🙏 Built with
[PRoot for Android](https://github.com/green-green-avk/build-proot-android) and [android-sdk-tools](https://github.com/lzhiyong/android-sdk-tools).

## ❤ Donate

| Currency | Link or address |
|---|---|
| CTC (Polygon) | https://nc-wallet.com/pay/donatee |
| BTC (Bitcoin) | https://nc-wallet.com/pay/anasqutaro6 |
| ETH (ERC-20) | `0x204f7c93a45b92044bf32d340ada62dce05b8488` |
| USDT (TRC-20) | https://nc-wallet.com/pay/anas68 |
