# Stage 12 — Connection resilience

**Repo:** spqr-android · **Depends on:** 11 · **Size:** M

The phone drops off Wi-Fi, sleeps, leaves the tailnet and comes back. The chat must recover by
itself, never lose or duplicate messages, and always tell the user what state it's in.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/12-connection-resilience/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-12 | defaults for open questions |
| `shared/phone-v1/spec.md` | § A4 Live stream | resume and close codes |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Reconnect.
2. Do `references/spec.md` § Resume without gaps.
3. Do `references/spec.md` § Local timeline cache.
4. Do `references/spec.md` § Outgoing queue.
5. Do `references/spec.md` § UI.
6. Write the tests in `references/spec.md` § Tests.
7. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/12-connection-resilience/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*ReconnectPolicyTest" --tests "*ResumeTest" --tests "*OutboxTest" --tests "*TimelineCacheTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: toggle airplane mode mid-conversation; turn Tailscale off and on; lock the
phone for 5 minutes; confirm no duplicate or missing messages.

**Definition of done**

- [ ] Recovers from network loss automatically with visible status.
- [ ] No duplicates or gaps after reconnect (tested).
- [ ] Offline messages are queued and sent once.
