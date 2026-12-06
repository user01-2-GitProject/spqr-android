# Stage 02 reference — CI, lint and screenshot-test setup

Details for `stages/02-ci/CONTEXT.md`. Section names here are what the stage contract's Process steps point to.

## Steps

### 1. GitHub Actions workflow
Create `.github/workflows/android.yml`:

```yaml
name: Android
on:
  pull_request:
  push:
    branches: [main]
concurrency:
  group: android-${{ github.ref }}
  cancel-in-progress: true
jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
      - uses: gradle/actions/setup-gradle@v4
      - name: Build, unit tests, screenshot verify, lint
        run: ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug --stacktrace
      - name: Upload reports on failure
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: reports
          path: |
            app/build/reports/
            app/build/outputs/roborazzi/
```

Use the latest major versions of each action at the time you work.

### 2. Gradle wrapper validation
Add a step `- uses: gradle/actions/wrapper-validation@v4` before the build step.

### 3. Lint configuration
In `app/build.gradle.kts` inside `android { }`:
```kotlin
lint {
  warningsAsErrors = false
  abortOnError = true
  checkDependencies = true
  baseline = file("lint-baseline.xml")
}
```
Run `./gradlew :app:updateLintBaseline` once and commit `app/lint-baseline.xml` so only **new**
issues fail the build.

### 4. Roborazzi (screenshot tests on the JVM)
- Add the Roborazzi Gradle plugin, `roborazzi`, `roborazzi-compose`, `roborazzi-junit-rule`,
  `org.robolectric:robolectric`, `androidx.compose.ui:ui-test-junit4` (testImplementation) and
  `androidx.test.ext:junit` (testImplementation) via `libs.versions.toml`.
- In `android { testOptions { unitTests { isIncludeAndroidResources = true } } }`.
- Add `app/src/test/kotlin/<pkg>/screenshot/ScreenshotTestRules.kt` with a helper:
  ```kotlin
  enum class ShotVariant { Light, Dark, LargeFont }
  fun ComposeContentTestRule.captureVariants(name: String, content: @Composable () -> Unit)
  ```
  that renders `content` inside `SpqrTheme` in light, dark and `fontScale = 2f` (via
  `CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f))`) and calls
  `captureRoboImage("src/test/screenshots/${name}_${variant}.png")`.
- Add one screenshot test of the existing `MainScreen` to prove the setup works.
- Record golden images with `./gradlew :app:recordRoborazziDebug` and commit them under
  `app/src/test/screenshots/`.

### 5. README badge
Add the workflow status badge at the top of `README.md`.

## Out of scope
Instrumented (emulator) tests in CI. Add later if wanted; they are slow and flaky on free runners.
