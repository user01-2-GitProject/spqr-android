# Stage 02 — CI, lint and screenshot-test setup

**Repo:** spqr-android · **Depends on:** 01 · **Size:** S

Every pull request is built, unit-tested, linted and screenshot-tested automatically, so later
stages cannot silently break earlier ones.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/02-ci/references/spec.md` | whole file | exact steps, numbers and tests |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § 1. GitHub Actions workflow.
2. Do `references/spec.md` § 2. Gradle wrapper validation.
3. Do `references/spec.md` § 3. Lint configuration.
4. Do `references/spec.md` § 4. Roborazzi (screenshot tests on the JVM).
5. Do `references/spec.md` § 5. README badge.
6. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Stage report | `stages/02-ci/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:recordRoborazziDebug
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug
ls app/src/test/screenshots/*.png | wc -l     # >= 3
```
Then push the branch and confirm the **Android** workflow is green on the PR.

**Definition of done**

- [ ] Workflow runs on every PR and is green.
- [ ] Lint baseline committed; new lint errors fail CI.
- [ ] Screenshot helper renders light, dark and 200 % font scale.

## Out of scope

Instrumented (emulator) tests in CI. Add later if wanted; they are slow and flaky on free runners.
