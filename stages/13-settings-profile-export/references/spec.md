# Stage 13 reference — Settings, Profile, Export

Details for `stages/13-settings-profile-export/CONTEXT.md`. Section names here are what the stage contract's Process steps point to.

## Settings sheet
`ModalBottomSheet`, compact list, sections in this order:

1. **Bridge connection**
   - Row: bridge name, host (`100.x.y.z:8787`), and status text from `ConnectionState`
     ("Connected", "Offline", "Using sample data").
   - **Reconnect** button (calls `bridge.connect()`; disabled while Connected).
   - **Pair another bridge** → the stage 11 scan flow (if stage 11 isn't DONE, show it disabled with
     caption "Available once pairing is built").
   - **Unpair this phone** (only when a real bridge is paired): confirmation dialog, then
     `DELETE /phone/v1/me` (best effort), clear credentials and cache, go to Pairing.
2. **Agents**: a checkbox row per agent ("Choose who appears in chat") →
   `SettingsStore.setVisibleAgents`. At least one must stay checked.
3. **Roman mode**: switch. Turning it **on** here calls `setRomanMode(true, fromSettings = true)`
   so the intro replays (stage 08). Caption: "Changes the look only. Agents and controls work the same."
4. **Profile**: shows the current name or "Not logged in", with **Log in** / **Log out**
   (same actions as the composer menu, stage 06).
5. **Licenses**: opens a full-screen list:
   - Cinzel — SIL Open Font License 1.1, full text from `assets/licenses/Cinzel-OFL.txt`.
   - Every third-party library: generate with the AboutLibraries Gradle plugin
     (`com.mikepenz.aboutlibraries.plugin` + `aboutlibraries-compose-m3`); add it to the approved
     list in `_config/conventions.md` in the same PR.
6. Footer: app version (`BuildConfig.VERSION_NAME`; enable `buildConfig = true`).

## Profile sheet
- Shows the user's chat icon (large) and name.
- **Name** field (max 40 chars) and an **icon** picker: "Initial" (first letter in a circle) or
  one of 8 built-in Material icons (e.g. `Face`, `Pets`, `Rocket`, `Coffee`, `Star`, `Bolt`,
  `Spa`, `Shield`). Save → `SettingsStore.setProfile`.
- **Log out** clears it (confirmation as in stage 06). Bridge pairing is unaffected (PRODUCT.md).
- The name is sent as `author_name` with messages (`shared/phone-v1/spec.md` § A3) and shown on "mine" bubbles.
- When stage 06 shipped a temporary Log in dialog, replace it with this sheet.

## Export (D-08)
- **Export** rail button opens a confirmation sheet: "Export this chat as a Markdown file.
  Attachments are not included; their names are listed." with **Export** and **Cancel**.
- Build the transcript from the **current timeline** (whatever is loaded/cached):
  ```
  # SPQR chat — {bridge name}
  Exported {yyyy-MM-dd HH:mm} ({time zone})

  **Jimmy** (14:02): Can you review the setup notes?
  **Codex** (14:02): I found two steps…
  > Codex handed "Second pass on setup notes" to Claude
  **Claude** (14:03): Two fixes: …
    Attachments: notes.pdf (120 KB)
  ```
  Use the device's time zone and 24 h or 12 h per `DateFormat.is24HourFormat`.
- Write to `cacheDir/exports/spqr-chat-YYYY-MM-DD.md`, share with `Intent.ACTION_SEND`
  (`text/markdown`) through a `FileProvider` (authority `${applicationId}.exports`, path
  `exports/`), `FLAG_GRANT_READ_URI_PERMISSION`. Delete exports older than 1 day on app start.
- The export must never contain tokens, host, fingerprint or device id. Test it.

## Agent sheet (D-03)
Tapping a header portrait opens: large portrait, name, status text, current task ("Working on
Task 3: Review") and **Message {name}** which closes the sheet and pre-fills `@{name} ` in the
composer with the cursor at the end.

## Tests
- `SettingsViewModelTest`: visible agents can't go to zero; Roman on from Settings sets the replay flag; unpair clears credentials and cache.
- `TranscriptBuilderTest`: exact Markdown for a fixed timeline (golden string), time zone handling, attachments listed, no secrets (assert token/host/fingerprint absent).
- `ProfileViewModelTest`: save, 40-char limit, log out.
- Compose UI tests: each sheet opens from its rail button; Message {name} pre-fills composer.
- Screenshots: Settings, Profile, Export confirmation, Licenses (light/dark/200 %).
