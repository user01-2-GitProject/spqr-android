# WO-07 — Task assignment picker

**Repo:** spqr-android · **Depends on:** 05 · **Size:** M

## Goal

The **Task** rail button opens a character-select sheet where the user picks one **General**,
one or more **Legionaries**, a preset task and an optional personality, then taps **Assign** to
post the task into Group Chat.

## UI

`ModalBottomSheet` (full height allowed, `skipPartiallyExpanded = true`) titled **Assign a task**.

### Portrait grid
- `LazyVerticalGrid(GridCells.Adaptive(minSize = 96.dp))` of every agent (not only visible ones).
- Each cell has a **fixed 112 × 128 dp slot**; the portrait scales **inside** the slot so touch
  targets never move as portraits grow (PRODUCT.md: "Preserve touch-target positions").
- States, applied with `animateFloatAsState` (instant when reduced motion is on):

| State | Scale | Fill | Glow | Marker |
|---|---|---|---|---|
| Unselected | 1.0 | muted silhouette: icon tinted `onSurfaceVariant` at 40 %, background `surfaceContainer`, saturation 0 (`ColorMatrix().setToSaturation(0f)`) | none | none |
| General | **1.25** | full colour, `primaryContainer` | `SpqrStyle.generalGlow`, 12 dp | small floating **laurel wreath** above the portrait |
| Legionary | **1.10** | full colour, `primaryContainer` | `SpqrStyle.legionaryGlow`, 8 dp | small floating **sword** above the portrait |

- Markers: draw as vector drawables `res/drawable/ic_laurel.xml` and `res/drawable/ic_sword.xml`
  (create simple 24 dp vector paths; no third-party art). They float with a 2 dp up/down
  bob animation (off with reduced motion). They are decorative (`contentDescription = null`).
- **No visible role labels** on portraits (PRODUCT.md). Role is conveyed by size, glow and marker.

### Selection rules
1. First tap on any agent when no General exists → that agent becomes **General**.
2. Next taps on unselected agents → add as **Legionary**.
3. Tap a Legionary → remove it.
4. Tap the General → clears the General; if Legionaries exist, the **first-selected** Legionary
   is promoted to General.
5. Assign requires a General **and** at least one Legionary **and** a preset.

### Below the grid
- **Preset** chips (`FilterChip`, single select) from `BridgeClient.presets()`; labels from D-05.
- **Personality** chips: **Off** (default) · **Cicero** · **Agrippa** (D-06). When Cicero or
  Agrippa is selected, show a one-line caption with the actual General's name: "Claude will
  answer as Cicero." Personality never changes agent names in the chat.
- **Assign** button (full width, 56 dp tall). Disabled with a caption saying what's missing:
  "Pick a General", "Pick at least one Legionary", "Pick a task".

### Accessibility
Each portrait: `Role.Checkbox`-like semantics with
`contentDescription = "{name}"`, `stateDescription = "General" | "Legionary" | "Not selected"`,
and `onClickLabel = "Make General" | "Add as Legionary" | "Remove"` matching what a tap will do.

### Result
Assign calls `ChatRepository.assign(general, legionaries, presetId, personality)`, closes the
sheet, and the timeline shows the `Assigned` event, then bridge-reported status and handoffs
(the fixture already emits these). If the call fails, keep the sheet open with an error line.

## Files
`ui/task/TaskSheet.kt`, `ui/task/TaskPickerViewModel.kt`, `ui/task/TaskPickerState.kt`, the two drawables.

## Tests
- `TaskPickerViewModelTest`: every selection rule above (1–5), promotion order, Assign enablement and caption text, personality caption uses General's name.
- Compose UI test: select General + Legionary + preset → Assign → sheet closes and timeline has "You assigned Task 1 to …".
- Screenshots: empty grid; General + two Legionaries in Regular and Roman; 200 % font.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*TaskPickerViewModelTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: TalkBack announces name, selection and role; touch targets don't shift.

## Definition of done
- [ ] Selection rules 1–5 implemented and tested.
- [ ] Markers and glows differ for General and Legionary; no text role labels on portraits.
- [ ] Assign posts to the timeline and fixture status + handoffs follow.
