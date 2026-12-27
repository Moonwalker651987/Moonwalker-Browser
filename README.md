# Moonwalker Browser — Android starter project

This is the first Android MVP scaffold for the approved product:
- Name: Moonwalker Browser
- Distribution target: direct APK
- Visual direction: white and silver
- Languages: Arabic and English (initial language toggle and bilingual prompts)

## Current MVP
- Android WebView browsing
- Address/search field
- Back, forward, home and refresh controls
- Download listener for files that a website exposes through the browser's normal download mechanism
- Android DownloadManager saves downloads to the system Downloads folder and shows system notifications
- Open Android's download list

## Build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish.
4. Use Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

For a distributable release APK, configure a release signing key in Android Studio and build a signed APK.

## Important limitations / next development tasks
- This is a starter MVP, not a finished Aloha replacement.
- WebView can download files and media when the website exposes a downloadable URL. It cannot universally extract videos from every site, bypass DRM, paywalls, authentication, or site restrictions.
- Before public distribution, add a proper tab manager, dedicated downloads screen, download queue/progress/cancel/resume, private browsing controls, clear-data controls, safe browsing protections, localization resources, app icon, privacy policy, and device testing.
- Review website terms and copyright law before downloading or redistributing media.


## Cloud build from GitHub Actions
The repository includes `.github/workflows/android-apk.yml`.
After the source files are committed to the `main` branch:
1. Open the repository's Actions tab.
2. Select "Build Moonwalker Browser APK".
3. Press "Run workflow" (or wait for the push-triggered build).
4. Open the completed run and download the `Moonwalker-Browser-debug-APK` artifact.
