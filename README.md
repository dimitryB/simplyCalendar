# Simply Calendar (Offline Android)

Android calendar app scaffold for `minSdk 14` / `targetSdk 35`.

## Compliance highlights

- Offline-only architecture (no network permissions, no networking dependencies)
- Internal SQLite storage only
- CSV export written to internal cache and shared via `FileProvider`
- Dark theme forced via AppCompat night mode
- OpenDyslexic font hook is enabled globally

## Font setup

Replace:

`app/src/main/assets/fonts/OPEN_DYSLEXIC_PLACEHOLDER.txt`

with your actual font file:

`app/src/main/assets/fonts/OpenDyslexic-Regular.ttf`

## Build notes

- Requires Android SDK configured locally (`ANDROID_SDK_ROOT` or `local.properties`)
- Release build is signed with the debug keystore config and uses R8 minification
- With no network access in this environment, Gradle distribution/dependencies could not be fetched here
