# MDS Privacy Browser — early prototype

Android WebView browser starter for the vivo I2409 / Android 16.

## Implemented in source
- HTTPS/HTTP address bar
- WebView browsing
- Small built-in tracker-host block list
- Clear button for WebView cache/history/form data and cookies

## Limitations
- This is source code, not an installable APK yet.
- It does not change Android ID, IMEI, IP address, or device fingerprint.
- Clearing browser data does not erase records held by a website/server.
- The tracker list is small and is not a maintained filter list.
- Not yet built or tested on a physical device.

## Build
Open this folder in Android Studio or build with Gradle after adding a Gradle wrapper:
`gradle assembleDebug`

Expected APK after a successful build: `app/build/outputs/apk/debug/app-debug.apk`.
