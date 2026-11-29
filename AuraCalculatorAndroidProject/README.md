# Aura Calculator (Android)

A responsive Android calculator with a dark violet aesthetic. Minimum Android version: Android 6.0 (API 23).

## Build APK locally
1. Install Android Studio.
2. Open this folder as a project.
3. Let Gradle sync.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Build it online using GitHub Actions
1. Create a GitHub repository and upload these project files.
2. Open **Actions** and run **Build Android APK** (or push to `main`).
3. Open the completed workflow run; download the artifact named `AuraCalculator-debug-apk`.
4. Extract `app-debug.apk`, transfer it to your Android phone, and tap to install. Android may ask you to allow installs from that source.

The debug APK is suitable for personal installation/testing. It is not a Play Store release-signed build.
