# Stage 11 — QR pairing, credential storage, real bridge client

**Repo:** spqr-android · **Depends on:** 09 (stage 10 needed only for the real-phone check) · **Size:** L

Pair the phone with a real SPQR Bridge by scanning its QR code (or typing the code), store the
credential safely, and talk to the bridge with an `HttpBridgeClient` that implements the same
`BridgeClient` interface as the fixture. Fixture and real connections stay separate.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/11-pairing-and-real-client/references/spec.md` | whole file | exact steps, numbers and tests |
| `shared/phone-v1/spec.md` | § A1–A4 | transport, pairing, endpoints, stream |
| `PRODUCT.md` | § Connect to Bridge | pairing UX intent |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § 1. Credential store (`data/CredentialStore.kt`).
2. Do `references/spec.md` § 2. Pinned HTTP client (`bridge/http/PinnedTls.kt`).
3. Do `references/spec.md` § 3. `HttpBridgeClient : BridgeClient`.
4. Do `references/spec.md` § 4. Choosing the implementation (`AppContainer`).
5. Do `references/spec.md` § 5. Pairing screens (`ui/pairing/`).
6. Do `references/spec.md` § 6. Network config.
7. Write the tests in `references/spec.md` § Tests.
8. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/11-pairing-and-real-client/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*CredentialStoreTest" --tests "*PinnedTlsTest" --tests "*HttpBridgeClientTest" --tests "*PairingViewModelTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:assembleRelease :app:lintDebug
grep -rn "HttpLoggingInterceptor.Level.BODY\|Level.HEADERS" app/src/main && echo "FAIL" || echo OK
```
**Needs a phone check** (requires stage 10 DONE): scan a real QR from `spqr-bridge-phone pair`,
confirm, send a message, get a reply, assign a task and see a handoff. Record what was verified
on a phone versus only in tests (PRODUCT.md "First implementation pass" step 3–4).

**Definition of done**

- [ ] Phone pairs by QR and by manual code; credential is Keystore-protected and redacted.
- [ ] TLS is pinned; mismatch is rejected before any request.
- [ ] Real and fixture bridges never share a timeline; "Sample data" chip disappears when real.
