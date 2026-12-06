# Stage 08 — Welcome screen and Roman intro

**Repo:** spqr-android · **Depends on:** 04, 05 · **Size:** M

First-launch welcome screen with the two wordmarks, the Roman mode switch and **Connect to
Bridge**, plus the ~1.9 s Roman intro transition. Routine launches skip it.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/08-welcome-and-roman-intro/references/spec.md` | whole file | exact steps, numbers and tests |
| `PRODUCT.md` | § Welcome and animation | intent and timing |
| `spqr-desktop/apps/desktop/src/components/spqr-launch-splash.tsx` | whole file, read only | desktop intro to trim |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Navigation.
2. Do `references/spec.md` § Welcome layout (portrait phone).
3. Do `references/spec.md` § Connect to Bridge transition.
4. Do `references/spec.md` § Replays.
5. Write the tests in `references/spec.md` § Tests.
6. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/08-welcome-and-roman-intro/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

Owner tries the 1.9 s Roman intro on a phone and tunes `ROMAN_INTRO_MS` if needed. Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: intro feels right at 1.9 s; TalkBack reads the switch state.

**Definition of done**

- [ ] First launch shows Welcome; later launches skip it.
- [ ] Toggling never moves the button.
- [ ] Roman intro is 1.9 s, skippable, and absent with reduced motion.
