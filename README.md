# DroidForge
Builds Gradle Android projects on an ARM64 phone (no root).

## Files to download and import
| Button | File |
|---|---|
| rootfs.tar.gz | Ubuntu Base 24.04, arm64 (cdimage.ubuntu.com/ubuntu-base) |
| jdk.tar.gz | Temurin JDK 17, Linux aarch64 (adoptium.net) |
| gradle.zip | gradle-8.9-bin.zip (gradle.org/releases) |
| platform.zip | Android SDK platform 35 zip (dl.google.com) |
| build-tools.zip | build-tools r34 Linux zip (dl.google.com) |
| arm-tools.zip | android-sdk-tools-static-aarch64.zip (github.com/lzhiyong/android-sdk-tools/releases, 35.0.2) |
| project.zip | Your project, settings.gradle at the top of the zip |

Import all, tap Set up, then Build, then Save APK.

## Updates
app/update.p12 signs every build, so new builds install over old ones. Keep this file, and keep the repository private. Raise versionCode in app/build.gradle for each release.

## Notes
- Your project should use AGP 8.7.x, compileSdk 35, buildToolsVersion 34.0.0 (the default).
- The first build needs internet for Gradle dependencies.
- Keep the app on screen. Android may kill long background builds.
- Allow about 5 GB free storage and 6 GB+ RAM.
- Use of the Android SDK is subject to Google's SDK license.

## Building DroidForge itself
Upload these files to a GitHub repository, open Actions, run "Build DroidForge", download the APK.
