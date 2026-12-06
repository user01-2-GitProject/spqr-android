# Stage 04 report — Preferences, themes and reduced motion

**Status set:** REVIEW
**PR:** https://github.com/user01-2-GitProject/spqr-android/pull/5
**Dependencies missing when started:** none

## What changed
- Added `androidx.datastore:datastore-preferences` (`1.3.0`) and `data/SettingsStore.kt` (`AppSettings`, `SettingsStore`) wired through `AppContainer` and `MainActivity`.
- Added `ui/theme/RegularColors.kt` (from `mockups/regular-chat.html`) and `ui/theme/RomanColors.kt` (from SPQR Desktop palette), removed starter commented palette from `Color.kt`.
- Bundled `app/src/main/res/font/cinzel_variable.ttf` and `app/src/main/assets/licenses/Cinzel-OFL.txt` (verified SIL OFL 1.1), and defined `Cinzel` SemiBold (600) in `Type.kt`.
- Updated `Theme.kt` (`SpqrTheme(roman, darkTheme)`, `LocalSpqrStyle`, `SpqrStyle`).
- Added `ui/ReducedMotion.kt` (`ReducedMotion.isEnabled`, `rememberReducedMotion`).
- Added `SettingsStoreTest.kt`, `ContrastTest.kt`, `ThemeSwatchScreenshotTest.kt`, and recorded theme swatch + updated main screen Roborazzi PNGs.

## Assumptions
- D-01 (from Stage 01): Base package `io.github.user012gitproject.spqr`.
- D-09, D-10: Cinzel SemiBold (600) used only for `wordmark` and `watermark` in Roman mode; Roman `#D4202F` `primary` passed WCAG AA (5.19:1) without darkening.

## Audit results
```
./gradlew :app:recordRoborazziDebug -> BUILD SUCCESSFUL
./gradlew :app:testDebugUnitTest --tests "*SettingsStoreTest" --tests "*ContrastTest" -> BUILD SUCCESSFUL
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug -> BUILD SUCCESSFUL (Lint found no new issues)
test -f app/src/main/res/font/cinzel_variable.ttf && test -f app/src/main/assets/licenses/Cinzel-OFL.txt -> OK
```
- [x] Settings persist across store recreation (`SettingsStoreTest`).
- [x] Four colour schemes; no M3 baseline purple left.
- [x] Cinzel bundled with SIL OFL 1.1 licence file, used only for Roman wordmark/watermark.
- [x] All contrast assertions pass (`>= 4.5:1`, minimum 5.19:1).

## Needs a phone check
- Owner checkpoint: review `theme_swatch_regular_*` and `theme_swatch_roman_*` screenshots and Cinzel rendering/Roman palette on a physical phone (D-10).

## Notes for the next stage
- `SpqrTheme` provides `LocalSpqrStyle` (`roman`, `generalGlow`, `legionaryGlow`, `wordmark`, `watermark`).
