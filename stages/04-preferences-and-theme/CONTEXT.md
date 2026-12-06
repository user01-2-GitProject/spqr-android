# Stage 04 — Preferences, themes and reduced motion

**Repo:** spqr-android · **Depends on:** 01 · **Size:** M

Persist the user's choices (Roman mode, welcome seen, local profile, selected agents), build
the **Regular** and **Roman** colour schemes, bundle the Cinzel display font with its licence,
and add one helper for reduced motion.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/04-preferences-and-theme/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-09 | defaults for open questions |
| `PRODUCT.md` | § Roman mode | what Roman mode may change |
| `mockups/regular-chat.html` | `#relay-phone` CSS variables | source of the Regular palette |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § 1. Preferences (`data/SettingsStore.kt`).
2. Do `references/spec.md` § 2. Regular palette (`ui/theme/RegularColors.kt`).
3. Do `references/spec.md` § 3. Roman palette (`ui/theme/RomanColors.kt`).
4. Do `references/spec.md` § 4. Theme entry point.
5. Do `references/spec.md` § 5. Cinzel font.
6. Do `references/spec.md` § 6. Reduced motion (`ui/ReducedMotion.kt`).
7. Do `references/spec.md` § 7. Contrast check.
8. Write the tests in `references/spec.md` § Tests.
9. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/04-preferences-and-theme/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

Owner looks at the theme swatch screenshots (and Cinzel on a phone, D-10) before stages 05 and 08 build on them. Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*SettingsStoreTest" --tests "*ContrastTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
test -f app/src/main/res/font/cinzel_variable.ttf && test -f app/src/main/assets/licenses/Cinzel-OFL.txt && echo OK
```

**Definition of done**

- [ ] Settings persist across process death.
- [ ] Four colour schemes; no M3 baseline purple left.
- [ ] Cinzel bundled with its licence file, used only where D-09 says.
- [ ] All contrast assertions pass.
