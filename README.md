# Eulogite | سبحوه

An Arabic (Egyptian) Android app for Coptic Orthodox daily devotion: the Bible (Van Dyck), the Agpeya (Book of Hours) with read-aloud audio, hymns, the Katameros, reading plans, reminders and a home-screen widget. Built for simple, large-text use by older readers. Dark mode, RTL, offline-first.

Package: `com.evlogeite.app` · Version 1.1.2 (versionCode 41)

## Screenshots

| Reading plans | Bible reader | Hymns | Agpeya audio player |
|---|---|---|---|
| ![](docs/screenshots/plans.png) | ![](docs/screenshots/bible-reader.png) | ![](docs/screenshots/hymns.png) | ![](docs/screenshots/agpeya-audio.png) |

## Stack

- Native Android shell in Java: one `WebView` activity, a JavaScript bridge, boot/reminder scheduling, FCM push, a home-screen widget.
- The UI is a single-file vanilla JS web app (`app/src/main/assets/www/index.html`) with hash routing, no framework and no build step. It uses `localStorage` for state.
- Audio: static mono MP3 files on a static host, gated by a JSON manifest. A chapter or prayer shows a player only if the manifest lists a recording. Downloads for offline use go through the native bridge into app storage. The Agpeya plays an hour as one queue and the text follows the audio.
- Optional backend: a small Cloudflare Worker for accounts, sync and an assistant. It is not in this repo. The app works without it.
- Google sign-in and Firebase Cloud Messaging are optional.

## What is not in this repo

- Text content (Bible, Agpeya, hymns, Katameros) and all audio. The app loads text from `www/d/*.js` and audio from the static host. Those files are not included, so a build from this repo shows empty content until you add your own.
- Fonts, background photos, `google-services.json`, signing keys. Secrets and keys are never committed.
- Placeholders you must replace: `YOUR_FIREBASE_WEB_API_KEY` and `AST_URL` in `index.html`, and `YOUR_GOOGLE_OAUTH_WEB_CLIENT_ID` in `MainActivity.java`.

## Build

Requires JDK 17, Android SDK 34 and Gradle 8.7.

```
# optional: put your own google-services.json in app/ to enable FCM
gradle assembleRelease

# signed release build
KEYSTORE_PATH=/path/to/keystore.jks KEYSTORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... gradle assembleRelease
```

Set `sdk.dir` in `local.properties`. The output is `app/build/outputs/apk/release/`.

## Notes

- The WebView has no `window.confirm`, so the app uses in-page modals. `fetch` from `file://` is unreliable, so network reads go through the native bridge.
- Bump `versionCode` in `app/build.gradle` for any APK that must install over the previous one.
