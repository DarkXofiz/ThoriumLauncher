# Project Name

> Fork/derivative of **<UPSTREAM PROJECT>** (<upstream URL>). Original authors and license are preserved; see LICENSE and NOTICE.

## Build
Requirements: JDK 17, Android SDK (API level per `build.gradle`).

```
./gradlew assembleDebug     # debug APK
./gradlew assembleRelease   # release APK (needs signing config)
```
Outputs: `app/build/outputs/apk/`.

## Automation
- `build.yml`: builds on every push/PR, opens an issue with the log on failure.
- `release.yml`: tag `vX.Y.Z` to publish a GitHub Release with the APK.
- `bot.yml`: audits the repo and opens a PR (branch `bot/auto-fixes`); it never pushes to `main`.

## License
See LICENSE. Do not change the license of upstream code.
