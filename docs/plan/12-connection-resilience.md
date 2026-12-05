# WO-12 — Connection resilience

**Repo:** spqr-android · **Depends on:** 11 · **Size:** M

## Goal

The phone drops off Wi-Fi, sleeps, leaves the tailnet and comes back. The chat must recover by
itself, never lose or duplicate messages, and always tell the user what state it's in.

## Behaviour

### Reconnect
- On WebSocket failure or close (other than 4401/4409), set `ConnectionState.Offline(reason, nextRetryAt)`
  and retry with **exponential backoff with full jitter**: base 1 s, factor 2, cap 30 s.
  Reset the backoff after 60 s connected.
- Reconnect immediately (skip the wait) when: the app returns to foreground
  (`ProcessLifecycleOwner` `ON_START`), or `ConnectivityManager.NetworkCallback.onAvailable` fires.
- Disconnect the WebSocket when the app goes to background for more than **60 s**
  (`ON_STOP` + delay) to save battery. Reconnect on `ON_START`. (No background service; push
  notifications are out of scope, D-12.)
- Close code `4409` (replaced): don't reconnect; show "Connected on another screen" with a
  Reconnect button.
- Close code `4401` / HTTP 401: handled by WO-11 (unpaired → Pairing).

### Resume without gaps
- Persist `lastSeq` (highest event seq applied) in DataStore per bridge id.
- Reconnect with `?after=lastSeq`; the server backfills. Events with `seq <= lastSeq` are dropped
  (repository already de-duplicates, WO-03).
- If a gap is detected (`event.seq > lastSeq + 1` on the live stream), call
  `history(after = lastSeq)` page by page until `has_more == false`, then continue.

### Local timeline cache
- Cache the last **500** timeline items in a small Room database (or a DataStore JSON file if
  Room is not yet a dependency; prefer Room: `androidx.room` with KSP) keyed by bridge id, so the
  chat opens instantly offline. The cache is excluded from backup (WO-01) and cleared on unpair.
- Message text is user content: never log it.

### Outgoing queue
- Messages sent while Offline stay `Pending` (shown "Waiting for connection…") in a persisted
  outbox (same DB), and are sent in order when Connected, reusing the same `clientMsgId` so the
  server's idempotency prevents duplicates.
- After 3 failed attempts while Connected, mark `Failed` (tap to retry, WO-05).
- Task assignments are **not** queued: Assign is disabled while Offline with the caption
  "Connect to assign tasks".

### UI
- A slim banner under the header, with `liveRegion = Polite`:
  - Connecting: "Connecting to {bridge}…"
  - Offline: "Offline. Retrying in {n} s" + **Retry now** button.
  - Replaced (4409): "Connected on another screen" + **Reconnect**.
  - Hidden when Connected.
- Header portraits show `offline` status text when the bridge is unreachable (don't show stale
  "typing" glows): clear all typing state on disconnect.

## Tests
- `ReconnectPolicyTest`: backoff sequence bounds, jitter within range, reset after stable connection.
- `ResumeTest` (MockWebServer): disconnect mid-stream, reconnect uses `after=lastSeq`, no duplicates; gap triggers history paging.
- `OutboxTest`: offline send → persisted → sent once on reconnect with the same clientMsgId; 3 failures → Failed.
- `TimelineCacheTest`: cache survives process restart; cleared on unpair.
- Screenshot: each banner state.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*ReconnectPolicyTest" --tests "*ResumeTest" --tests "*OutboxTest" --tests "*TimelineCacheTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:lintDebug
```
**Needs a phone check**: toggle airplane mode mid-conversation; turn Tailscale off and on; lock the
phone for 5 minutes; confirm no duplicate or missing messages.

## Definition of done
- [ ] Recovers from network loss automatically with visible status.
- [ ] No duplicates or gaps after reconnect (tested).
- [ ] Offline messages are queued and sent once.
