# WO-08 — Welcome screen and Roman intro

**Repo:** spqr-android · **Depends on:** 04, 05 · **Size:** M

## Goal

First-launch welcome screen with the two wordmarks, the Roman mode switch and **Connect to
Bridge**, plus the ~1.9 s Roman intro transition. Routine launches skip it.

## Navigation
Add `NavKey`s `Welcome`, `Pairing`, `Chat`. Start destination:
- `Welcome` if `!settings.welcomeCompleted`.
- `Pairing` if welcome is completed but no bridge is paired (after WO-11; until then go to `Chat`).
- `Chat` otherwise.
Show nothing (keep the splash) until the first `settings` value loads, using
`installSplashScreen().setKeepOnScreenCondition { settingsNotLoaded }` (add `androidx.core:core-splashscreen`).

Until WO-11 is DONE, **Connect to Bridge** goes to a placeholder `Pairing` screen with a single
"Use sample bridge" button that marks welcome completed and opens Chat.

## Welcome layout (portrait phone)
Centered column, vertically centred:
1. **Two wordmarks side by side**, each "SPQR":
   - Left: Regular, system sans-serif, `displayMedium`, weight Medium, letter spacing 0.08 em.
   - Right: Roman, Cinzel SemiBold, same size.
   - The selected one: full `onSurface`, plus a soft glow (gold `#C9A23A` for Roman, `primary` for
     Regular). The other: **ghosted but legible**: 45 % alpha (must still pass 3:1 contrast on
     the background; check in `ContrastTest`).
   - Tapping a wordmark selects that mode (same as the switch).
   - Semantics: merge both into one node: "SPQR, Regular style selected" / "Roman style selected".
2. 32 dp gap, then a single centred **Roman mode** `Switch` with its label in one `Row` with
   `Modifier.toggleable(role = Role.Switch)` so TalkBack reads "Roman mode, off, switch".
3. 24 dp gap, then **Connect to Bridge** `Button`, min height 56 dp, full width up to 320 dp.
   Toggling the switch previews the theme live (`SpqrTheme(roman = …)`) and **does not move the
   button**: wordmark area has a fixed height.
Must work at 200 % font: wordmarks shrink with `autoSize`/`BasicText(autoSize = …)` rather than wrap.

Persist the choice with `SettingsStore.setRomanMode(on, fromSettings = false)`.

## Connect to Bridge transition
- **Regular**: navigate to Pairing immediately (default cross-fade).
- **Roman**: play the intro, then show Pairing. Total **1.9 s** (keep as one constant
  `ROMAN_INTRO_MS = 1900` so it can be tuned between 1800 and 2000).
  - Desktop reference: `spqr-desktop/apps/desktop/src/components/spqr-launch-splash.tsx`. Read it
    for the figures and timing, then trim its opening and tail to fit 1.9 s. Do not change desktop.
  - Phone version, built with `Transition`/`Animatable` in Compose:
    - 0–300 ms: Roman wordmark scales 1.0 → 1.15, other wordmark fades out.
    - 300–1300 ms: letters S, P, Q, R each drift apart and fade (stagger 120 ms), while simple
      figure silhouettes (vector drawables `ic_figure_*`, at most 3, drawn as plain shapes) slide
      outward and fade.
    - 1100–1900 ms: Pairing screen content fades and slides up 24 dp into view (overlapping the tail).
  - Tapping anywhere skips to the end.
- **Reduced motion**: no intro; instant switch to Pairing.

## Replays
- Routine launches never show the welcome or intro once `welcomeCompleted`.
- When Roman mode is turned **on in Settings** (WO-13), `pendingRomanIntro` is set; next time
  Chat is shown, play a chat-sized version of the intro (wordmark only, 1.2 s) over the chat,
  then `consumeRomanIntro()`. Skip with reduced motion.

## Tests
- `StartDestinationTest` (unit): Welcome / Pairing / Chat chosen correctly from settings + pairing state.
- `WelcomeViewModelTest`: switch and wordmark taps update Roman mode; Connect sets welcomeCompleted only after Pairing succeeds (or "Use sample bridge").
- Compose UI test: switch toggles; button bounds identical before and after toggling (assert `getBoundsInRoot()` equal).
- Screenshots: Regular selected, Roman selected, light/dark, 200 % font.
- Intro: a test with `mainClock.autoAdvance = false` that advances to 1900 ms and asserts Pairing is shown; and with reduced motion asserts Pairing is shown at 0 ms.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: intro feels right at 1.9 s; TalkBack reads the switch state.

## Definition of done
- [ ] First launch shows Welcome; later launches skip it.
- [ ] Toggling never moves the button.
- [ ] Roman intro is 1.9 s, skippable, and absent with reduced motion.
