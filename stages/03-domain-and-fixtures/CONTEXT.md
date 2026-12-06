# Stage 03 — Domain model, BridgeClient and fixture bridge

**Repo:** spqr-android · **Depends on:** 01 · **Size:** M

Create the app's core data model, one `BridgeClient` interface that every screen talks to, a
**fixture** implementation that behaves like a live bridge (scripted replies, typing, handoffs),
and a `ChatRepository` that turns bridge events into a timeline. After this, all UI work can
proceed without a real bridge, and swapping in the real one (stage 11) changes no UI code.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/03-domain-and-fixtures/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-02, D-05 | defaults for open questions |
| `shared/phone-v1/spec.md` | § A5 Objects only | model names must line up with the contract |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Create (and delete) the files listed in `references/spec.md` § Files to create.
2. Do `references/spec.md` § The model (copy these shapes; names are part of the contract with stage 09).
3. Do `references/spec.md` § The interface.
4. Do `references/spec.md` § Fixture bridge behaviour (FixtureBridgeClient).
5. Do `references/spec.md` § ChatRepository.
6. Do `references/spec.md` § Wiring.
7. Write the tests in `references/spec.md` § Tests (app/src/test).
8. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Stage report | `stages/03-domain-and-fixtures/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*FixtureBridgeClientTest" --tests "*ChatRepositoryTest"
./gradlew :app:assembleDebug :app:lintDebug
find app/src/main -path "*/model/*.kt" | xargs grep -ln "^import android" && echo "FAIL: Android import in model" || echo OK
```

**Definition of done**

- [ ] Model, interface, fixture and repository exist with the shapes above.
- [ ] All listed tests exist and pass on virtual time (no real sleeps; suite runs in < 5 s).
- [ ] No UI changes yet.
