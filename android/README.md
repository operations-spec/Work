# Pathways Android

This Android Studio project recreates the current Pathways Flask app as an Android application.

## Approach

- Native Kotlin/XML for:
  - login
  - company selection
  - session syncing
  - product/admin launcher
  - authenticated route handling
- WebView for the existing Flask feature pages so the Android app can expose the full current product calculator, cart, quotation, profile, and admin flows without rewriting all server-side UI logic.

## Before running

1. Open the `android` folder in Android Studio.
2. The project is currently configured to use `https://nn-x3p8.onrender.com/`.
3. If your deployment URL changes, update `API_BASE_URL` in `app/build.gradle.kts`.
4. Run the Android app on an emulator or device.

## Notes

- The WebView keeps the same authenticated session as the native login by syncing cookies after login.
- Render free instances can sleep, so the first request may take a little longer.
