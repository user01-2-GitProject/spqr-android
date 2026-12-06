# Stage 06 — Composer "+" menu, attachments, quick emoji

**Repo:** spqr-android · **Depends on:** 05 · **Size:** M

Make the composer's **+** button open an upward menu with **Add file**, **Add image**,
**Log in / Log out**, and the quick emoji row **👍 👎 ❤️ 🎉**, per PRODUCT.md. Support picking
attachments with the system pickers and showing them before sending.

(The mockup shows "Switch profile" in this menu. PRODUCT.md is newer and says **Log in / Log
out**. Follow PRODUCT.md.)

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/06-composer-menu/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-07 | defaults for open questions |
| `PRODUCT.md` | § Group Chat, Composer row | menu contents |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Menu.
2. Do `references/spec.md` § Attachments (D-07).
3. Do `references/spec.md` § Quick emoji.
4. Do `references/spec.md` § Log in / Log out.
5. Write the tests in `references/spec.md` § Tests.
6. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/06-composer-menu/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: menu stays visible above the keyboard; system photo picker and file picker open.

**Definition of done**

- [ ] Menu opens upward with all items and correct labels.
- [ ] Image and file picking work without requesting storage permissions.
- [ ] Emoji sends instantly; Log in/Log out toggles the local profile only.
