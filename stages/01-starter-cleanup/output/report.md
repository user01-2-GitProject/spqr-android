# Stage 01 report — Starter cleanup and safety fixes

**Status set:** DONE
**PR:** https://github.com/user01-2-GitProject/spqr-android/pull/2
**Dependencies missing when started:** none

## What changed
- Renamed app identity (`namespace`, `applicationId`, Kotlin packages, `rootProject.name`, `app_name`, `Theme.SPQR`, `SpqrTheme`) to `io.github.user012gitproject.spqr` and `SPQR` across `app/`, `settings.gradle.kts`, and `PRODUCT.md`.
- Updated `app/src/main/AndroidManifest.xml`: moved `windowSoftInputMode="adjustResize"` onto `<activity>`, added `INTERNET` permission, set `allowBackup="false"`, and linked `@xml/backup_rules` and `@xml/data_extraction_rules`.
- Replaced `app/src/main/res/xml/backup_rules.xml` and `data_extraction_rules.xml` to exclude `sharedpref`, `database`, `file`, and `root`.
- Added edge-to-edge IME comment in `MainActivity.kt`.
- Added `app/proguard-rules.pro` for `kotlinx.serialization` and enabled `isMinifyEnabled = true` and `isShrinkResources = true` on `release`.
- Fixed `Greeting` spacing in `MainScreen.kt`, fixed `MainScreenViewModelTest.kt` (`StandardTestDispatcher`, `Dispatchers.setMain`, `UnconfinedTestDispatcher` collection, `assertEquals(expected, actual)`).
- Added `kotlinx-serialization-json` (`1.13.0`) in `gradle/libs.versions.toml` and `app/build.gradle.kts`, and created `.github/dependabot.yml`.

## Assumptions
- D-01: Used `io.github.user012gitproject.spqr` as `applicationId` and base package.

## Audit results
```
./gradlew :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:compileDebugAndroidTestKotlin
BUILD SUCCESSFUL in 2s (all 2 unit tests passed; R8 release build + lintDebug passed)
grep -n windowSoftInputMode app/src/main/AndroidManifest.xml -> line 18 (inside <activity>)
grep -rn --exclude-dir=build "com.example" app/ settings.gradle.kts -> OK
grep -rn --exclude-dir=build "SPQR Relay\|SPQRRelay" app/ settings.gradle.kts -> OK
```
- [x] No `com.example` or "SPQR Relay" in `app/` sources or `settings.gradle.kts`.
- [x] `allowBackup="false"` and both backup rule files exclude all domains.
- [x] `windowSoftInputMode` is on `<activity>`.
- [x] Unit tests pass and `MainScreenTest` compiles (`MainScreenTest` execution needs device/emulator).
- [x] Release build succeeds with R8 enabled.
- [x] `PRODUCT.md` working-name sentence removed.

## Needs a phone check
- `MainScreenTest` (`connectedDebugAndroidTest`) compiled but was not executed (no emulator or physical device attached).

## Notes for the next stage
- Base package is `io.github.user012gitproject.spqr`.
