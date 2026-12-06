# Stage 03 report — Domain model, BridgeClient and fixture bridge

**Status set:** DONE
**PR:** https://github.com/user01-2-GitProject/spqr-android/pull/4
**Dependencies missing when started:** none

## What changed
- Added pure-Kotlin domain models under `model/` (`Agent.kt`, `Chat.kt`, `Task.kt`, `Connection.kt`, `BridgeEvent.kt`).
- Added `bridge/BridgeClient.kt` (`BridgeException` + `BridgeClient` interface).
- Added `bridge/fixture/FixtureScript.kt` and `FixtureBridgeClient.kt` implementing virtual-time connect, 4-event history, `sendMessage` with `"fail"` error trigger + typing/reply sequence, and `assignTask` lifecycle events.
- Added `data/ChatRepository.kt` with `Pending`→`Sent`/`Failed` replacement, `retry`, `@Name` mention parsing, `seq` dedup, `lastSeq` tracking, and agent status updates.
- Added `AppContainer.kt`, `SpqrApp.kt`, and `android:name=".SpqrApp"` in `AndroidManifest.xml`.
- Added JVM virtual-time unit tests `FixtureBridgeClientTest.kt` and `ChatRepositoryTest.kt`.

## Assumptions
- D-01 (from Stage 01): Base package `io.github.user012gitproject.spqr`.
- D-02: Unmentioned chat messages route to `claude`.
- D-05: Used the 5 default task presets (`review`, `fix`, `plan`, `summarize`, `test`).
- Used `kotlin.time.Instant` and `kotlin.time.Clock` (Kotlin 2.3 stdlib).

## Audit results
```
./gradlew :app:testDebugUnitTest --tests "*FixtureBridgeClientTest" --tests "*ChatRepositoryTest" -> BUILD SUCCESSFUL (9 tests)
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug -> BUILD SUCCESSFUL
find app/src/main -path "*/model/*.kt" | xargs grep -ln "^import android" -> OK
```
- [x] Model, interface, fixture, and repository exist with exact spec shapes.
- [x] All listed tests exist and pass on virtual time (< 5 s).
- [x] No UI changes.

## Needs a phone check
- None (pure JVM domain/fixture/repository layer).

## Notes for the next stage
- `AppContainer` currently constructs `FixtureBridgeClient(appScope, Clock.System)` and `ChatRepository(bridge, appScope)`.
