# Stage 09 — Bridge phone contract: spec, models, golden fixtures

**Repo:** spqr-android · **Depends on:** 03 · **Size:** M

Encode Part A as golden fixtures, Kotlin DTOs and mappers, with tests, so stage 11 only has to do
networking.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/09-bridge-contract/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-02, D-04, D-05, D-06, D-11 | defaults for open questions |
| `shared/phone-v1/spec.md` | whole file | the contract to encode |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Steps, item 1: golden fixtures in `contract/phone-v1/`.
2. Do `references/spec.md` § Steps, item 2: expose fixtures to unit tests.
3. Do `references/spec.md` § Steps, item 3: DTOs.
4. Do `references/spec.md` § Steps, item 4: mappers.
5. Do `references/spec.md` § Steps, item 5: pairing URI parser.
6. Write the tests in `references/spec.md` § Tests.
7. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Stage report | `stages/09-bridge-contract/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

Owner approves `shared/phone-v1/spec.md` (D-11) before stage 10 builds a server on it. Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*ContractFixturesTest" --tests "*MappersTest" --tests "*PairingUriTest"
(cd contract/phone-v1 && sha256sum -c SHA256SUMS)
./gradlew :app:assembleDebug :app:lintDebug
```

**Definition of done**

- [ ] Every object, request, response and event in Part A has a fixture file.
- [ ] DTOs + mappers + parser exist and all tests pass.
- [ ] No networking code yet (that is stage 11).
