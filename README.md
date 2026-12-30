# Carrom Floating Aim Guide

A small Android overlay that draws a manually adjusted line over other apps.

## Build on GitHub Actions
1. Create a new GitHub repository.
2. Upload the contents of this ZIP (not the ZIP file itself) to the repository root.
3. Ensure the default branch is `main` or `master`.
4. Open **Actions**. The workflow runs on push. You can also select **Build Android APK** and choose **Run workflow**.
5. When complete, open the workflow run and download the artifact named `carrom-aim-guide-debug-apk`.

## Install and use
1. Install `app-debug.apk` on your Android phone.
2. Open **Carrom Aim Guide**.
3. Tap **Enable floating aim guide**.
4. Android settings will open. Allow **Display over other apps**.
5. Return to the app and tap **Enable floating aim guide** again.
6. Drag the panel by its header. Use ↶ / ↷ to rotate the line, − / + to change its length, and × to close it.

## Notes
- This is a manual visual guide only. It does not inspect game pixels, calculate a guaranteed shot, automate touches, or modify Carrom Pool.
- Android manufacturers may show the overlay permission screen with slightly different wording.
- Build configuration uses Java 17 and Kotlin JVM target 17 to avoid inconsistent JVM target errors.
