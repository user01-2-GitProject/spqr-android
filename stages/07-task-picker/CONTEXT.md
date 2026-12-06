# Stage 07 — Task assignment picker

**Repo:** spqr-android · **Depends on:** 05 · **Size:** M

The **Task** rail button opens a character-select sheet where the user picks one **General**,
one or more **Legionaries**, a preset task and an optional personality, then taps **Assign** to
post the task into Group Chat.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/07-task-picker/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-05, D-06 | defaults for open questions |
| `PRODUCT.md` | § Task assignment | intent and accessibility promises |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Create (and delete) the files listed in `references/spec.md` § Files.
2. Do `references/spec.md` § Portrait grid.
3. Do `references/spec.md` § Selection rules.
4. Do `references/spec.md` § Below the grid.
5. Do `references/spec.md` § Accessibility.
6. Do `references/spec.md` § Result.
7. Write the tests in `references/spec.md` § Tests.
8. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/07-task-picker/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

Owner reviews the task picker screenshots (glows, markers, sizes). Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*TaskPickerViewModelTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: TalkBack announces name, selection and role; touch targets don't shift.

**Definition of done**

- [ ] Selection rules 1–5 implemented and tested.
- [ ] Markers and glows differ for General and Legionary; no text role labels on portraits.
- [ ] Assign posts to the timeline and fixture status + handoffs follow.
