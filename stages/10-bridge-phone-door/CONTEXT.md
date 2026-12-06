# Stage 10 — Bridge "phone door" server

**Repo: `SPQR-bridge`** (https://github.com/user01-2-GitProject/SPQR-bridge), not this repo.

Add a long-running HTTPS + WebSocket server that implements `phone/v1` exactly as specified in
`spqr-android/shared/phone-v1/spec.md`, reusing the bridge's existing
`Supervisor`, `Store`, adapters and policy. The existing stdio MCP server must keep working
unchanged.

## Inputs

| Load | Scope | Why |
|---|---|---|
| `_config/conventions.md` | whole file | code, test and PR rules |
| `stages/10-bridge-phone-door/references/spec.md` | whole file | exact steps, numbers and tests |
| `_config/decisions.md` | rows D-02, D-04, D-05, D-07 | defaults for open questions |
| `shared/phone-v1/spec.md` | whole file | the contract to implement |
| SPQR-bridge `README.md`, `PLAN.md`, `docs/SECURITY.md` | whole files | rules the server must keep |
| `output/report.md` of each stage this depends on | § Assumptions | inherit earlier assumptions |

## Process

1. Do `references/spec.md` § Design constraints.
2. Do `references/spec.md` § Config additions (`config.py`, strict pydantic like the rest).
3. Do `references/spec.md` § Modules to add (`src/spqr_bridge/phone/`).
4. Do `references/spec.md` § Security checklist (each item needs a test).
5. Write the tests in `references/spec.md` § Tests (`tests/phone/`, using the existing `tests/fixtures/fake_agent.py`; no model calls).
6. Do `references/spec.md` § Docs to update in SPQR-bridge.
7. Run the Audit below, then write the Outputs.

## Outputs

| Artifact | Location | Format |
|---|---|---|
| Code and tests | SPQR-bridge repo (`src/spqr_bridge/phone/`, `tests/phone/`) | per `_config/conventions.md` |
| Stage report | `stages/10-bridge-phone-door/output/report.md` | `_config/report-template.md` |
| Status row | root `CONTEXT.md` | `DONE`, or `BLOCKED: reason` |

## Audit

**Acceptance checks (run in SPQR-bridge)**

```sh
uv sync
uv run pytest                                   # whole suite, old tests must still pass
uv run pytest tests/phone -q
(cd tests/contract/phone-v1 && sha256sum -c SHA256SUMS)
uv run spqr-bridge-phone --config config/bridge.example.toml serve  # must refuse: phone.enabled=false
```
Manual smoke on the owner's computer (list in the PR as **Needs an operator check**): enable
`[phone]`, run `serve`, run `pair`, `curl --insecure https://<listen>/phone/v1/hello` returns the
bridge name and fingerprint.

**Definition of done**

- [ ] All of the phone/v1 spec is served, verified by the vendored fixtures.
- [ ] Security checklist items each have a passing test.
- [ ] Existing stdio MCP server and its tests unchanged and green.
