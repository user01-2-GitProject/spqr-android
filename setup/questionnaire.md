# Owner questionnaire (one-time setup)

Answer these once. For each answer, edit the matching row in `_config/decisions.md`: replace
the default and set Status to `DECIDED`. Until then agents use the defaults, so nothing waits on
this file. Questions are ordered by how hard the answer is to undo.

1. **D-01 App ID.** What permanent Android application ID should SPQR use? It can't change after
   the first Google Play upload. (Default `io.github.user012gitproject.spqr`.)
2. **D-11 Phone ⇄ bridge connection.** Is HTTPS + WebSocket over Tailscale with a pinned
   certificate OK? Read `shared/phone-v1/spec.md` before answering. Does the local `http/`
   worktree of the bridge already do any of this?
3. **D-02 Unaddressed messages.** When you message the group without @mentioning anyone, which
   agent answers? (Default: the bridge's `default_agent`, `claude`.)
4. **D-04 Agent context.** How many recent messages should an agent see with each message?
   (Default 20.)
5. **D-05 Task presets.** Keep, rename, add or drop any of: Review, Fix a bug, Plan, Summarize,
   Write tests?
6. **D-06 Personality picker.** Is a chip row at the bottom of the Task sheet the right place for
   Off / Cicero / Agrippa?
7. **D-03 Portrait tap.** Should tapping a header portrait open an agent sheet with "Message
   <name>"?
8. **D-07 Attachments.** Images, text, PDF and JSON up to 10 MB, 4 per message. Right?
9. **D-08 Export.** A Markdown transcript without attachments. Right?
10. **D-09 Roman reach.** Roman mode changes palette, wordmark, watermark, rail spear and task
    numerals only. Anything more or less?
11. **D-10 Cinzel and palette.** After stage 04, look at the screenshots: weight and colours OK?
