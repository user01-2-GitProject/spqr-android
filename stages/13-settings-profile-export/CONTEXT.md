# Stage 13 — Settings, Profile, Export

**Repo:** spqr-android · **Depends on:** 05, 04 · **Size:** M

Build the three remaining tool-rail sheets: **Settings**, **Profile** and **Export**, plus the
Agent sheet from D-03. All open as bottom sheets over the chat (PRODUCT.md: Group Chat is the only
main screen).

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/13-settings-profile-export/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-03, D-08 | defaults for open questions |
| `PRODUCT.md` | § What each button does | sheet contents |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Settings sheet.
2. Do `references/spec.md` § Profile sheet.
3. Do `references/spec.md` § Export (D-08).
4. Do `references/spec.md` § Agent sheet (D-03).
5. Write the tests in `references/spec.md` § Tests.
6. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/13-settings-profile-export/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: share sheet opens and the file opens in another app.

**Definition of done**

- [ ] All four sheets work from the rail and header.
- [ ] Licenses include Cinzel's OFL text and all libraries.
- [ ] Export matches D-08 and contains no secrets.
