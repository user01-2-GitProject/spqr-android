# Stage 10 reference — Bridge "phone door" server

Details for `stages/10-bridge-phone-door/CONTEXT.md`. Section names here are what the stage contract's Process steps point to.

## Design constraints

- **Separate process, separate state.** New console script `spqr-bridge-phone`
  (`spqr_bridge.phone.server:main`). It takes the same `--config` TOML. It uses
  `[phone] state_dir` (must differ from `[server] state_dir`, because one live process may own a
  state dir; the existing flock enforces it). Merging into the v2 single daemon is later work.
- **No new execution paths.** Every agent run goes through `Supervisor.start(...)` with the
  same validation. The phone can never choose binaries, argv, env, model or workspace.
- **Dependencies** (pin exact versions like the existing `pyproject.toml`): `starlette` and
  `uvicorn` (already in `uv.lock` via `mcp`; declare them directly), `websockets` (uvicorn WS
  support), `cryptography` (already locked; cert generation), `segno` (QR rendering, pure
  Python). Nothing else.
- **Linux only**, like the rest of the bridge.

## Config additions (`config.py`, strict pydantic like the rest)

```toml
[phone]
enabled = false                       # must be true to start spqr-bridge-phone
listen = "100.101.102.103:8787"       # Tailscale IP:port
allow_non_tailnet = false             # true allows binding outside 100.64.0.0/10 / fd7a:115c:a1e0::/48
state_dir = "/ABSOLUTE/PATH/TO/SPQR/.state-phone"
bridge_name = "My computer"
default_agent = "claude"              # D-02
workspace = "/ABSOLUTE/PATH/TO/SPQR/worker"   # must be inside server.allowed_roots
context_messages = 20                 # D-04
inbox_dir = "/ABSOLUTE/PATH/TO/SPQR/worker/.spqr-inbox"   # where attachments are copied for agents
max_attachment_bytes = 10485760

[[phone.presets]]
id = "review"; label = "Review"; access = "read_only"
prompt = "Review the work in the current workspace. …"   # D-05 text
# … the other four D-05 presets
```
Validation: `listen` host must be in the Tailscale ranges unless `allow_non_tailnet`;
`workspace` and `inbox_dir` inside `allowed_roots`; `default_agent` must exist; preset ids unique.
Add the block (disabled) to `config/bridge.example.toml`.

## Modules to add (`src/spqr_bridge/phone/`)

| Module | Responsibility |
|---|---|
| `tls.py` | Create/load ECDSA P-256 self-signed cert + key in `<phone.state_dir>/tls/` (0600); compute SPKI fingerprint (base64url SHA-256, no padding). |
| `pairing.py` | Pairing codes (Crockford base32, 10 chars, 120 s TTL, single use, lockout after 5 failures / 60 s for 5 min); QR URI builder; `segno` terminal + PNG output. |
| `devices.py` | SQLite table `devices(device_id, name, model, token_sha256, paired_at, revoked_at, last_seen_at)`. Token compare with `hmac.compare_digest`. |
| `chat.py` | SQLite tables `events(seq INTEGER PRIMARY KEY AUTOINCREMENT, type, at, data_json)`, `messages`, `tasks`, `attachments`, `idempotency(key, request_hash, response_json)`. Appending an event and its row happens in one transaction. |
| `orchestrator.py` | Contract A6: turns messages/tasks into `Supervisor.start` calls, watches jobs (`Supervisor.wait` loop), emits `agent.typing`, `agent.status`, `task.status`, `message.created`; parses `<<HANDOFF to="…">> … <<END HANDOFF>>` blocks and starts child tasks within the limits (≤ 5 per job, depth ≤ 2, ≤ 10 per root). |
| `api.py` | Starlette routes for every endpoint in A2–A4; Bearer auth middleware; rate limiter (token bucket, 30 / 10 s per device); error envelope; request size limits. |
| `stream.py` | WebSocket: backfill `seq > after`, then live fan-out from an `asyncio` broadcast; ping 25 s; close codes 4401/4409/4429/4500; one stream per device. |
| `admin.py` | Unix socket `<phone.state_dir>/admin.sock` (0600) used by the CLI subcommands below. |
| `server.py` | `main()`: load config, refuse unless `phone.enabled`, open stores, start uvicorn with the TLS cert on `listen`. Graceful shutdown reaps jobs through the existing `Supervisor.shutdown()`. |

CLI (`spqr-bridge-phone <subcommand>`): `serve` (default), `pair` (prints QR + code + short
fingerprint), `devices`, `revoke <device_id>`, `rotate-cert` (asks for `--yes`; revokes all devices).

## Security checklist (each item needs a test)
- [ ] Tokens and pairing codes never appear in logs, errors, audit lines or `stderr_tail`.
- [ ] Only `SHA-256(token)` is stored.
- [ ] Every endpoint except `/hello` and `/pair` returns `401` without a valid token; revoked tokens get `401`.
- [ ] A code works once; expired codes return `410`; lockout returns `423`.
- [ ] Binding outside Tailscale ranges is refused unless `allow_non_tailnet = true`.
- [ ] Attachments: size limit enforced while streaming (not after buffering), MIME allowlist from D-07, file names sanitised (no path separators, max 128 chars), stored 0600 under `inbox_dir/<attachment_id>/`.
- [ ] Message text is passed to agents only via the existing stdin path (never argv).
- [ ] Handoff parsing ignores blocks naming disabled/unknown agents and never exceeds limits.
- [ ] Audit line per request: time, principal, method+path template, ids, status — no bodies.

## Tests (`tests/phone/`, using the existing `tests/fixtures/fake_agent.py`; no model calls)
- `test_contract_fixtures.py`: copy `spqr-android/contract/phone-v1/*.json` (+ `SHA256SUMS`) into `tests/contract/phone-v1/`; assert each response the server produces for the matching scenario has the same keys and value types as the fixture, and every request fixture is accepted.
- `test_pairing.py`, `test_auth.py`, `test_rate_limit.py`, `test_attachments.py`, `test_stream.py` (backfill then live; ping; 4409 on second stream; 4401 after revoke).
- `test_orchestrator.py`: message → job → `agent.typing` true/false → `message.created`; failure → bridge message; task with preset access capped by `allow_write`; handoff blocks → child tasks + `task.handoff` + follow-up General job; limits enforced.
- Use Starlette's `TestClient` (HTTP + WebSocket) with TLS off in tests only via a test-only flag that `main()` cannot set.

## Docs to update in SPQR-bridge
- `README.md`: a "Phone door" section (what it is, how to enable, pair, revoke).
- `docs/SECURITY.md`: replace "No HTTP listener…" with the phone door's actual boundaries
  (tailnet-only, pinned TLS, per-device tokens, what is logged).
