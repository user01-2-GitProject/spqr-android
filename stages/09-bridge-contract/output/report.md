# Stage 09 report — Bridge phone contract

**Status set:** REVIEW (pending Android CI and the owner's contract approval)  
**PR:** [Stage 09 branch and review](https://github.com/user01-2-GitProject/spqr-android/compare/main...stage-09-bridge-contract)  
**Dependencies missing when started:** none.

## What changed
- Added canonical, synthetic phone/v1 JSON fixtures and a SHA-256 manifest.
- Added Kotlin wire DTOs, event and domain mappers, and an offline pairing-URI parser.
- Added JVM tests for fixtures, request round trips, forward compatibility, attribution, and invalid URI handling.

## Assumptions
- Preserved D-02, D-04, D-05, D-06 and D-11 defaults as documented. This stage adds no job dispatch, transport or networking.
- Absent optional request fields are omitted. The canonical API object examples also serve as fixtures for the response payloads.
- Another phone's owner maps to Bridge with separate display-name metadata so a later UI can show the correct name without attributing it to this phone. Disabled agent flags remain available on the wire DTO.

## Audit results
- [x] `(cd contract/phone-v1 && sha256sum -c SHA256SUMS)`: all 29 JSON fixtures match.
- [x] DTOs, mappers and parser implemented; no networking added.
- [ ] `:app:testDebugUnitTest`, `:app:assembleDebug`, `:app:lintDebug`: pending Android GitHub Actions.

## Needs a phone check
- None for these JVM-only changes. Owner contract approval remains required before Stage 10 can build a listener.

## Notes for the next stage
- Stage 10 vendors the canonical fixtures; do not change phone/v1 behavior independently.
- The parser does not connect or authenticate. Stage 11 must enforce the pinned-key transport contract.
