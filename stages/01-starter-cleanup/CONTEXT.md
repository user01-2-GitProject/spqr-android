# Stage 01 — Starter cleanup and safety fixes

**Repo:** spqr-android · **Depends on:** none · **Size:** S

Make the Google starter template safe to build on: correct identity, no backup leak, keyboard
handling that works, tests that actually pass, and a release build that won't break later.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/01-starter-cleanup/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-01 | defaults for open questions |
| `PRODUCT.md` | § Build status | what the starter is today |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § 1. Rename the app identity (decision D-01).
2. Do `references/spec.md` § 2. Fix the manifest.
3. Do `references/spec.md` § 3. Make the backup rules exclude everything sensitive.
4. Do `references/spec.md` § 4. Keyboard handling.
5. Do `references/spec.md` § 5. Release build.
6. Do `references/spec.md` § 6. Fix the template tests.
7. Do `references/spec.md` § 7. Dependencies housekeeping.
8. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Stage report | `stages/01-starter-cleanup/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease          # must succeed with minify on (unsigned is fine)
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
grep -n windowSoftInputMode app/src/main/AndroidManifest.xml   # must be inside <activity>
grep -rn "com.example" app/ settings.gradle.kts && echo "FAIL: com.example still present" || echo OK
grep -rn "SPQR Relay\|SPQRRelay" app/ settings.gradle.kts && echo "FAIL" || echo OK
```

**Definition of done**

- [ ] No `com.example` or "SPQR Relay" anywhere in `app/` or `settings.gradle.kts`.
- [ ] `allowBackup="false"` and both rule files referenced and excluding all domains.
- [ ] `windowSoftInputMode` is on the activity.
- [ ] Both template tests pass and assert something real.
- [ ] Release build succeeds with R8 enabled.
- [ ] `PRODUCT.md` line "The generated starter still uses the working name SPQR Relay" removed.

## Out of scope

UI changes, new screens, CI (stage 02).
