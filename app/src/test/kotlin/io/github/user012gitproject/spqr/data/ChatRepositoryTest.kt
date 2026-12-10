package io.github.user012gitproject.spqr.data

import io.github.user012gitproject.spqr.bridge.BridgeClient
import io.github.user012gitproject.spqr.bridge.BridgeException
import io.github.user012gitproject.spqr.model.Agent
import io.github.user012gitproject.spqr.model.AgentId
import io.github.user012gitproject.spqr.model.AgentStatus
import io.github.user012gitproject.spqr.model.Author
import io.github.user012gitproject.spqr.model.BridgeEvent
import io.github.user012gitproject.spqr.model.ChatMessage
import io.github.user012gitproject.spqr.model.ConnectionState
import io.github.user012gitproject.spqr.model.Delivery
import io.github.user012gitproject.spqr.model.OutgoingAttachment
import io.github.user012gitproject.spqr.model.Personality
import io.github.user012gitproject.spqr.model.Task
import io.github.user012gitproject.spqr.model.TaskPreset
import io.github.user012gitproject.spqr.model.TaskState
import io.github.user012gitproject.spqr.model.TimelineItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ChatRepositoryTest {
  private val fixedClock =
    object : Clock {
      override fun now(): Instant = Instant.fromEpochSeconds(1_700_000_000L)
    }

  @Test
  fun send_replacesPendingMessageWithSentKeepingOneCopy() = runTest {
    val bridge = FakeBridgeClient(fixedClock)
    var nextId = 0
    val repo = ChatRepository(bridge, backgroundScope, ids = { "cid-${++nextId}" }, clock = fixedClock)
    repo.start()
    runCurrent()

    repo.send("Hello")
    runCurrent()

    val messages = repo.timeline.value.filterIsInstance<TimelineItem.Message>().map { it.message }
    assertEquals(1, messages.size)
    assertEquals("srv-1", messages[0].id)
    assertEquals("cid-1", messages[0].clientMsgId)
    assertEquals(Delivery.Sent, messages[0].delivery)
  }

  @Test
  fun send_failureMarksMessageFailedAndRetrySucceeds() = runTest {
    val bridge = FakeBridgeClient(fixedClock).apply { shouldFail = true }
    val repo = ChatRepository(bridge, backgroundScope, ids = { "cid-1" }, clock = fixedClock)
    repo.start()
    runCurrent()

    repo.send("Hello")
    runCurrent()
    val failed = (repo.timeline.value.single() as TimelineItem.Message).message
    assertEquals("local-cid-1", failed.id)
    assertEquals(Delivery.Failed, failed.delivery)

    bridge.shouldFail = false
    repo.retry("cid-1")
    runCurrent()
    val retried = (repo.timeline.value.single() as TimelineItem.Message).message
    assertEquals("srv-1", retried.id)
    assertEquals(Delivery.Sent, retried.delivery)
  }

  @Test
  fun retry_resendsAttachmentWithTheSameMessageKey() = runTest {
    val bridge = FakeBridgeClient(fixedClock).apply { shouldFail = true }
    val repo = ChatRepository(bridge, backgroundScope, ids = { "cid-attachment" }, clock = fixedClock)
    val attachment = OutgoingAttachment("content://sample/1", "notes.txt", "text/plain", 80)
    repo.start()

    repo.send("", attachments = listOf(attachment))
    val failed = repo.timeline.value.single() as TimelineItem.Message
    assertEquals(Delivery.Failed, failed.message.delivery)
    assertEquals("notes.txt", failed.message.attachments.single().fileName)

    bridge.shouldFail = false
    repo.retry("cid-attachment")

    val sent = repo.timeline.value.single() as TimelineItem.Message
    assertEquals(Delivery.Sent, sent.message.delivery)
    assertEquals(failed.key, sent.key)
    assertEquals(listOf(attachment), bridge.lastAttachments)
  }

  @Test
  fun events_duplicateSeqIgnored() = runTest {
    val bridge = FakeBridgeClient(fixedClock)
    val repo = ChatRepository(bridge, backgroundScope, clock = fixedClock)
    repo.start()
    runCurrent()

    val msg = ChatMessage("msg-10", null, 10L, Author.AgentAuthor(AgentId("claude")), "Hi", fixedClock.now())
    bridge.events.emit(BridgeEvent.MessageCreated(10L, msg))
    bridge.events.emit(BridgeEvent.MessageCreated(10L, msg))
    runCurrent()

    assertEquals(1, repo.timeline.value.size)
    assertEquals(10L, repo.lastSeq)
  }

  @Test
  fun send_parsesMentionsCaseInsensitively() = runTest {
    val bridge = FakeBridgeClient(fixedClock)
    val repo = ChatRepository(bridge, backgroundScope, ids = { "cid-1" }, clock = fixedClock)
    repo.start()
    runCurrent()

    repo.send("@claude please review")
    runCurrent()

    assertEquals(listOf(AgentId("claude")), bridge.lastMentions)
  }

  @Test
  fun agentTyping_updatesAgentsWithoutTouchingTimeline() = runTest {
    val bridge = FakeBridgeClient(fixedClock)
    val repo = ChatRepository(bridge, backgroundScope, clock = fixedClock)
    repo.start()
    runCurrent()

    bridge.events.emit(BridgeEvent.AgentTyping(5L, AgentId("claude"), true))
    runCurrent()

    assertEquals(0, repo.timeline.value.size)
    assertEquals(
      AgentStatus.Typing,
      repo.agents.value.first { it.id == AgentId("claude") }.status,
    )
  }
}

private class FakeBridgeClient(private val clock: Clock) : BridgeClient {
  override val connection = MutableStateFlow<ConnectionState>(ConnectionState.Connected("Fake", true))
  override val events = MutableSharedFlow<BridgeEvent>(extraBufferCapacity = 32)
  var shouldFail = false
  var lastMentions: List<AgentId> = emptyList()
  var lastAttachments: List<OutgoingAttachment> = emptyList()
  private var seq = 0L

  override suspend fun connect() = Unit
  override suspend fun disconnect() = Unit

  override suspend fun agents(): List<Agent> =
    listOf(
      Agent(AgentId("claude"), "Claude", "asterisk", AgentStatus.Idle),
      Agent(AgentId("codex"), "Codex", "terminal", AgentStatus.Idle),
    )

  override suspend fun presets(): List<TaskPreset> = emptyList()
  override suspend fun history(afterSeq: Long, limit: Int): List<BridgeEvent> = emptyList()

  override suspend fun sendMessage(
    clientMsgId: String,
    text: String,
    mentions: List<AgentId>,
    replyToId: String?,
    attachments: List<OutgoingAttachment>,
  ): ChatMessage {
    lastMentions = mentions
    lastAttachments = attachments
    if (shouldFail) throw BridgeException("network", "boom")
    val s = ++seq
    val msg =
      ChatMessage(
        id = "srv-$s",
        clientMsgId = clientMsgId,
        seq = s,
        author = Author.Me,
        text = text,
        sentAt = clock.now(),
        replyToId = replyToId,
        mentions = mentions,
        attachments = attachments.mapIndexed { index, item -> item.preview("$clientMsgId-$index") },
        delivery = Delivery.Sent,
      )
    events.emit(BridgeEvent.MessageCreated(s, msg))
    return msg
  }

  override suspend fun assignTask(
    clientTaskId: String,
    general: AgentId,
    legionaries: List<AgentId>,
    presetId: String,
    personality: Personality,
  ): Task = Task("t_1", 1, general, legionaries, presetId, personality, TaskState.Queued)
}
