# Stage 14 — Accessibility pass and release readiness

**Repo:** spqr-android · **Depends on:** 05–13 · **Size:** M

Verify the whole app against the accessibility promises in PRODUCT.md, and prepare a signed
release build for Google Play internal testing.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/14-accessibility-and-release/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-01 | defaults for open questions |
| `PRODUCT.md` | § Welcome and animation (last paragraph), § Build status | accessibility promises, release state |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Automated.
2. Do `references/spec.md` § Manual checklist (do on a phone with TalkBack; paste results in the PR).
3. Do `references/spec.md` § Part 2 — Release readiness.
4. Run the automated checks below.
5. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/14-accessibility-and-release/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

A person fills in the TalkBack checklist on a real phone. Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintRelease :app:bundleRelease
./gradlew :app:connectedDebugAndroidTest   # with accessibility checks enabled
```

**Definition of done**

- [ ] Automated accessibility checks on and passing.
- [ ] Manual TalkBack checklist filled in by a person on a real phone.
- [ ] Signed `.aab` builds when signing config is present; release build works on a device.
- [ ] Store listing, privacy policy and Data safety drafts exist.
