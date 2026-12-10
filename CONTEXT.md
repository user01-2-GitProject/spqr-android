# Routing (Layer 1: where do I go?)

## Pick the next stage

1. In the table below, take the **first** row whose Status is `TODO`, whose **Repo** is the
   repository you are in, and whose **Depends on** rows are all `DONE`.
2. Open that stage's `CONTEXT.md` and do exactly what it says. Load only its Inputs.
3. Finish by writing the stage's `output/report.md` and setting its Status here.

If the user named a stage ("do stage 05"), do that one and list missing dependencies in the report.
If every eligible row is `REVIEW` or `BLOCKED`, stop and say which rows wait on the owner.

## Status

| Stage | Repo | Depends on | Size | Status |
|---|---|---|---|---|
| [01-starter-cleanup](stages/01-starter-cleanup/CONTEXT.md) | spqr-android | — | S | DONE |
| [02-ci](stages/02-ci/CONTEXT.md) | spqr-android | 01 | S | DONE |
| [03-domain-and-fixtures](stages/03-domain-and-fixtures/CONTEXT.md) | spqr-android | 01 | M | DONE |
| [04-preferences-and-theme](stages/04-preferences-and-theme/CONTEXT.md) | spqr-android | 01 | M | REVIEW |
| [05-group-chat-screen](stages/05-group-chat-screen/CONTEXT.md) | spqr-android | 03, 04 | L | REVIEW |
| [06-composer-menu](stages/06-composer-menu/CONTEXT.md) | spqr-android | 05 | M | REVIEW |
| [07-task-picker](stages/07-task-picker/CONTEXT.md) | spqr-android | 05 | M | REVIEW |
| [08-welcome-and-roman-intro](stages/08-welcome-and-roman-intro/CONTEXT.md) | spqr-android | 04, 05 | M | TODO |
| [09-bridge-contract](stages/09-bridge-contract/CONTEXT.md) | spqr-android | 03 | M | REVIEW |
| [10-bridge-phone-door](stages/10-bridge-phone-door/CONTEXT.md) | **SPQR-bridge** | 09 | L | TODO |
| [11-pairing-and-real-client](stages/11-pairing-and-real-client/CONTEXT.md) | spqr-android | 09 | L | TODO |
| [12-connection-resilience](stages/12-connection-resilience/CONTEXT.md) | spqr-android | 11 | M | TODO |
| [13-settings-profile-export](stages/13-settings-profile-export/CONTEXT.md) | spqr-android | 04, 05 | M | TODO |
| [14-accessibility-and-release](stages/14-accessibility-and-release/CONTEXT.md) | spqr-android | 05–13 | M | TODO |

**Status values:** `TODO` · `DONE` · `REVIEW` (checkpoint: waiting for the owner to look, then
they set `DONE`) · `BLOCKED: <one-line reason>`. Size: S under half a day, M about a day, L two to
four days of agent work.

## Shared layers

- `_config/conventions.md`: code, test and PR rules (every stage loads it).
- `_config/decisions.md`: open product questions with defaults.
- `_config/report-template.md`: the format of every `output/report.md`.
- `shared/phone-v1/spec.md`: the phone ⇄ bridge API (stages 03, 09–12 load parts of it).
