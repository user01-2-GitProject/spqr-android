# WO-11 — QR pairing, credential storage, real bridge client

**Repo:** spqr-android · **Depends on:** 09 (WO-10 needed only for the real-phone check) · **Size:** L

## Goal

Pair the phone with a real SPQR Bridge by scanning its QR code (or typing the code), store the
credential safely, and talk to the bridge with an `HttpBridgeClient` that implements the same
`BridgeClient` interface as the fixture. Fixture and real connections stay separate.

## Steps

### 1. Credential store (`data/CredentialStore.kt`)
```kotlin
@Serializable data class BridgeCredential(
  val bridgeId: String, val bridgeName: String, val host: String, val port: Int,
  val fingerprint: String, val deviceId: String, val token: String, val pairedAt: Long)
class CredentialStore(context: Context) {
  val current: Flow<BridgeCredential?>
  suspend fun save(c: BridgeCredential)
  suspend fun clear()
}
```
- Encrypt with **Tink** `Aead` (AES256_GCM) whose keyset is wrapped by an **Android Keystore**
  master key (`AndroidKeysetManager` with `withMasterKeyUri("android-keystore://spqr_master")`).
  Store the ciphertext in a dedicated DataStore file `bridge_credentials`. Use the bridge id as
  associated data.
- Never put the token in `toString()`: override `toString()` to redact it. Add a lint-like unit
  test that `BridgeCredential(...).toString()` doesn't contain the token.
- The file is excluded from backup by WO-01's rules. Verify that rule still covers it.
- If decryption fails (e.g. Keystore key lost after a restore), clear the store and treat the
  phone as unpaired.

### 2. Pinned HTTP client (`bridge/http/PinnedTls.kt`)
- Build an OkHttp client per credential with a custom `X509TrustManager` that accepts the server
  certificate **only** if `base64url_nopad(SHA-256(cert.publicKey.encoded))` equals the pinned
  fingerprint (constant-time compare), and a `HostnameVerifier` that returns true (the pin is the
  identity; the host is a tailnet IP). Reject everything else before sending any bytes.
- For manual entry's first `/hello` (trust on first use), use a trust manager that records the
  presented fingerprint instead of checking it; the user confirms it (contract A2) before it's pinned.
- Timeouts: connect 10 s, read 30 s, WebSocket ping interval 25 s.
- An `Interceptor` adds `Authorization: Bearer …` and **never** logs headers or bodies. Don't add
  `HttpLoggingInterceptor` in release; in debug use level `BASIC` with `redactHeader("Authorization")`.

### 3. `HttpBridgeClient : BridgeClient`
Implements every method against contract Part A using WO-09's DTOs and mappers:
- `connect()`: open `wss://host:port/phone/v1/stream?after=<lastSeq>`; parse frames into
  `BridgeEvent`s and emit on `events`; update `connection`.
- `history`, `agents`, `presets`, `sendMessage`, `assignTask` → REST calls.
- `sendMessage` with attachments: upload each via `POST /attachments` first (stream from the
  content URI, don't load into memory), then post the message with `attachment_ids`.
- Map HTTP 401 / close 4401 → `ConnectionState.Unauthorized` and clear credentials.
- Map other failures → `BridgeException(code, message)` using the error envelope's `code`, or
  `network` for IO errors.

### 4. Choosing the implementation (`AppContainer`)
```kotlin
val bridge: StateFlow<BridgeClient>  // HttpBridgeClient when a credential exists, else FixtureBridgeClient
```
- Expose `isFixture` so the UI can keep the "Sample data" chip. When the user pairs a real
  bridge, swap to `HttpBridgeClient`, and clear the fixture timeline (never mix fixture and real
  messages in one timeline).
- `ChatRepository` takes the bridge as a flow and restarts when it changes.

### 5. Pairing screens (`ui/pairing/`)
- **Pairing** screen: title "Connect to Bridge", primary button **Scan QR code**, secondary text
  button **Enter code manually**, and (fixture builds only, or behind a "Try with sample data"
  link) the sample bridge option from WO-08.
- **Scan**: use the Google code scanner:
  ```kotlin
  val options = GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).enableAutoZoom().build()
  GmsBarcodeScanning.getClient(context, options).startScan()
  ```
  No CAMERA permission. Parse the result with `PairingUri.parse`. Invalid → "That QR code isn't
  an SPQR pairing code." If Google Play services is missing or the module can't download,
  show "Scanner unavailable" and open manual entry.
- **Manual entry**: fields **Computer address** (`host:port`) and **Pairing code**
  (`XXXXX-XXXXX`, auto-uppercase, auto-insert the dash), then the fingerprint confirmation from
  contract A2.
- **Confirm**: "Pair with {bridge name}?" with the short fingerprint shown small underneath,
  **Pair** and **Cancel**. On Pair: `POST /pair` with `device_name = Settings.Global.DEVICE_NAME`
  (fallback `Build.MODEL`), save the credential, mark welcome completed, open Chat.
- Error messages for `invalid_code`, `code_expired` ("This code has expired. Make a new one on
  your computer."), `pairing_locked`, unreachable host ("Can't reach {host}. Is Tailscale on
  for both devices?"), fingerprint mismatch ("This isn't the computer in the QR code. Pairing stopped.").
- Same scanner flow is reachable from **Settings → Bridge connection → Pair another bridge**
  (WO-13). Pairing another bridge replaces the current one after a confirmation.

### 6. Network config
`res/xml/network_security_config.xml` with `<base-config cleartextTrafficPermitted="false">`,
referenced from the manifest. All bridge traffic is HTTPS/WSS.

## Tests
- `CredentialStoreTest` (Robolectric; Keystore may need a fake `Aead` injected — make the `Aead` provider a constructor parameter): save/load/clear; token not in `toString()`; decrypt failure → cleared.
- `PinnedTlsTest`: with `MockWebServer` + `HeldCertificate`, matching pin connects; different key fails before the request reaches the server (assert `server.requestCount == 0`).
- `HttpBridgeClientTest` (MockWebServer serving the WO-09 fixtures): each method sends the fixture request and maps the fixture response; 401 → `Unauthorized` + credentials cleared; WebSocket backfill then live events in order; unknown event type skipped.
- `PairingViewModelTest`: QR success path; invalid QR; manual path with fingerprint confirmation; each error code → message.
- Compose UI test: Pairing screen has Scan and Manual actions with labels; Confirm shows bridge name.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*CredentialStoreTest" --tests "*PinnedTlsTest" --tests "*HttpBridgeClientTest" --tests "*PairingViewModelTest"
./gradlew :app:verifyRoborazziDebug :app:assembleDebug :app:assembleRelease :app:lintDebug
grep -rn "HttpLoggingInterceptor.Level.BODY\|Level.HEADERS" app/src/main && echo "FAIL" || echo OK
```
**Needs a phone check** (requires WO-10 DONE): scan a real QR from `spqr-bridge-phone pair`,
confirm, send a message, get a reply, assign a task and see a handoff. Record what was verified
on a phone versus only in tests (PRODUCT.md "First implementation pass" step 3–4).

## Definition of done
- [ ] Phone pairs by QR and by manual code; credential is Keystore-protected and redacted.
- [ ] TLS is pinned; mismatch is rejected before any request.
- [ ] Real and fixture bridges never share a timeline; "Sample data" chip disappears when real.
