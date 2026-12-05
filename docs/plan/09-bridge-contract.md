# WO-09 — Bridge phone contract: spec, models, golden fixtures

**Repo:** spqr-android · **Depends on:** 03 · **Size:** M

This file is two things:
1. **The spec** (Part A): the HTTP + WebSocket API that SPQR Bridge exposes to the phone
   ("phone door", protocol `phone/v1`). WO-10 implements it in `SPQR-bridge`; WO-11 consumes it.
2. **The Android work order** (Part B): golden JSON fixtures, Kotlin DTOs, mappers and the QR
   parser, all unit-tested, so the client is ready before the server exists.

## Why a new contract is needed

As of 2026-12-05 SPQR Bridge (`main`) is a **stdio-only MCP server** with five job tools
(`list_agents`, `start_task`, `get_task`, `cancel_task`, `doctor`). Its `docs/SECURITY.md` says:
"No HTTP listener, no network exposure, no auth layer." It has no chat messages, no author
attribution, no typing events and no handoffs, and its recursion guard refuses delegation from a
child agent. The bridge README's **v2** plan (one daemon, tailnet-only HTTP, a token per
principal, audited jobs) is the foundation this spec builds on.

> PRODUCT.md mentions a local `http/` worktree of the bridge that is not on GitHub. If it exists,
> compare it with this spec before WO-10 and record differences in `decisions.md` (D-11).

---

# Part A — `phone/v1` specification

## A1. Transport and security

| Item | Rule |
|---|---|
| Network | The bridge listens on the computer's **Tailscale** address (config `[phone] listen = "100.x.y.z:8787"`). Binding to `0.0.0.0` or a non-tailnet address is refused unless `allow_non_tailnet = true`. Never exposed to the public internet. |
| TLS | HTTPS / WSS only. At first start the bridge creates a self-signed **ECDSA P-256** certificate and key in `<state_dir>/phone/` (files `0600`). It is reused until the operator rotates it (`spqr-bridge phone rotate-cert`, which revokes all devices). |
| Bridge identity | `fingerprint = base64url_nopad(SHA-256(SubjectPublicKeyInfo DER))`. The QR code carries it. The phone **pins** it: a connection whose server key doesn't match is rejected, before any request is sent. No CA, no hostname check (the pin is the identity). |
| Auth | After pairing, every request has `Authorization: Bearer <token>`. Token = 32 random bytes, base64url. The bridge stores only `SHA-256(token)`. Each paired phone is a **principal** named `phone:<device_id>`. |
| Revocation | `spqr-bridge phone devices` lists devices; `spqr-bridge phone revoke <device_id>` revokes. A revoked token gets `401` / WebSocket close `4401`; the phone shows "This phone was unpaired" and goes to Pairing. |
| Limits | 30 requests / 10 s per device → `429` with `Retry-After`. Message text ≤ 8,000 chars. Attachment ≤ 10 MB. One live WebSocket per device (a new one closes the old with `4409`). |
| Logging | The bridge never logs tokens, pairing codes or message text. Audit log lines: time, principal, endpoint, ids, outcome (matches bridge v2 "jobs are owned and audited"). |

## A2. Pairing

**On the computer**, the operator runs `spqr-bridge phone pair` (or SPQR Desktop calls the same
local admin socket). It prints a QR code in the terminal, saves `<state_dir>/phone/pair.png`, and
shows the bridge name, the short fingerprint and the manual code. The code:
- 10 characters of Crockford base32 (no I, L, O, U), shown as `XXXXX-XXXXX`;
- valid for **120 s**, **single use**, invalidated on use or expiry;
- 5 failed `/pair` attempts within 60 s (any code) lock pairing for 5 minutes.

**QR payload** (a URI, UTF-8, percent-encoded values):
```
spqr://pair?v=1&h=100.101.102.103:8787&n=Jimmy%27s%20desktop&fp=<fingerprint>&c=ABCDE-FGHJK
```
| Param | Meaning |
|---|---|
| `v` | payload version, `1` |
| `h` | `host:port` of the phone door (IP or MagicDNS name) |
| `n` | bridge display name |
| `fp` | certificate fingerprint (A1) |
| `c` | pairing code |

**Manual entry** (fallback): the user types host and code. The phone then calls `/hello`
**without** a pin (trust on first use), shows the fingerprint's first 8 characters as `ABCD-EFGH`
and asks: "Does your computer show ABCD-EFGH?" Only "Yes, pair" continues, and the fingerprint is
pinned from then on.

**Sequence**
1. `GET /phone/v1/hello` (no auth, pinned) → `200`
   ```json
   {"bridge_id":"br_7f3a…","bridge_name":"Jimmy's desktop","protocols":["phone/v1"],"fingerprint":"…"}
   ```
   The phone checks `fingerprint` equals the pinned one and `phone/v1` is listed.
2. Phone shows **"Pair with Jimmy's desktop?"** with Confirm / Cancel (PRODUCT.md).
3. `POST /phone/v1/pair`
   ```json
   {"code":"ABCDE-FGHJK","device_name":"Pixel 9","device_model":"Google Pixel 9","app_version":"1.0"}
   ```
   → `201`
   ```json
   {"device_id":"dev_91c2…","token":"…","bridge_id":"br_7f3a…","bridge_name":"Jimmy's desktop"}
   ```
   Errors: `400 invalid_code`, `410 code_expired`, `423 pairing_locked`.

## A3. REST endpoints (all require Bearer auth)

| Method & path | Request | Response |
|---|---|---|
| `GET /phone/v1/me` | — | `{"device_id","device_name","bridge_id","bridge_name","paired_at"}` |
| `DELETE /phone/v1/me` | — | `204`; token revoked (phone-initiated unpair) |
| `GET /phone/v1/agents` | — | `{"agents":[Agent…]}` |
| `GET /phone/v1/presets` | — | `{"presets":[Preset…]}` |
| `GET /phone/v1/events?after=<seq>&limit=<1..500>` | — | `{"events":[Event…],"has_more":bool}` oldest first |
| `POST /phone/v1/messages` | `{"client_msg_id":uuid,"author_name":"Jimmy","text":"…","reply_to_id":null,"mentions":["claude"],"attachment_ids":[]}` | `201 {"message":Message}` |
| `POST /phone/v1/attachments` | `multipart/form-data`, part `file` (with filename + content type) | `201 {"attachment":Attachment}` |
| `GET /phone/v1/attachments/{id}` | — | file bytes, `Content-Type`, `Content-Disposition` |
| `POST /phone/v1/tasks` | `{"client_task_id":uuid,"author_name":"Jimmy","general":"claude","legionaries":["codex"],"preset_id":"review","personality":"off"}` | `201 {"task":Task}` |
| `POST /phone/v1/tasks/{id}/cancel` | — | `200 {"task":Task}` |

**Idempotency**: `client_msg_id` / `client_task_id` are idempotency keys (maps to the bridge's
existing `idempotency_key`). Same key + same body → the original response. Same key + different
body → `409 idempotency_conflict`.

**Errors** (every non-2xx): `{"error":{"code":"unknown_agent","message":"human-readable"}}`.
Codes reuse the bridge's prefixes: `unauthorized`, `forbidden`, `not_found`, `invalid_request`,
`unknown_agent`, `agent_disabled`, `binary_missing`, `queue_full`, `idempotency_conflict`,
`payload_too_large`, `unsupported_media_type`, `rate_limited`, `internal`.

## A4. Live stream

`GET wss://<h>/phone/v1/stream?after=<seq>` with Bearer auth (header on the upgrade request).
- On open, the server first sends every event with `seq > after` (backfill), then live events.
- Each frame is one Event (A5) as a JSON text frame.
- The server sends a WebSocket **ping every 25 s**; the client closes and reconnects if no frame
  or pong arrives for 60 s.
- Close codes: `4401` unauthorized/revoked, `4409` replaced by a newer stream, `4429` rate
  limited, `4500` internal error. Normal close `1000`.

## A5. Objects

```jsonc
// Agent
{"id":"claude","display_name":"Claude","icon":"asterisk","status":"idle|working|offline","current_task_id":null,"enabled":true}

// Preset
{"id":"review","label":"Review","access":"read_only|write"}

// Author
{"kind":"owner","name":"Jimmy","device_id":"dev_91c2…"}   // a human, via a paired phone
{"kind":"agent","agent_id":"codex"}
{"kind":"bridge"}                                            // system notices

// Attachment
{"id":"att_…","file_name":"notes.pdf","mime_type":"application/pdf","size_bytes":120332}

// Message
{"id":"msg_…","client_msg_id":"…|null","author":Author,"text":"…","reply_to_id":null,
 "mentions":["claude"],"attachments":[Attachment],"created_at":"2026-12-05T22:41:40.123Z"}

// Task
{"id":"t_…","number":12,"general":"claude","legionaries":["codex"],"preset_id":"review",
 "preset_label":"Review","personality":"off|cicero|agrippa",
 "state":"queued|running|succeeded|failed|cancelled|timed_out|interrupted","parent_task_id":null}

// Event envelope
{"seq":123,"type":"<type>","at":"2026-12-05T22:41:40.123Z","data":{…}}
```

| `type` | `data` | Emitted when (provable signal only, per the bridge's "provable-state law") |
|---|---|---|
| `message.created` | `{"message":Message}` | A message is accepted from a phone, or an agent job finishes with a reply |
| `agent.typing` | `{"agent_id":"claude","typing":true}` | `true` when a job for that agent enters `running`; `false` when it ends. "Typing" means "working on a reply". |
| `agent.status` | `{"agent_id","status","current_task_id"}` | Agent status changes |
| `task.created` | `{"task":Task,"assigned_by":Author}` | A task (or child task) is created |
| `task.status` | `{"task_id","state","detail"}` | Task state changes; `detail` = error code or ≤ 200-char result summary |
| `task.handoff` | `{"task_id","child_task_id","from","to","summary"}` | A General (or chat agent) hands work to another agent (A6) |

`seq` is a single, gap-free, strictly increasing integer per bridge. **Clients must ignore unknown
event types and unknown fields** (forward compatibility). New fields may be added within `v1`;
removals or meaning changes require `phone/v2`.

## A6. How the bridge turns chat into jobs (server behaviour)

- **Chat message** with mentions → one `start_task` per mentioned agent; without mentions → the
  `[phone] default_agent` (D-02). Prompt = D-04 context (last 20 messages as `Author: text`) +
  the new message + the Library staple the bridge already stamps on every brief.
  Access: `read_only`. Workspace: `[phone] workspace` (must be inside `allowed_roots`).
  When the job succeeds, its `result_text` becomes a `message.created` authored by that agent.
  When it fails, a `bridge`-authored message says "Claude couldn't reply: <error code>".
- **Task** → a job for the General with the preset prompt + "You are the General…" text + the
  personality line (D-05, D-06). Access = the preset's `access`, capped by the agent's
  `allow_write` (if capped, the bridge adds a `bridge` message "Ran read-only: write not allowed for Claude").
- **Handoffs (bridge-mediated, no recursion)**: an agent may end its reply with one or more blocks:
  ```
  <<HANDOFF to="codex">>
  One-paragraph brief for Codex.
  <<END HANDOFF>>
  ```
  The bridge strips the blocks from the visible reply, and for each block whose `to` is an
  enabled agent (and, for tasks, one of the selected Legionaries) starts a **child task** with
  the brief, emits `task.created` (parent set) and `task.handoff`. Limits: ≤ 5 handoffs per
  job, depth ≤ 2, total ≤ 10 child tasks per root task. When all children of a task finish, the
  bridge starts one follow-up job for the General with the children's results so it can report
  back; that reply is a normal `message.created`. This keeps the existing recursion guard intact
  (children never call the bridge themselves).

---

# Part B — Android work order

## Goal
Encode Part A as golden fixtures, Kotlin DTOs and mappers, with tests, so WO-11 only has to do
networking.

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
4. **Mappers** `bridge/http/Mappers.kt`: DTO → model (WO-03 types). Author `owner` whose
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

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*ContractFixturesTest" --tests "*MappersTest" --tests "*PairingUriTest"
(cd contract/phone-v1 && sha256sum -c SHA256SUMS)
./gradlew :app:assembleDebug :app:lintDebug
```

## Definition of done
- [ ] Every object, request, response and event in Part A has a fixture file.
- [ ] DTOs + mappers + parser exist and all tests pass.
- [ ] No networking code yet (that is WO-11).
