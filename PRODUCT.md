# SPQR Android — implementation handoff

Build a lightweight Android client for SPQR Bridge. Bring the agents already running on a computer into one group chat. The Android app uses Kotlin and Jetpack Compose. The Python bridge and agent CLIs stay on the computer. Use **SPQR** in the UI. The generated starter still uses the working name SPQR Relay.

Start from the existing Google Empty Activity project in this directory. Use the [latest chat mockup](mockups/regular-chat.html) as a layout reference and build it with native Compose components. The sample names, icons, and messages illustrate the layout. Use fixture data for the first UI pass and label it as such until the bridge is connected.

## Language stack

- **Android client:** Kotlin, Jetpack Compose, Material 3, and Gradle with Kotlin DSL. The starter compiles and targets Android API 36 and supports API 24 and up.
- **Host:** Existing Python SPQR Bridge and installed agent CLIs. Reuse the bridge's supported protocol. Verify the pairing and chat contracts before adding server work.
- **Platform UI:** Use the user's installed Android keyboard, including its language switching and dictation. Use native file and photo pickers and the Android share sheet for export.
- **Mockup:** HTML/CSS is a visual reference. Ship the UI in Compose.

## Roman mode

Roman mode is optional and off by default. The regular app is a plain Android utility. Roman mode opts into the SPQR display font, palette, decorative Roman numerals, the animated intro, and optional Roman personality presets.

Use **Cinzel** for the Roman SPQR wordmark, intro lettering, and occasional decorative headings. It is the display font specified by SPQR Desktop. Use the **Android system sans-serif** for the regular wordmark, chat, buttons, forms, and settings in both modes. Verify the selected Cinzel font file and its redistribution license before bundling it.

The toggle changes presentation. Choosing a personality adds a short prompt to the current task. Agent identity, permissions, and the meaning of controls stay consistent across modes.

- **Cicero** — Be a sharp, fair critic. State the strongest objection, then give a clear recommendation.
- **Agrippa** — Be practical and concise. Turn the request into concrete steps and call out blockers early.

Personality defaults to **Off**, including in Roman mode. Show the actual agent name wherever a personality is selected.

## Welcome and animation

1. Show two **SPQR** wordmarks side by side. Regular uses the Android system font. Roman uses the SPQR display font. The selected wordmark is illuminated and the other is ghosted but legible.
2. Center a single **Roman mode** switch beneath them. Put **Connect to Bridge** below the switch. Toggling previews the chosen treatment and leaves the button in place.
3. On **Connect to Bridge**, Regular opens pairing immediately. Roman plays the figures moving and fading out with the letters as pairing comes into view. Aim for **1.8–2.0 seconds**, with **1.9 seconds** as the starting point. Trim the opening and tail of the desktop treatment for mobile. Keep the desktop intro as it is.
4. Remember the mode. Routine launches skip the welcome animation. Deliberately enabling Roman mode again in Settings replays it. Reduced motion uses an instant transition.

Keep controls and results in readable type. Use plain action labels, large touch targets, and text status labels. The switch must announce its state with TalkBack and remain usable with large text. Check the SPQR font license and palette contrast before shipping.

## Connect to Bridge

**Scan QR code** is the primary pairing action. The computer displays the QR. After scanning, the app shows the bridge name and asks the user to confirm. A successful connection opens Group Chat. **Enter code manually** is the fallback. The same scanner should open from **Settings → Bridge connection → Pair another bridge**.

Use a short-lived, single-use pairing credential. Inspect [SPQR Bridge](https://github.com/user01-2-GitProject/SPQR-bridge) and its HTTP-door worktree (the sibling `http/` checkout in the local SPQR workspace). Confirm whether it supports pairing before wiring the phone to a real host. If pairing needs server work, identify the missing contract and keep fixture pairing separate from real connections. Store bridge credentials using Android Keystore-backed protection and keep them out of logs and exports.

## Group Chat

Group Chat is the only main screen. Welcome and pairing are setup steps. Open the controls below as menus or sheets over the chat.

| Area | What it shows | Actions and behavior |
| --- | --- | --- |
| Header | Agent portraits in simple rectangles. The mockup shows three. | A portrait glows while its agent is typing or sending. Expose status in text and to TalkBack. Leave room to try six or seven portraits on a phone before deciding overflow. |
| Conversation | One timeline with author names, replies, and task handoffs. A faint decorative **SPQR** imprint sits behind the conversation. | Agents can delegate tasks through the bridge. Show who assigned the task and who took it. Keep handoffs visible in the same timeline. |
| Left tool rail | **Task**, **Export**, **Settings**, and **Profile** in a floating vertical stack. The icons are slightly smaller than the portraits. | A vertical line sits to the right of the icons, inset at both ends. Roman mode turns that line into a spear of the same overall length. |
| Composer | One row with **+**, the horizontal message field, and **Send**. | **+** opens an upward menu with **Add file**, **Add image**, **Log in / Log out**, and quick emoji **👍 👎 ❤️ 🎉**. The message field uses the standard Android keyboard for language switching and typing. |

### What each button does

- **Task:** Opens the portrait selection flow below.
- **Export:** Exports the conversation. Confirm format and attachment inclusion before implementation.
- **Settings:** Opens a compact sheet with **Bridge connection** (host, status, reconnect, pair another bridge), **Agents** (choose who appears in chat), **Roman mode**, access to **Log in / Log out**, and **Licenses**. Include the required notices for the bundled Cinzel font and any other third-party assets or dependencies.
- **Profile:** Shows your persistent chat icon and lets you set the name and icon shown on your messages. **Log in** sets that local identity and **Log out** clears it. The same actions are available in the **+** menu. Bridge pairing is separate.

Long-press message reactions were discussed as a separate interaction. The first composer mockup only commits to the four quick emoji choices in the **+** menu.

## Task assignment

Open a character-select grid of the agents available to this chat. Start with all portraits as muted silhouettes. The first tap selects one **General**, the agent directing the task. That portrait grows noticeably, fills with color, gets its own glow, and shows a small floating laurel wreath. Subsequent taps select one or more **Legionaries**, the agents doing the work. Their portraits grow a little, fill with color, get a different glow, and show a small floating sword. Tap a selected Legionary again to remove them.

Use the visual hierarchy and markers without visible role labels on the portraits. Preserve touch-target positions as portraits grow. TalkBack announces agent name, selection, and role. With reduced motion, change the portrait state instantly.

Use preset task prompts instead of a free-text prompt box for assignments. Once the roles and preset are selected, **Assign** posts the task to Group Chat. Show subsequent bridge-reported status and any agent handoffs in that timeline.

## Decisions to make together

- Host-side QR generation and the existing bridge contract for messages, author attribution, handoffs, and real typing events.
- Who responds to an unaddressed message, what tapping a portrait does, and what context agents receive.
- Which task prompts ship as presets and where the optional personality picker lives.
- Which file types to accept and whether exports include attachments or only the transcript.
- How far Roman numerals and SPQR styling extend beyond the welcome screen.
- Cinzel weight, colors, and animation cut after seeing them on a phone.

Accounts, push notifications, and an interactive Forum are outside the current starter scope.

## Build status

Google's Empty Activity template generated the project. The API 36 debug APK builds. It still shows the template screen. The welcome screen, preferences, bridge connection, and group chat are pending. Phone testing, TalkBack verification, and Google Play packaging are pending.

## First implementation pass

1. Build the single chat screen from the mockup. Verify portrait fit, watermark legibility, rail placement, and the upward menu with the keyboard open.
2. Add the Task portrait picker with fixture presets, local profile and Roman-mode preferences, the welcome screen, and the reduced-motion path. Verify large text, touch target size, and TalkBack labels.
3. Verify the bridge contract and test one real QR pairing, message, reply, and agent handoff on an Android phone. Use observed bridge events for typing and task status.
4. Build with `./gradlew :app:assembleDebug` and report what ran on a phone versus what was checked in the build.
