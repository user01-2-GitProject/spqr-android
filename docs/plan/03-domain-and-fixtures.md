# WO-03 — Domain model, BridgeClient and fixture bridge

**Repo:** spqr-android · **Depends on:** 01 · **Size:** M

## Goal

Create the app's core data model, one `BridgeClient` interface that every screen talks to, a
**fixture** implementation that behaves like a live bridge (scripted replies, typing, handoffs),
and a `ChatRepository` that turns bridge events into a timeline. After this, all UI work can
proceed without a real bridge, and swapping in the real one (WO-11) changes no UI code.

## Why

PRODUCT.md requires fixture data to stay separate from real connections. A single interface with
two implementations does that, and makes every ViewModel testable with fakes.

## Files to create

```
model/Agent.kt  model/Chat.kt  model/Task.kt  model/Connection.kt  model/BridgeEvent.kt
bridge/BridgeClient.kt
bridge/fixture/FixtureBridgeClient.kt
bridge/fixture/FixtureScript.kt
data/ChatRepository.kt
AppContainer.kt  SpqrApp.kt   (register SpqrApp in the manifest: android:name=".SpqrApp")
```

## The model (copy these shapes; names are part of the contract with WO-09)

```kotlin
// model/Agent.kt
@JvmInline @Serializable value class AgentId(val value: String)

data class Agent(
  val id: AgentId,
  val displayName: String,          // "Claude"
  val iconKey: String,              // "asterisk" | "terminal" | "sparkles" | any key; unknown -> initials
  val status: AgentStatus,
  val currentTaskId: String? = null,
)
enum class AgentStatus { Idle, Typing, Working, Offline }

// model/Chat.kt
sealed interface Author {
  data object Me : Author
  data class AgentAuthor(val id: AgentId) : Author
  data object Bridge : Author                       // system notices from the bridge
}

data class Attachment(val id: String, val fileName: String, val mimeType: String, val sizeBytes: Long)

enum class Delivery { Pending, Sent, Failed }

data class ChatMessage(
  val id: String,                 // server id, or "local-<clientMsgId>" while Pending
  val clientMsgId: String?,       // UUID set by the phone for its own messages (idempotency)
  val seq: Long?,                 // server event sequence; null while Pending
  val author: Author,
  val text: String,
  val sentAt: Instant,            // kotlin.time.Instant (or kotlinx-datetime if Kotlin < 2.1)
  val replyToId: String? = null,
  val mentions: List<AgentId> = emptyList(),
  val attachments: List<Attachment> = emptyList(),
  val delivery: Delivery = Delivery.Sent,
)

sealed interface TimelineItem {
  val key: String
  data class Message(val message: ChatMessage) : TimelineItem { override val key = message.id }
  data class TaskEvent(
    override val key: String,
    val taskId: String,
    val taskNumber: Int,
    val kind: TaskEventKind,
    val at: Instant,
  ) : TimelineItem
}

sealed interface TaskEventKind {
  data class Assigned(val by: Author, val general: AgentId, val legionaries: List<AgentId>, val presetLabel: String) : TaskEventKind
  data class Handoff(val from: AgentId, val to: AgentId, val summary: String) : TaskEventKind
  data class StatusChanged(val state: TaskState, val detail: String?) : TaskEventKind
}

// model/Task.kt
enum class TaskState { Queued, Running, Succeeded, Failed, Cancelled, TimedOut, Interrupted }
enum class Personality { Off, Cicero, Agrippa }
data class TaskPreset(val id: String, val label: String, val prompt: String)
data class Task(
  val id: String, val number: Int,
  val general: AgentId, val legionaries: List<AgentId>,
  val presetId: String, val personality: Personality,
  val state: TaskState, val parentTaskId: String? = null,
)

// model/Connection.kt
sealed interface ConnectionState {
  data object Unpaired : ConnectionState
  data object Connecting : ConnectionState
  data class Connected(val bridgeName: String, val isFixture: Boolean) : ConnectionState
  data class Offline(val reason: String, val nextRetryAt: Instant?) : ConnectionState
  data object Unauthorized : ConnectionState        // token revoked -> must re-pair
}

// model/BridgeEvent.kt — one per server event type in WO-09
sealed interface BridgeEvent {
  val seq: Long
  data class MessageCreated(override val seq: Long, val message: ChatMessage) : BridgeEvent
  data class AgentTyping(override val seq: Long, val agentId: AgentId, val typing: Boolean) : BridgeEvent
  data class AgentStatusChanged(override val seq: Long, val agentId: AgentId, val status: AgentStatus, val currentTaskId: String?) : BridgeEvent
  data class TaskCreated(override val seq: Long, val task: Task, val assignedBy: Author, val presetLabel: String) : BridgeEvent
  data class TaskStatusChanged(override val seq: Long, val taskId: String, val state: TaskState, val detail: String?) : BridgeEvent
  data class TaskHandoff(override val seq: Long, val taskId: String, val childTaskId: String, val from: AgentId, val to: AgentId, val summary: String) : BridgeEvent
}
```

## The interface

```kotlin
interface BridgeClient {
  val connection: StateFlow<ConnectionState>
  /** Hot stream of live events after connect(). Never completes while connected. */
  val events: SharedFlow<BridgeEvent>
  suspend fun connect()
  suspend fun disconnect()
  suspend fun agents(): List<Agent>
  suspend fun presets(): List<TaskPreset>
  /** Events with seq > afterSeq, oldest first, at most limit. */
  suspend fun history(afterSeq: Long, limit: Int = 200): List<BridgeEvent>
  suspend fun sendMessage(clientMsgId: String, text: String, mentions: List<AgentId>, replyToId: String?): ChatMessage
  suspend fun assignTask(clientTaskId: String, general: AgentId, legionaries: List<AgentId>, presetId: String, personality: Personality): Task
}
```
Errors: throw `BridgeException(code: String, message: String)` where `code` is the bridge error
prefix (e.g. `unknown_agent`, `unauthorized`, `network`).

## Fixture bridge behaviour (FixtureBridgeClient)

Constructor: `FixtureBridgeClient(scope: CoroutineScope, clock: Clock, script: FixtureScript = FixtureScript.Default)`.
Use `delay()` only (no `Thread.sleep`) so tests can run on virtual time.

- `connection` goes `Connecting` → (300 ms) → `Connected("Sample bridge", isFixture = true)`.
- Agents: `codex` "Codex" icon `terminal`; `claude` "Claude" icon `asterisk`; `gemini` "Gemini" icon `sparkles`.
- Presets: the five from `decisions.md` D-05.
- `history(0)` returns the mockup conversation as events, seq 1..4:
  1. Me: "Can you review the setup notes?"
  2. Codex: "I found two steps that could be clearer. I'll ask Claude for a second pass."
  3. TaskHandoff Codex → Claude, summary "Second pass on setup notes".
  4. AgentTyping claude = true.
- After `connect()`, 2 s later emit Claude's reply "Two fixes: step 3 needs the venv path, and step 5 should say which port." then typing false.
- `sendMessage` returns the message as `Sent` with a new seq. Then, 600 ms later, the responder
  (first mentioned agent, else `claude` per D-02) emits `AgentTyping(true)`; 1500 ms later a
  canned reply `"(sample reply) Got it: \"<first 40 chars>\""` and `AgentTyping(false)`.
- If the text contains `fail`, `sendMessage` throws `BridgeException("network", "Sample failure")`
  so the Failed state can be exercised.
- `assignTask` emits `TaskCreated`, then `TaskStatusChanged(Running)` after 500 ms, a
  `TaskHandoff` from the General to each Legionary after 1 s, and `TaskStatusChanged(Succeeded,
  "Sample result")` after 4 s. Task numbers count up from 1.
- seq is a single counter shared by all events.

## ChatRepository

```kotlin
class ChatRepository(private val bridge: BridgeClient, private val scope: CoroutineScope, private val ids: () -> String = { UUID.randomUUID().toString() }) {
  val timeline: StateFlow<List<TimelineItem>>
  val agents: StateFlow<List<Agent>>
  val connection: StateFlow<ConnectionState> get() = bridge.connection
  suspend fun start()                       // connect, load agents + history, then collect events
  suspend fun send(text: String, replyToId: String? = null)
  suspend fun retry(clientMsgId: String)
  suspend fun assign(general: AgentId, legionaries: List<AgentId>, presetId: String, personality: Personality)
}
```
Rules:
- `send` inserts a `Pending` message immediately (`id = "local-$clientMsgId"`), then replaces it
  with the server message (matched by `clientMsgId`) or marks it `Failed`.
- Mentions are parsed from text: `@Name` (case-insensitive, matches `displayName`).
- Events are de-duplicated by `seq`; a `MessageCreated` whose `clientMsgId` matches a local
  pending message replaces it rather than adding a second copy.
- `AgentTyping` / `AgentStatusChanged` update `agents`, not the timeline.
- Task events map to `TimelineItem.TaskEvent` (key = `"task-${seq}"`).
- Remember the highest seq seen (`lastSeq`); WO-12 uses it to resume.

## Wiring
`AppContainer` exposes `val bridge: BridgeClient = FixtureBridgeClient(appScope, Clock.System)` and
`val chat = ChatRepository(bridge, appScope)`. WO-11 replaces the bridge choice.

## Tests (app/src/test)

- `FixtureBridgeClientTest`: history has 4 events in order; a sent message produces typing → reply → typing-off on virtual time; text "fail" throws; assignTask emits Created, Running, Handoff×N, Succeeded.
- `ChatRepositoryTest`: pending → sent replacement keeps one copy; failure marks Failed; retry succeeds; duplicate seq ignored; mention parsing (`@claude please` → [claude]); typing updates agents not timeline.

## Acceptance checks
```sh
./gradlew :app:testDebugUnitTest --tests "*FixtureBridgeClientTest" --tests "*ChatRepositoryTest"
./gradlew :app:assembleDebug :app:lintDebug
find app/src/main -path "*/model/*.kt" | xargs grep -ln "^import android" && echo "FAIL: Android import in model" || echo OK
```

## Definition of done
- [ ] Model, interface, fixture and repository exist with the shapes above.
- [ ] All listed tests exist and pass on virtual time (no real sleeps; suite runs in < 5 s).
- [ ] No UI changes yet.
