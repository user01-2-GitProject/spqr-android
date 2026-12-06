# Stage 05 — Group Chat screen

**Repo:** spqr-android · **Depends on:** 03, 04 · **Size:** L

Build the one main screen of the app from `mockups/regular-chat.html` in native Compose,
driven by `ChatRepository` (fixture bridge for now). Replace the template `MainScreen`.

Open the mockup in a browser before starting. It is the layout reference; the spec gives the
exact numbers.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/05-group-chat-screen/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-03, D-09 | defaults for open questions |
| `mockups/regular-chat.html` | whole file (open in a browser) | layout reference |
| `PRODUCT.md` | § Group Chat | behaviour intent |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Create (and delete) the files listed in `references/spec.md` § Files.
2. Do `references/spec.md` § Screen structure.
3. Do `references/spec.md` § ChatViewModel.
4. Do `references/spec.md` § Layout numbers (from the mockup; dp unless noted).
5. Write the tests in `references/spec.md` § Tests.
6. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | this repo (`app/`, `contract/` or root files named in the spec) | per `_config/conventions.md` |
| Screenshots | `app/src/test/screenshots/` (Roborazzi goldens) | PNG |
| Stage report | `stages/05-group-chat-screen/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `REVIEW` (checkpoint), or `BLOCKED: reason` |

## Checkpoint

Owner reviews the chat screenshots against the mockup before stages 06, 07 and 13 build on this screen. Set status to `REVIEW`, not `DONE`. The owner flips it to `DONE`. Stages that depend on this one wait; independent stages may proceed.

## Audit

**Acceptance checks**

```sh
./gradlew :app:testDebugUnitTest --tests "*ChatViewModelTest" --tests "*RomanNumeralTest"
./gradlew :app:recordRoborazziDebug   # first time only; commit the images
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest --tests "*ChatScreenTest"   # if an emulator is available
```
List under **Needs a phone check**: keyboard open with the composer visible; TalkBack reading
portraits and the typing line; watermark legibility.

**Definition of done**

- [ ] App launches straight into Group Chat with the fixture conversation and "Sample data" chip.
- [ ] Sending a message produces a sample typing indicator and a sample reply.
- [ ] Layout matches the mockup numbers above in Regular; spear rail in Roman.
- [ ] Template `MainScreen`, `DataRepository` and their tests are gone.
