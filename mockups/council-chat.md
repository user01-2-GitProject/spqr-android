# SPQR council chat · UI exploration

Open [council-chat.html](council-chat.html) from a local checkout (download the raw HTML for a quick offline preview; it falls back to Georgia if the bundled Cinzel is not alongside it). This is a sidecar to the [Regular chat reference](regular-chat.html), not a replacement for the native Stage 05 implementation.

**One conversation, two presentations.** Regular keeps the marks quiet. Roman uses oxblood, warm lettering, small bust silhouettes, and a spear on the tool rail. Both preserve the same agent order, the same ordinary action labels, and the same layout for typing, handoffs, and replies. Cinzel is reserved for the wordmark and watermark; it does not become the chat font.

**Try it:** Toggle Roman, scroll the seven-agent roster, pick a General and a Legionary from **Task**, and send a sample message or quick emoji. Nothing connects or leaves the browser. The busts are prototypes, not final portraits. The picker exposes role text for this test so the selection can be confirmed without relying on color.

**Next visual decision:** At 360 dp, see if the active agent is easy to find, the handoff reads as an event (not a new message), and the spear stays decorative. Replace the silhouettes with finished portrait art only after the small-size hierarchy works. The Android theme approval and release state are unchanged.

## Native Stage 05 handoff (proposed, not approved)

- **Source of truth:** Stage 05's Compose layout, spacing, touch targets, and behavior come from its [locked reference](../stages/05-group-chat-screen/references/spec.md). This mockup adds a proposed Roman treatment, not new scope. Stage 04 phone approval still gates starting Stage 05.
- **Carry over in both modes:** the same horizontal seven-agent roster, tool positions, author names, and timeline order. Render a handoff as a separate inset event naming both agents (for example “Codex handed the phone checklist to Claude”). It must not look like a third person's chat bubble. Keep the native keyboard and ensure it never covers the composer.
- **Proposed Roman-only layer:** carved or silhouette portraits inside the same-sized roster tiles, a faint Cinzel imprint, the spear replacing the divider, and Roman task numerals. Use the Stage 04 palette, not the prototype's incidental HTML colors. Keep system sans for names, status, and messages. Keep generic icons as the Regular baseline and as a fallback when portrait art is unavailable.
- **Motion and status:** read the agent's actual typing/working state. Show “Claude is typing” in text and announce state to TalkBack. Treat glow, ornaments, and watermark as decorative. In reduced motion use a static selected or active treatment; don't add a startup animation in Stage 05.
- **Acceptance comparison:** capture Regular and Roman at 360 dp with seven agents. Check at 200% font size and with the keyboard open. Profile switching and reachability of the seventh tile must not change the scroll position of the conversation. Confirm that the active agent, sender, and recipient are identifiable without color and that the timeline still has a clearly labeled “Sample data” state.
- **Owner decision:** confirm whether Roman should ship with busts or keep the plain portraits for the first native pass. Neither choice changes Stage 09, and the browser task picker is design reference for later stages only.
