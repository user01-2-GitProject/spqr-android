# Stage 09 reference — Bridge phone contract: spec, models, golden fixtures

Details for `stages/09-bridge-contract/CONTEXT.md`. Section names here are what the stage contract's Process steps point to.

## Steps

1. **Golden fixtures**: create `contract/phone-v1/` at the repo root with one JSON file per
   example, named `<kind>.<name>.json`, e.g.
   `hello.response.json`, `pair.request.json`, `pair.response.json`, `agents.response.json`,
   `presets.response.json`, `events.response.json`, `messages.request.json`,
   `messages.response.json`, `tasks.request.json`, `tasks.response.json`, `error.unknown_agent.json`,
   and one per event type `event.message.created.json`, `event.agent.typing.json`,
   `event.agent.status.json`, `event.task.created.json`, `event.task.status.json`,
   `event.task.handoff.json`, plus `event.unknown.json` (`"type":"future.thing"`).
   Add `contract/phone-v1/README.md` saying: "Canonical copy. SPQR-bridge vendors these under
   `tests/contract/phone-v1/`; change both together." and `contract/phone-v1/SHA256SUMS`
   (`sha256sum *.json > SHA256SUMS`).
2. **Gradle**: make the fixtures available to unit tests:
   `android { sourceSets["test"].resources.srcDir("$rootDir/contract") }`.
3. **DTOs** in `bridge/http/dto/` with `@Serializable` and `@SerialName` snake_case names. One
   `Json` instance: `Json { ignoreUnknownKeys = true; explicitNulls = false }`.
   Events: decode the envelope as `EventEnvelopeDto(seq, type, at, data: JsonObject)` then switch on
   `type`; unknown types return `null` and are skipped (never crash).
4. **Mappers** `bridge/http/Mappers.kt`: DTO → model (stage 03 types). Author `owner` whose
   `device_id` equals our device id → `Author.Me`; other owners → `Author.Bridge` with the name
   shown (rare: a second phone). Status strings → enums; unknown enum strings → a safe default
   (`AgentStatus.Offline`, `TaskState.Interrupted`) plus a log line without message content.
5. **Pairing URI parser** `bridge/pairing/PairingUri.kt`:
   ```kotlin
   data class PairingUri(val host: String, val port: Int, val bridgeName: String, val fingerprint: String, val code: String)
   fun PairingUri.Companion.parse(raw: String): Result<PairingUri>
   ```
   Rejects: scheme ≠ `spqr`, host ≠ `pair`, `v` ≠ `1`, missing params, port outside 1–65535,
   fingerprint not 43 base64url chars, code not matching `^[0-9A-HJKMNP-TV-Z]{5}-[0-9A-HJKMNP-TV-Z]{5}$`
   (normalise lowercase → uppercase and `O`→`0`, `I`/`L`→`1` before matching).
   Also `fun formatShortFingerprint(fp: String) = fp.take(8).uppercase().chunked(4).joinToString("-")`.

## Tests
- `ContractFixturesTest`: every `contract/phone-v1/*.json` file decodes with the matching DTO; re-encoding a request DTO yields JSON equal (as `JsonElement`) to its fixture; `event.unknown.json` decodes to `null` without throwing; fixtures with an extra unknown field still decode.
- `MappersTest`: each event fixture maps to the expected `BridgeEvent`; owner with our device id → `Author.Me`.
- `PairingUriTest`: a valid URI parses; each rejection rule has a case; code normalisation works.
