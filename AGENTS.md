# Instructions for coding agents

You are working on **SPQR for Android**: a Kotlin + Jetpack Compose client that pairs with
SPQR Bridge (Python, runs on the owner's Linux computer) and shows the owner's agents in one
group chat.

## If you were told "go do the thing" (or anything that vague)

1. Open [`docs/plan/README.md`](docs/plan/README.md).
2. In the **Status** table, pick the **first** work order whose status is `TODO` and whose
   `Depends on` entries are all `DONE`.
3. Read that work order top to bottom. Read [`docs/plan/00-conventions.md`](docs/plan/00-conventions.md)
   before writing any code. Read [`PRODUCT.md`](PRODUCT.md) for intent and
   [`mockups/regular-chat.html`](mockups/regular-chat.html) for layout when the order says so.
4. Do exactly that work order. Nothing from later orders.
5. Run every command in its **Acceptance checks** section. All must pass.
6. In `docs/plan/README.md`, set the order's status to `DONE` (or `BLOCKED: <one-line reason>`),
   in the same commit as the work.
7. Open one pull request per work order, titled `WO-NN: <order title>`.

If a work order says a decision is open, use the default in
[`docs/plan/decisions.md`](docs/plan/decisions.md). Do not stop to ask. Record anything you had
to assume in the PR description under **Assumptions**.

If you were told to do a specific work order ("do WO-05"), do that one, even if earlier ones are
not done, but say in the PR which dependencies were missing.

## Hard rules

- Never commit secrets, tokens, keystores, `local.properties` or `google-services.json`.
- Never log, export or back up a bridge token. See `docs/plan/09-bridge-contract.md` § Security.
- Never skip, delete or `@Ignore` a failing test to get green. Fix the code or the test's
  wrong expectation, and say which in the PR.
- Fixture (fake) data must be visibly labelled "Sample data" in the UI until WO-11 is done.
- Do not change `SPQR-bridge` from this repo. Bridge work orders (WO-10) say which repo to use.
- Keep `PRODUCT.md` as the product source of truth. If a work order contradicts it, follow the
  work order and note the conflict in the PR.

## Build and test commands

```sh
./gradlew :app:assembleDebug          # build
./gradlew :app:testDebugUnitTest      # JVM unit tests
./gradlew :app:lintDebug              # Android lint
./gradlew :app:connectedDebugAndroidTest   # instrumented tests (needs emulator/device)
```

Requirements: JDK 17, Android SDK with platform 36 (`ANDROID_HOME` set or `local.properties`
with `sdk.dir=`). If you have no emulator, run everything except `connectedDebugAndroidTest`
and say so in the PR.
