# Stage 02 report — CI, lint and screenshot-test setup

**Status set:** DONE
**PR:** https://github.com/user01-2-GitProject/spqr-android/pull/3
**Dependencies missing when started:** none

## What changed
- Added `.github/workflows/android.yml` (`checkout@v7`, `setup-java@v6` Temurin 17, `gradle/actions/wrapper-validation@v6`, `gradle/actions/setup-gradle@v6`, `assembleDebug`, `testDebugUnitTest`, `verifyRoborazziDebug`, `lintDebug`, failure artifact upload).
- Configured `lint` (`abortOnError = true`, `checkDependencies = true`, `baseline = file("lint-baseline.xml")`) and `testOptions.unitTests.isIncludeAndroidResources = true` in `app/build.gradle.kts`, and committed `app/lint-baseline.xml`.
- Added Roborazzi `1.81.0` and Robolectric `4.18.1` via `gradle/libs.versions.toml`, plus `app/src/test/resources/robolectric.properties` (`sdk=35` for JDK 17 compatibility).
- Created `ScreenshotTestRules.kt` (`ShotVariant`, `captureVariants`) and `MainScreenScreenshotTest.kt`, and recorded 3 golden PNGs under `app/src/test/screenshots/`.
- Added Android workflow status badge to `README.md`.

## Assumptions
- D-01 (from Stage 01): Base package `io.github.user012gitproject.spqr`.
- Robolectric pinned to `sdk=35` in `robolectric.properties` because Robolectric 4.18.1 requires Java 21 for SDK 36 while project toolchain is JDK 17.

## Audit results
```
./gradlew :app:recordRoborazziDebug -> BUILD SUCCESSFUL
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug -> BUILD SUCCESSFUL in 35s
ls app/src/test/screenshots/*.png | wc -l -> 3
```
- [x] Workflow runs on every PR (verifying green on GitHub Actions).
- [x] Lint baseline committed; new lint errors fail CI.
- [x] Screenshot helper renders light, dark, and 200% font scale.

## Needs a phone check
- None for CI/Roborazzi (JVM-based).

## Notes for the next stage
- Run `./gradlew :app:recordRoborazziDebug` whenever UI changes intentionally update golden screenshots.
