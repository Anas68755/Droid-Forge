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

## 🌍 Project settings
`settings.gradle` (keep your own project name and modules):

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
rootProject.name = "MyApp"
include ':app'
```

`gradle.properties`:

```properties
android.builder.sdkDownload=false
```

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
