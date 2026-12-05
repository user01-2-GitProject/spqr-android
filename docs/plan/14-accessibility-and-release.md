# WO-14 — Accessibility pass and release readiness

**Repo:** spqr-android · **Depends on:** 05–13 · **Size:** M

## Goal

Verify the whole app against the accessibility promises in PRODUCT.md, and prepare a signed
release build for Google Play internal testing.

## Part 1 — Accessibility

### Automated
- Enable Compose's accessibility checks in every instrumented UI test:
  `composeTestRule.enableAccessibilityChecks()` (from `androidx.compose.ui:ui-test` ≥ 1.8; use
  the Espresso `AccessibilityChecks.enable()` fallback if unavailable). Fix every failure.
- Add `A11yAuditTest` (instrumented) that walks Welcome → Pairing (sample) → Chat → each sheet and
  asserts for every clickable node: has a non-empty label, bounds ≥ 48 × 48 dp.
- Screenshot every screen at **fontScale 2.0** and **display size largest** (density × 1.3);
  check for clipping (Roborazzi images reviewed in the PR).

### Manual checklist (do on a phone with TalkBack; paste results in the PR)
| Check | Pass? |
|---|---|
| Roman mode switch announces "Roman mode, on/off, switch" | |
| Header portraits announce "{name}, {status}" and update when typing | |
| Typing line is announced politely, not repeatedly | |
| Task picker announces name, selection and role (General / Legionary / Not selected) | |
| Composer + menu: every item reachable and labelled; emoji labelled by name | |
| Failed message "tap to retry" reachable and works | |
| Offline banner announced once per state change | |
| Reduced motion (Settings → Accessibility → Remove animations): no intro, no glow pulse, no marker bob | |
| 200 % font: nothing clipped on Welcome, Chat, Task, Settings | |
| Keyboard open: composer and + menu visible | |
| Swipe order follows visual order on every screen | |

## Part 2 — Release readiness

1. **Signing**: read keystore path, alias and passwords from `keystore.properties` (already
   git-ignored) or environment variables `SPQR_KEYSTORE`, `SPQR_KEYSTORE_PASSWORD`,
   `SPQR_KEY_ALIAS`, `SPQR_KEY_PASSWORD`. If neither exists, the release build stays unsigned
   (CI must still pass). Never commit a keystore. Use Play App Signing (upload key only).
2. **App bundle**: `./gradlew :app:bundleRelease` produces an `.aab`.
3. **R8**: run the release build on a device and exercise pairing, chat, task and export to
   catch missing keep rules (kotlinx.serialization, Tink, OkHttp). Add rules as needed.
4. **Version**: `versionCode` from CI run number or a manual bump; `versionName` semantic.
5. **Play listing prep** (files only, no upload): `docs/release/store-listing.md` with short
   and full descriptions from README, a privacy section stating what data stays on the phone,
   and the **Data safety** answers: no data collected by the developer; messages go only to the
   user's own computer over their tailnet.
6. **Privacy policy**: `docs/release/privacy-policy.md` (Play requires a URL; owner hosts it).
7. **D-01 check**: if D-01 is still `OPEN`, mark this order `BLOCKED: confirm applicationId (D-01)`
   after finishing everything else; the package name is permanent after the first upload.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintRelease :app:bundleRelease
./gradlew :app:connectedDebugAndroidTest   # with accessibility checks enabled
```

## Definition of done
- [ ] Automated accessibility checks on and passing.
- [ ] Manual TalkBack checklist filled in by a person on a real phone.
- [ ] Signed `.aab` builds when signing config is present; release build works on a device.
- [ ] Store listing, privacy policy and Data safety drafts exist.
