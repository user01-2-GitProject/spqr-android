# Conventions (Layer 3: stable rules)

Every stage loads this before writing code. It applies to every stage unless the stage's
`references/spec.md` overrides it.

## Package and module layout

Single Gradle module `:app`. The base package is set by stage 01 (see `_config/decisions.md` D-01). Below,
`<pkg>` means that package. Until stage 01 lands it is `com.example.spqrrelay`.

```
<pkg>/
  MainActivity.kt
  SpqrApp.kt                 # Application subclass; owns AppContainer (manual DI)
  AppContainer.kt            # creates singletons: BridgeClient, repositories, stores
  navigation/                # NavKeys + NavDisplay (Navigation 3, already a dependency)
  model/                     # pure Kotlin data classes; no Android imports
  bridge/                    # BridgeClient interface, FixtureBridgeClient, HttpBridgeClient
  data/                      # repositories, DataStore preferences, credential store
  ui/
    theme/                   # colors, type, RegularTheme, RomanTheme
    welcome/  pairing/  chat/  task/  settings/  profile/
    components/              # reusable composables (Portrait, ToolRail, Composer, ...)
```

- **Manual dependency injection** through `AppContainer`. No Hilt/Koin/Dagger.
- **ViewModels** get dependencies by constructor and are created with
  `viewModel { XViewModel(container.foo) }`. Each screen exposes one `StateFlow<XUiState>` and
  takes events as plain functions (`fun onSend(text: String)`).
- **No Android imports in `model/`.** Keep it unit-testable on the JVM.
- Coroutines: inject a `CoroutineDispatcher` where IO happens so tests can swap it.

## Dependencies

- Add every dependency to `gradle/libs.versions.toml`, never inline in `build.gradle.kts`.
- Use the latest **stable** version on Google Maven / Maven Central at the time you work.
  State the versions you picked in the PR.
- Approved libraries (use these, not alternatives):
  | Need | Library |
  |---|---|
  | JSON | `org.jetbrains.kotlinx:kotlinx-serialization-json` (plugin already applied) |
  | HTTP + WebSocket | `com.squareup.okhttp3:okhttp` |
  | Preferences | `androidx.datastore:datastore-preferences` |
  | Secret storage | `com.google.crypto.tink:tink-android` with an Android Keystore master key, stored via DataStore. **Do not** use `androidx.security:security-crypto` (EncryptedSharedPreferences is deprecated). |
  | QR scanning | `com.google.android.gms:play-services-code-scanner` (Google code scanner; needs no CAMERA permission) |
  | Icons | `androidx.compose.material:material-icons-extended` |
  | Screenshot tests | Roborazzi (`io.github.takahirom.roborazzi`) with Robolectric |
  | Test fakes for HTTP | `com.squareup.okhttp3:mockwebserver` (+ `okhttp-tls` for `HeldCertificate`) |
  | Local database (stage 12) | `androidx.room` with the KSP plugin (`com.google.devtools.ksp`) |
  | Splash screen (stage 08) | `androidx.core:core-splashscreen` |
  | Licence screen (stage 13) | AboutLibraries (`com.mikepenz.aboutlibraries.plugin`, `aboutlibraries-compose-m3`) |
  | JVM UI/unit tests needing Android | Robolectric |
- Anything else needs a line in the PR explaining why the approved list was not enough.

## UI rules (from PRODUCT.md, made testable)

- Every tappable element is at least **48×48 dp** (`Modifier.minimumInteractiveComponentSize()`).
- Every icon-only control has a `contentDescription`. Decorative images use `null`.
- Status is never shown by colour or glow alone. There is always text or a TalkBack
  `stateDescription` too (e.g. "Claude, typing").
- Text uses `MaterialTheme.typography` styles in `sp`. Never hard-code font sizes in `dp`.
  Layout must work at **200 % font scale** without clipped or overlapping text.
- Animations check reduced motion: `ReducedMotion.isEnabled(context)` (created in stage 04), which
  reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0f`. When enabled, change state instantly.
- All user-visible strings live in `res/values/strings.xml`. No string literals in composables
  except in `@Preview` functions.
- The UI says **SPQR**, never "SPQR Relay" or "Relay".
- Fixture data shows a small "Sample data" chip in the chat header until stage 11 is DONE.

## Tests

- Every ViewModel gets JVM unit tests (`app/src/test`), using fakes, `runTest` and
  `StandardTestDispatcher`.
- Every new screen gets at least one Compose UI test (`app/src/androidTest`) **and** a Roborazzi
  screenshot test (after stage 02) in light, dark and 200 % font scale.
- Test names describe behaviour: `sendingMessage_appearsInTimelineAsMine`.

## Commits and PRs

- Branch name: `stage-NN-short-name`. One PR per stage.
- PR description sections: **What**, **How I verified** (paste the commands and results),
  **Assumptions**, **Screenshots** (for UI work).
- Write `stages/NN-name/output/report.md` and update the status row in root `CONTEXT.md` in the same PR.
