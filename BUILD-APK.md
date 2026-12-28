# Build Apex Aim Lab APK

This project is an Android/Kotlin application. The included GitHub Actions workflow builds a debug APK.

## Build in GitHub (no Android SDK needed on your computer)
1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build Apex Aim Lab APK** and click **Run workflow** (or push to `main`/`master`).
4. When the workflow finishes, open the run and download the `ApexAimLab-debug-apk` artifact.
5. Extract it; install `app-debug.apk` on your Android phone. You may need to allow installation from that source.

## Build locally with Android Studio
Open this folder in Android Studio, allow Gradle sync, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

The debug APK is for direct testing/installation. A Play Store release should be generated as a signed release build.
