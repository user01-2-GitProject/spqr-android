# WO-04 — Preferences, themes and reduced motion

**Repo:** spqr-android · **Depends on:** 01 · **Size:** M

## Goal

Persist the user's choices (Roman mode, welcome seen, local profile, selected agents), build
the **Regular** and **Roman** colour schemes, bundle the Cinzel display font with its licence,
and add one helper for reduced motion.

## Steps

### 1. Preferences (`data/SettingsStore.kt`)
Use `androidx.datastore:datastore-preferences`. One DataStore named `settings`.

```kotlin
data class AppSettings(
  val romanMode: Boolean = false,
  val welcomeCompleted: Boolean = false,
  val profileName: String = "",          // empty = "logged out"
  val profileIconKey: String = "initial",// "initial" or one of the built-in icon keys
  val visibleAgentIds: Set<String>? = null, // null = show all agents
  val pendingRomanIntro: Boolean = false, // set when Roman mode is switched ON in Settings
)
class SettingsStore(context: Context) {
  val settings: Flow<AppSettings>
  suspend fun setRomanMode(on: Boolean, fromSettings: Boolean) // fromSettings && on -> pendingRomanIntro = true
  suspend fun markWelcomeCompleted()
  suspend fun consumeRomanIntro()
  suspend fun setProfile(name: String, iconKey: String)
  suspend fun clearProfile()   // "Log out": name = "", icon = "initial"
  suspend fun setVisibleAgents(ids: Set<String>?)
}
```
Expose it from `AppContainer`. Bridge credentials do **not** go here (WO-11 has its own store).

### 2. Regular palette (`ui/theme/RegularColors.kt`)
Take the mockup's CSS variables and map them to Material 3 roles:

| Mockup var | Light | Dark | M3 role(s) |
|---|---|---|---|
| `--surface` | `#FCFCFF` | `#15171B` | `background`, `surface` |
| `--ink` | `#1B1B20` | `#E6E7ED` | `onBackground`, `onSurface` |
| `--quiet` | `#4B505A` | `#BBC1CE` | `onSurfaceVariant` |
| `--line` | `#D9DAE2` | `#444852` | `outlineVariant`, `outline` |
| `--bubble` | `#EFF0F5` | `#242831` | `surfaceContainer`, `surfaceVariant` |
| `--active` | `#DBE7FF` | `#283C62` | `primaryContainer` |
| `--action` | `#365B96` | `#AFC7FF` | `primary` |
| `--on-action` | `#FFFFFF` | `#142949` | `onPrimary` |

`onPrimaryContainer` = `--ink`. Fill every remaining role (don't leave M3 baseline purple
anywhere): derive `secondary`/`tertiary` from `primary`, and set `error` to `#BA1A1A` / `#FFB4AB`.
Delete the unused commented-out colour block in `Color.kt`.

### 3. Roman palette (`ui/theme/RomanColors.kt`)
From SPQR Desktop (`spqr-desktop/apps/desktop/src/themes/spqr.ts`), so the two apps match:

| Role | Light | Dark |
|---|---|---|
| background / surface | `#FBF8F1` | `#1A0709` |
| onBackground / onSurface | `#2A0A0D` | `#F4EEE4` |
| onSurfaceVariant | `#7A6355` | `#B5A08E` |
| outline / outlineVariant | `#E6D9C6` | `#3D1A1D` |
| surfaceContainer (bubbles) | `#F3EBDD` | `#2E1013` |
| primaryContainer (my bubble, active) | `#F3E6D8` | `#3A0F14` |
| onPrimaryContainer | `#5A1218` | `#E7CB72` |
| primary | `#D4202F` | `#D4202F` |
| onPrimary | `#FFFFFF` | `#FFFFFF` |
| secondary (oxblood) | `#5A1218` | `#5A1218` |
| tertiary (gold) | `#A8842A` | `#C9A23A` |

Glow colour for portraits: gold `#C9A23A` (General) and red `#D4202F` (Legionary) in Roman mode;
`primary` and `tertiary` in Regular mode.

### 4. Theme entry point
```kotlin
@Composable fun SpqrTheme(roman: Boolean = false, darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)
```
- Picks one of four schemes. No dynamic colour.
- Provides `LocalSpqrStyle` with `data class SpqrStyle(val roman: Boolean, val generalGlow: Color, val legionaryGlow: Color, val wordmark: TextStyle, val watermark: TextStyle)`.
- `MainActivity` collects `SettingsStore.settings` and passes `romanMode`.

### 5. Cinzel font
- Download the variable TTF `Cinzel[wght].ttf` and `OFL.txt` from
  `https://github.com/google/fonts/tree/main/ofl/cinzel`. (Desktop bundles the same family as
  WOFF2, which Android can't use.)
- Save as `app/src/main/res/font/cinzel_variable.ttf` and the licence as
  `app/src/main/assets/licenses/Cinzel-OFL.txt`.
- `val Cinzel = FontFamily(Font(R.font.cinzel_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))))`.
- Cinzel is used **only** for: the Roman wordmark, the Roman intro lettering and the chat
  watermark in Roman mode (D-09). Everything else uses `FontFamily.Default`.
- Check the OFL text says "SIL Open Font License, Version 1.1". If it doesn't, stop and mark
  this order `BLOCKED: Cinzel licence differs`.

### 6. Reduced motion (`ui/ReducedMotion.kt`)
```kotlin
object ReducedMotion {
  fun isEnabled(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}
@Composable fun rememberReducedMotion(): Boolean
```

### 7. Contrast check
Write `ContrastTest` (JVM unit test) that computes WCAG contrast ratios for every pair below in
all four schemes and asserts the minimum:
- `onSurface` on `surface` ≥ 4.5
- `onSurfaceVariant` on `surface` ≥ 4.5
- `onSurface` on `surfaceContainer` ≥ 4.5
- `onPrimaryContainer` on `primaryContainer` ≥ 4.5
- `onPrimary` on `primary` ≥ 4.5 (if Roman red fails, darken Roman `primary` in light mode to the
  nearest shade that passes, and note it in the PR)

## Tests
- `SettingsStoreTest` (Robolectric or a temp-file DataStore): defaults; Roman on from Settings sets `pendingRomanIntro`; `consumeRomanIntro` clears it; `clearProfile` resets name and icon.
- `ContrastTest` as above.
- Screenshot test of a small "theme swatch" composable in Regular and Roman, light and dark.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*SettingsStoreTest" --tests "*ContrastTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
test -f app/src/main/res/font/cinzel_variable.ttf && test -f app/src/main/assets/licenses/Cinzel-OFL.txt && echo OK
```

## Definition of done
- [ ] Settings persist across process death.
- [ ] Four colour schemes; no M3 baseline purple left.
- [ ] Cinzel bundled with its licence file, used only where D-09 says.
- [ ] All contrast assertions pass.
