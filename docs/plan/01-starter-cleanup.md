# WO-01 — Starter cleanup and safety fixes

**Repo:** spqr-android · **Depends on:** none · **Size:** S

## Goal

Make the Google starter template safe to build on: correct identity, no backup leak, keyboard
handling that works, tests that actually pass, and a release build that won't break later.

## Why

The project is still the Empty Activity template. Several template defaults will cause real bugs
once features land (keyboard covering the composer, tokens backed up to the cloud, a package name
Google Play rejects). They are cheap to fix now and expensive later.

## Steps

### 1. Rename the app identity (decision D-01)
- In `app/build.gradle.kts` set `namespace` and `applicationId` to the D-01 value
  (default `io.github.user012gitproject.spqr`).
- Move every Kotlin source under `app/src/main/kotlin`, `app/src/test/kotlin` and
  `app/src/androidTest/kotlin` from `com/example/spqrrelay/` to the new package path, and update
  `package` / `import` lines.
- `settings.gradle.kts`: `rootProject.name = "SPQR"`.
- `res/values/strings.xml`: `app_name` = `SPQR`.
- Rename theme `Theme.SPQRRelay` → `Theme.SPQR` (in `res/values/themes.xml` and the manifest) and
  the composable `SPQRRelayTheme` → `SpqrTheme`.

### 2. Fix the manifest
In `app/src/main/AndroidManifest.xml`:
- **Move** `android:windowSoftInputMode="adjustResize"` from `<application>` (where Android
  ignores it) to the `<activity>` element.
- Add `<uses-permission android:name="android.permission.INTERNET" />`.
- Set `android:allowBackup="false"`.
- Add `android:fullBackupContent="@xml/backup_rules"` and
  `android:dataExtractionRules="@xml/data_extraction_rules"` to `<application>` (belt and braces
  for devices/OEMs that ignore `allowBackup`).

### 3. Make the backup rules exclude everything sensitive
Replace the sample contents:

`res/xml/backup_rules.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="sharedpref" path="." />
    <exclude domain="database" path="." />
    <exclude domain="file" path="." />
    <exclude domain="root" path="." />
</full-backup-content>
```

`res/xml/data_extraction_rules.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="sharedpref" path="." />
        <exclude domain="database" path="." />
        <exclude domain="file" path="." />
        <exclude domain="root" path="." />
    </cloud-backup>
    <device-transfer>
        <exclude domain="sharedpref" path="." />
        <exclude domain="database" path="." />
        <exclude domain="file" path="." />
        <exclude domain="root" path="." />
    </device-transfer>
</data-extraction-rules>
```

### 4. Keyboard handling
`MainActivity` already calls `enableEdgeToEdge()`. On API 35+ edge-to-edge ignores
`adjustResize`, so screens must pad for the IME themselves. Add a comment in `MainActivity`:
`// Screens must apply Modifier.imePadding() / WindowInsets.ime themselves (edge-to-edge).`
WO-05 applies it to the composer.

### 5. Release build
- Create `app/proguard-rules.pro` (referenced but missing) with rules for kotlinx.serialization:
  ```
  -keepattributes *Annotation*, InnerClasses
  -dontnote kotlinx.serialization.**
  -keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
  -keepclasseswithmembers class **$$serializer { *; }
  -keep,includedescriptorclasses class <pkg>.**$$serializer { *; }
  -keepclassmembers class <pkg>.** { *** Companion; kotlinx.serialization.KSerializer serializer(...); }
  ```
  (replace `<pkg>` with the D-01 package).
- In the `release` build type set `isMinifyEnabled = true` and `isShrinkResources = true`.

### 6. Fix the template tests
- `MainScreenTest` looks for `"Hello $it!"` but `Greeting` renders `"Hello $name !"` (extra
  space). Fix `Greeting` to render `"Hello $name!"`.
- `MainScreenViewModelTest.uiState_onItemSaved_isDisplayed` asserts `Loading`, so it tests
  nothing. Change it to collect the state in `backgroundScope` with `UnconfinedTestDispatcher`
  and assert `MainScreenUiState.Success(listOf("Sample"))`.
- Fix the swapped `assertEquals(actual, expected)` argument order in both tests.

These template files are deleted later (WO-05). Fixing them now keeps the suite honest.

### 7. Dependencies housekeeping
- Add `kotlinx-serialization-json` to `libs.versions.toml` and `implementation` it (the plugin
  is applied but the runtime is not declared directly).
- Add `.github/dependabot.yml` with `package-ecosystem: "gradle"`, `directory: "/"`, weekly, and
  `package-ecosystem: "github-actions"`, weekly.

## Acceptance checks

```sh
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease          # must succeed with minify on (unsigned is fine)
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
grep -n windowSoftInputMode app/src/main/AndroidManifest.xml   # must be inside <activity>
grep -rn "com.example" app/ settings.gradle.kts && echo "FAIL: com.example still present" || echo OK
grep -rn "SPQR Relay\|SPQRRelay" app/ settings.gradle.kts && echo "FAIL" || echo OK
```

## Definition of done
- [ ] No `com.example` or "SPQR Relay" anywhere in `app/` or `settings.gradle.kts`.
- [ ] `allowBackup="false"` and both rule files referenced and excluding all domains.
- [ ] `windowSoftInputMode` is on the activity.
- [ ] Both template tests pass and assert something real.
- [ ] Release build succeeds with R8 enabled.
- [ ] `PRODUCT.md` line "The generated starter still uses the working name SPQR Relay" removed.

## Out of scope
UI changes, new screens, CI (WO-02).
