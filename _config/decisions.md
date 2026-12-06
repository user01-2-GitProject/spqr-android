# Decisions

`PRODUCT.md` leaves some questions open. So nobody stalls, each one has a **default** that agents
use until the owner changes it. When the owner decides, edit the row: set **Status** to
`DECIDED` and replace the default. Agents: never block on an `OPEN` row; use its default.

| ID | Question | Default (use this) | Status |
|---|---|---|---|
| D-01 | Final Android `applicationId` and base package (permanent once on Google Play; Play rejects `com.example.*`) | `io.github.user012gitproject.spqr` | OPEN, owner should confirm before the first Play upload |
| D-02 | Who answers a message that names no agent? | The bridge's configured `default_agent` (bridge config `[phone] default_agent`, default `claude`). A message that @mentions agents goes only to those agents. | OPEN |
| D-03 | What does tapping a header portrait do? | Opens an **Agent sheet**: name, status text, current task, and a "Message <name>" button that pre-fills `@Name ` in the composer. | OPEN |
| D-04 | What context do agents receive with a chat message? | The last **20** messages of the timeline as plain text (`Author: text` per line), plus the new message. Bridge-side; see stage 10. | OPEN |
| D-05 | Task preset prompts | See the table below. | OPEN |
| D-06 | Where does the personality picker (Off / Cicero / Agrippa) live? | A row of three chips at the bottom of the Task sheet, above **Assign**. Default **Off**. Visible in both modes. | OPEN |
| D-07 | Accepted attachments | Images (`image/*`) and documents (`text/*`, `application/pdf`, `application/json`), max **10 MB** each, max 4 per message. Use the system Photo Picker for images and `ACTION_OPEN_DOCUMENT` for files. | OPEN |
| D-08 | Export format | A single **Markdown** transcript (`spqr-chat-YYYY-MM-DD.md`): one line per message, `**Author** (HH:mm): text`, task events as `> ` lines. Attachments are **not** included; their file names are listed. Shared with the Android share sheet. A confirmation sheet shows the format and "Attachments not included" before sharing. | OPEN |
| D-09 | How far does Roman styling go beyond the welcome screen? | Roman mode changes: palette, Cinzel for the wordmark and the decorative watermark only, the spear rail line, and Roman numerals for task numbers in timeline events (e.g. "Task XII"). Chat text, buttons and settings always use the system sans-serif. | OPEN |
| D-10 | Cinzel weight and Roman palette | Cinzel **SemiBold (600)** from Google Fonts (SIL Open Font License 1.1; bundle `OFL.txt`). Roman palette in stage 04. | OPEN, owner reviews on a phone |
| D-11 | Network transport between phone and bridge | HTTPS + WebSocket over the owner's **Tailscale** tailnet, TLS certificate **pinned** from the QR code. Spec: `shared/phone-v1/spec.md`. | OPEN |
| D-12 | Push notifications | Out of scope (PRODUCT.md). While the app is open the WebSocket delivers events. Revisit after stage 12. | DECIDED (out of scope) |

## D-05 task presets (default)

| id | Label on button | Prompt sent to the General |
|---|---|---|
| `review` | Review | Review the work in the current workspace. List the top problems with file and line, most important first, and say what you would change. |
| `fix` | Fix a bug | Find the cause of the problem described in the chat, fix it with the smallest change, and show how you verified the fix. |
| `plan` | Plan | Turn the request in the chat into a short, ordered plan with concrete steps, owners from the selected agents, and blockers. Do not change files. |
| `summarize` | Summarize | Summarize the conversation and any task results so far in five bullet points or fewer. |
| `test` | Write tests | Add tests for the code discussed in the chat. Run them and report which pass. |

The General receives the preset prompt plus: "You are the General. You may hand parts of this
task to these Legionaries: <names>. Report back here when done." Personality text (D-06) is
appended when not Off:

- Cicero: "Be a sharp, fair critic. State the strongest objection, then give a clear recommendation."
- Agrippa: "Be practical and concise. Turn the request into concrete steps and call out blockers early."
