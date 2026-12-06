# SPQR for Android (Layer 0: where am I?)

A Kotlin + Jetpack Compose app that pairs with **SPQR Bridge** (Python, on the owner's Linux
computer) by QR code and shows the owner's coding agents in one group chat: messages, task
assignment, agent-to-agent handoffs, and an optional "Roman mode" look.

This repo is organised with the **Interpretable Context Methodology** (folders are the workflow):

| Path | Layer | What it is |
|---|---|---|
| `CLAUDE.md` | 0 | This file. Always loaded. |
| `CONTEXT.md` | 1 | Routing: stage status table and how to pick the next stage. |
| `stages/NN-name/CONTEXT.md` | 2 | The stage contract: Inputs, Process, Outputs, Audit. |
| `_config/`, `shared/`, `stages/*/references/` | 3 | Stable rules and specs. Load only what a stage's Inputs table names. |
| `stages/*/output/`, `app/`, `contract/` | 4 | Working artifacts that change each run. |
| `setup/questionnaire.md` | — | One-time owner questions; answers land in `_config/decisions.md`. |

`PRODUCT.md` is the product brief (intent). `mockups/regular-chat.html` is the layout reference.

## If you were told "go do the thing" (or anything that vague)

Read `CONTEXT.md` next and follow it. Load nothing else until a stage contract tells you to.

## Hard rules

- One stage per run, one PR per stage. Don't do work from later stages.
- Never block on an open question: use the default in `_config/decisions.md` and record it in
  your stage report under **Assumptions**.
- Never commit secrets, tokens, keystores, `local.properties` or `google-services.json`.
- Never log, export or back up a bridge token (`shared/phone-v1/spec.md` § A1).
- Never skip, delete or `@Ignore` a failing test to get green.
- Fixture data is labelled "Sample data" in the UI until stage 11 is `DONE`.
- Don't change SPQR-bridge from this repo. Stage 10 runs in a checkout of SPQR-bridge.
- Don't edit another stage's `output/`. Stage outputs are for humans to review and edit.

## Build and test

```sh
./gradlew :app:assembleDebug               # build
./gradlew :app:testDebugUnitTest           # JVM unit tests
./gradlew :app:verifyRoborazziDebug       # screenshot tests (after stage 02)
./gradlew :app:lintDebug                   # lint
./gradlew :app:connectedDebugAndroidTest   # needs an emulator or device
```
Needs JDK 17 and Android SDK platform 36 (`ANDROID_HOME` or `local.properties` `sdk.dir=`).
Without an emulator, run the rest and say so in the stage report.
