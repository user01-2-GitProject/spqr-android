# WO-05 — Group Chat screen

**Repo:** spqr-android · **Depends on:** 03, 04 · **Size:** L

## Goal

Build the one main screen of the app from `mockups/regular-chat.html` in native Compose,
driven by `ChatRepository` (fixture bridge for now). Replace the template `MainScreen`.

Open the mockup in a browser before starting. It is the layout reference; this order gives the
exact numbers.

## Screen structure

```
Scaffold (contentWindowInsets = WindowInsets.safeDrawing)
├─ Header (top bar)               : agent portraits, centred, + "Sample data" chip when fixture
├─ Row(weight 1)
│   ├─ ToolRail (left, floating)  : Task, Export, Settings, Profile
│   └─ Timeline (weight 1)        : watermark behind, LazyColumn of TimelineItems, typing line
└─ Composer (bottom)              : [+]  [Message the group........]  [Send]
                                    Modifier.imePadding() so the keyboard never covers it
```

## Files
```
ui/chat/ChatScreen.kt  ui/chat/ChatViewModel.kt  ui/chat/ChatUiState.kt
ui/components/Portrait.kt  ui/components/ToolRail.kt  ui/components/Composer.kt
ui/components/MessageBubble.kt  ui/components/TaskEventRow.kt  ui/components/Watermark.kt
navigation/NavKeys.kt (add Chat; make Chat the start destination for now)
```
Delete `ui/main/*`, `data/DataRepository.kt` and their tests.

## ChatViewModel
```kotlin
data class ChatUiState(
  val connection: ConnectionState,
  val agents: List<AgentUi>,              // visible agents only (Settings.visibleAgentIds)
  val timeline: List<TimelineItemUi>,
  val typingLine: String?,                // "Claude is typing…" / "Claude and Codex are typing…" / "3 agents are typing…"
  val draft: String,
  val canSend: Boolean,                   // draft.isNotBlank()
  val showSampleChip: Boolean,            // connection is Connected(isFixture = true)
  val myName: String,                     // profileName or "You"
)
data class AgentUi(val id: AgentId, val name: String, val iconKey: String, val status: AgentStatus, val statusLabel: String)
```
Events: `onDraftChange(String)`, `onSend()`, `onRetry(clientMsgId)`, `onPortraitClick(AgentId)`
(opens Agent sheet per D-03), `onToolClick(Tool)` where `enum class Tool { Task, Export, Settings, Profile }`
(Task/Export/Settings/Profile open their sheets in later orders; for now show a placeholder
bottom sheet with the tool name).

Timeline item text:
- Message: author label = `myName` for Me, agent `displayName` for agents, "Bridge" for Bridge.
- Assigned: "**You** assigned Task {n} to **{General}** with {Legionaries joined by ", "}: {preset}".
  If assigned by an agent: "**{agent}** assigned Task {n} to …".
- Handoff: "**{from}** handed {summary} to **{to}**" (mockup wording: "Codex assigned a task to Claude").
- StatusChanged: "Task {n} {state in words}: {detail}" where state words are queued, started,
  finished, failed, cancelled, timed out, interrupted.
- In Roman mode task numbers render as Roman numerals ("Task XII"), D-09. Write
  `fun Int.toRoman(): String` with unit tests (1→I, 4→IV, 9→IX, 14→XIV, 40→XL, 90→XC, 400→CD, 1994→MCMXCIV, 3999→MMMCMXCIX; 0 and ≥4000 fall back to digits).

## Layout numbers (from the mockup; dp unless noted)

**Header**: centred row, `padding 12`, bottom 1 dp divider in `outlineVariant`. Portraits:
- Box `52 × 52` min, corner radius `10`, 1 dp border `outlineVariant`, fill `surfaceContainer`.
- Icon 20 dp + name label `labelSmall` (12 sp) underneath, colour `onSurfaceVariant`.
- Gap between portraits `6`. If portraits don't fit, the row scrolls horizontally
  (`LazyRow`); test with 7 agents at 360 dp width (PRODUCT.md asks to try 6–7).
- Icon keys → Material icons: `terminal`→`Icons.Outlined.Terminal`, `asterisk`→`Icons.Outlined.Emergency`
  (closest asterisk glyph), `sparkles`→`Icons.Outlined.AutoAwesome`, unknown → first letter of name.
- **Glow** when status is `Typing` or `Working`: fill `primaryContainer` and an outer glow
  (`Modifier.drawBehind` with a blurred rounded rect, 8 dp radius, `primary` at 42 % alpha).
  With reduced motion: static glow. Otherwise a slow pulse (alpha 30 %↔50 %, 1.2 s, infinite).
- Semantics: `contentDescription = "{name}, {statusLabel}"` where statusLabel is "idle",
  "typing", "working on Task {n}", "offline"; `role = Role.Button`.
- "Sample data" chip (`AssistChip`, small) at the end of the header row when `showSampleChip`.

**Tool rail**: vertical stack, `gap 4`, `margin-left 4`, `padding-right 5`, vertically centred in
the chat area. Buttons are 48 × 48 touch targets with 40 dp visual (slightly smaller than
portraits, per PRODUCT.md). Icons: Task `Icons.Outlined.Assignment`, Export
`Icons.Outlined.Download`, Settings `Icons.Outlined.Settings`, Profile = circle with the user's
initial ("J") or chosen icon. Labels for TalkBack: "Task", "Export", "Settings", "Your profile, {name}".
- A **1 dp vertical line** in `outlineVariant` to the right of the icons, inset **14 dp** from top and bottom.
- **Roman mode**: the line becomes a spear of the same overall length: same 1 dp shaft in
  `onSurfaceVariant` plus a diamond spearhead at the top (7 dp wide, 15 dp tall, polygon points
  (50 % 0), (100 % 70 %), (50 % 100 %), (0 70 %)), drawn with `Canvas`.

**Timeline**: `padding 15 vertical, 12 horizontal`, `gap 15` between items.
- Watermark: text "SPQR" centred behind the list, `onSurface` at **7 % alpha**, size
  `min(86.sp, max(56.sp, 21 % of width))`, weight Medium, letter spacing 0.08 em.
  Cinzel in Roman mode, default font otherwise. `clearAndSetSemantics {}` (decorative).
- Message bubble: padding `9 × 11`, corner radius `12`, max width 85 % of timeline width.
  Others' messages: start-aligned, `surfaceContainer`. Mine: end-aligned, `primaryContainer`.
  Author label above text in `labelSmall` / `onSurfaceVariant`.
  Pending: 60 % alpha + "Sending…" label. Failed: error-coloured "Not sent. Tap to retry" row
  under the bubble that calls `onRetry`.
- Task event row: `bodySmall` (13 sp), `onSurfaceVariant`, leading icon
  `Icons.AutoMirrored.Outlined.SubdirectoryArrowRight` (16 dp), gap 6.
- Typing line: `labelSmall`, `onSurfaceVariant`, last item in the list, with a
  `liveRegion = LiveRegionMode.Polite` so TalkBack announces it.
- Auto-scroll to the bottom when a new item arrives **only if** the user is already within one
  item of the bottom. Otherwise show a small "New messages ↓" pill that scrolls down on tap.

**Composer**: `padding 12`, top 1 dp divider. Row: `[+] [TextField] [Send]`, gap 8.
- `+` button: 48 × 48, 1 dp border, radius 10, label "Message options" (menu built in WO-06;
  here it does nothing yet but must exist).
- TextField: `OutlinedTextField`, placeholder "Message the group", `maxLines = 5`,
  `KeyboardOptions(capitalization = Sentences, imeAction = ImeAction.Default)` so the user's
  keyboard (language switch, dictation) works normally. Do **not** set `keyboardType` to anything
  restrictive.
- Send: `FilledTonalButton` with text "Send", disabled when `!canSend`.
- Whole composer has `Modifier.imePadding()` + `navigationBarsPadding()`.

## Tests
- `ChatViewModelTest`: send clears draft and shows Pending→Sent; typing line text for 0/1/2/3 typers; visibleAgentIds filters header; sample chip only with fixture; Roman numerals used when romanMode.
- `RomanNumeralTest` as listed above.
- Compose UI test `ChatScreenTest`: send a message and see it in the timeline as mine; Send disabled when blank; portrait has content description "Claude, typing" when typing; failed message shows retry and retry works (use a fake BridgeClient).
- Screenshots (light, dark, 200 % font, Roman light): initial fixture conversation; 7 agents at 360 dp; failed message; keyboard-open is checked on a device only.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*ChatViewModelTest" --tests "*RomanNumeralTest"
./gradlew :app:recordRoborazziDebug   # first time only; commit the images
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest --tests "*ChatScreenTest"   # if an emulator is available
```
List under **Needs a phone check**: keyboard open with the composer visible; TalkBack reading
portraits and the typing line; watermark legibility.

## Definition of done
- [ ] App launches straight into Group Chat with the fixture conversation and "Sample data" chip.
- [ ] Sending a message produces a sample typing indicator and a sample reply.
- [ ] Layout matches the mockup numbers above in Regular; spear rail in Roman.
- [ ] Template `MainScreen`, `DataRepository` and their tests are gone.
