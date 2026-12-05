# WO-06 — Composer "+" menu, attachments, quick emoji

**Repo:** spqr-android · **Depends on:** 05 · **Size:** M

## Goal

Make the composer's **+** button open an upward menu with **Add file**, **Add image**,
**Log in / Log out**, and the quick emoji row **👍 👎 ❤️ 🎉**, per PRODUCT.md. Support picking
attachments with the system pickers and showing them before sending.

(The mockup shows "Switch profile" in this menu. PRODUCT.md is newer and says **Log in / Log
out**. Follow PRODUCT.md.)

## Behaviour

### Menu
- Tapping **+** opens a `DropdownMenu` anchored to the button that opens **upward** (above the
  composer), and must stay fully visible with the keyboard open. If `DropdownMenu` positions it
  below or clips it, use a `Popup` with a custom `PopupPositionProvider` that places it above the anchor.
- Items, in order:
  1. **Add file** (`Icons.Outlined.AttachFile`)
  2. **Add image** (`Icons.Outlined.Image`)
  3. **Log in** when `profileName` is empty, else **Log out** (`Icons.Outlined.Person` / `Logout`)
  4. A row of four 48 × 48 emoji buttons with TalkBack labels "Thumbs up", "Thumbs down",
     "Heart", "Party popper".
- The `+` button has `contentDescription = "Message options"` and
  `stateDescription = "expanded"/"collapsed"`.

### Attachments (D-07)
- **Add image**: `rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4))`
  with `PickVisualMediaRequest(ImageOnly)`. No storage permission needed.
- **Add file**: `ActivityResultContracts.OpenMultipleDocuments()` with MIME types
  `arrayOf("text/*", "application/pdf", "application/json")`.
- For each URI read display name and size via `ContentResolver.query(OpenableColumns...)`.
  Reject files > 10 MB or beyond 4 total with a snackbar: "Files must be under 10 MB, up to 4 per
  message." Keep the URI (take no persistable permission; send happens in-session).
- Show selected attachments as removable `InputChip`s in a row above the text field
  (file icon + name, ✕ to remove, label "Remove {name}").
- `canSend` becomes `draft.isNotBlank() || attachments.isNotEmpty()`.
- Extend `BridgeClient.sendMessage` with `attachments: List<OutgoingAttachment>` where
  `data class OutgoingAttachment(val uri: String, val fileName: String, val mimeType: String, val sizeBytes: Long)`.
  `FixtureBridgeClient` accepts them and echoes them back as `Attachment`s on the sent message.
  (The real upload is specified in WO-09/WO-11.)
- In the timeline, attachments render under the message text as chips with file name and size
  ("report.pdf · 1.2 MB"). Tapping does nothing for now.

### Quick emoji
Tapping an emoji sends it immediately as its own message (text = the emoji), closes the menu,
and does not touch the draft.

### Log in / Log out
- **Log in** opens the Profile sheet (built in WO-13). Until WO-13 is DONE, open a simple dialog
  with a name field and Save that calls `SettingsStore.setProfile(name, "initial")`.
- **Log out** calls `SettingsStore.clearProfile()` after a confirmation dialog: "Log out? Your
  messages will show as 'You' until you log in again." This is separate from bridge pairing.

## Tests
- `ComposerViewModel`/`ChatViewModel` unit tests: emoji sends a message without changing the draft; attachments enable Send; >4 or >10 MB rejected with message; Log in/Log out label follows profile.
- Compose UI test: open menu, all 7 controls exist with labels; pick emoji → message appears.
- Screenshot: menu open (light, dark, 200 % font); composer with two attachment chips.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: menu stays visible above the keyboard; system photo picker and file picker open.

## Definition of done
- [ ] Menu opens upward with all items and correct labels.
- [ ] Image and file picking work without requesting storage permissions.
- [ ] Emoji sends instantly; Log in/Log out toggles the local profile only.
