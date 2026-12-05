# SPQR Android — build plan

This folder turns `PRODUCT.md` into work orders that any coding agent can pick up cold.
Agents: start with [`/AGENTS.md`](../../AGENTS.md), then [`00-conventions.md`](00-conventions.md).

## How to pick the next order

Take the **first** row below whose Status is `TODO`, whose **Repo** matches the repository you
are working in, and whose **Depends on** rows are all `DONE`. Work orders whose repo is
`SPQR-bridge` are done from a checkout of that repository, not this one.

## Status

| WO | Title | Repo | Depends on | Size | Status |
|---|---|---|---|---|---|
| 01 | [Starter cleanup and safety fixes](01-starter-cleanup.md) | spqr-android | none | S | TODO |
| 02 | [CI, lint and screenshot-test setup](02-ci.md) | spqr-android | 01 | S | TODO |
| 03 | [Domain model, BridgeClient and fixture bridge](03-domain-and-fixtures.md) | spqr-android | 01 | M | TODO |
| 04 | [Preferences, themes and reduced motion](04-preferences-and-theme.md) | spqr-android | 01 | M | TODO |
| 05 | [Group Chat screen](05-group-chat-screen.md) | spqr-android | 03, 04 | L | TODO |
| 06 | [Composer + menu, attachments, quick emoji](06-composer-menu.md) | spqr-android | 05 | M | TODO |
| 07 | [Task assignment picker](07-task-picker.md) | spqr-android | 05 | M | TODO |
| 08 | [Welcome screen and Roman intro](08-welcome-and-roman-intro.md) | spqr-android | 04, 05 | M | TODO |
| 09 | [Bridge phone contract: spec, models, golden fixtures](09-bridge-contract.md) | spqr-android | 03 | M | TODO |
| 10 | [Bridge "phone door" server](10-bridge-phone-door.md) | **SPQR-bridge** | 09 | L | TODO |
| 11 | [QR pairing, credential storage, real bridge client](11-pairing-and-real-client.md) | spqr-android | 09 | L | TODO |
| 12 | [Connection resilience](12-connection-resilience.md) | spqr-android | 11 | M | TODO |
| 13 | [Settings, Profile, Export](13-settings-profile-export.md) | spqr-android | 05, 04 | M | TODO |
| 14 | [Accessibility pass and release readiness](14-accessibility-and-release.md) | spqr-android | 05–13 | M | TODO |

Size: S ≈ under half a day, M ≈ one day, L ≈ two to four days of agent work.

## What "done" means for every order

1. Every command under the order's **Acceptance checks** passes, and the output is pasted in the PR.
2. Everything in the order's **Definition of done** list is true.
3. No new lint errors (`./gradlew :app:lintDebug`).
4. The status row above says `DONE` in the same PR.
5. Anything not verifiable without a phone (TalkBack, camera, real bridge) is listed in the PR
   under **Needs a phone check**, rather than claimed as done.

## The finished app, in one paragraph

On first launch the owner sees two SPQR wordmarks and a Roman mode switch, taps **Connect to
Bridge**, scans the QR code their computer shows, confirms the bridge name, and lands in Group
Chat. The header shows agent portraits that glow while each agent works. The owner types
messages, @mentions agents, assigns tasks by picking a General and Legionaries with a preset, and
watches replies, task status and agent-to-agent handoffs arrive in one timeline. A left rail
holds Task, Export, Settings and Profile. Roman mode changes the look, never the meaning of
controls. Credentials stay in Keystore-backed storage and never leave the phone.

## Other documents

- [`decisions.md`](decisions.md): open product questions and the defaults to use.
- [`09-bridge-contract.md`](09-bridge-contract.md): the HTTP/WebSocket API between phone and bridge.
- [`/PRODUCT.md`](../../PRODUCT.md): the product brief (source of truth for intent).
- [`/mockups/regular-chat.html`](../../mockups/regular-chat.html): layout reference.
