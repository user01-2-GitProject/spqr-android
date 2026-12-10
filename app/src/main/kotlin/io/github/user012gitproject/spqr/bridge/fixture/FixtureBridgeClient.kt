package io.github.user012gitproject.spqr.bridge.fixture

import io.github.user012gitproject.spqr.bridge.BridgeClient
import io.github.user012gitproject.spqr.bridge.BridgeException
import io.github.user012gitproject.spqr.model.Agent
import io.github.user012gitproject.spqr.model.AgentId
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
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

class FixtureBridgeClient(
  private val scope: CoroutineScope,
  private val clock: Clock,
  private val script: FixtureScript = FixtureScript.Default,
) : BridgeClient {
  private val _connection = MutableStateFlow<ConnectionState>(ConnectionState.Unpaired)
  override val connection: StateFlow<ConnectionState> = _connection.asStateFlow()

  private val _events = MutableSharedFlow<BridgeEvent>(extraBufferCapacity = 64)
  override val events: SharedFlow<BridgeEvent> = _events.asSharedFlow()

  private val historyEvents: List<BridgeEvent> = script.initialHistory(clock.now())
  private val seqCounter = AtomicLong(historyEvents.maxOfOrNull { it.seq } ?: 0L)
  private val taskCounter = AtomicInteger(0)
  private val jobs = mutableListOf<Job>()

  override suspend fun connect() {
    if (_connection.value is ConnectionState.Connected) return
    _connection.value = ConnectionState.Connecting
    delay(script.connectDelayMs)
    _connection.value = ConnectionState.Connected("Sample bridge", isFixture = true)
    trackJob {
      delay(script.initialReplyDelayMs)
      val claude = AgentId("claude")
      val replySeq = seqCounter.incrementAndGet()
      _events.emit(
        BridgeEvent.MessageCreated(
          seq = replySeq,
          message =
            ChatMessage(
              id = "msg_$replySeq",
              clientMsgId = null,
              seq = replySeq,
              author = Author.AgentAuthor(claude),
              text = "Two fixes: step 3 needs the venv path, and step 5 should say which port.",
              sentAt = clock.now(),
            ),
        ),
      )
      _events.emit(
        BridgeEvent.AgentTyping(
          seq = seqCounter.incrementAndGet(),
          agentId = claude,
          typing = false,
        ),
      )
    }
  }

  override suspend fun disconnect() {
    synchronized(jobs) {
      jobs.forEach { it.cancel() }
      jobs.clear()
    }
    _connection.value = ConnectionState.Unpaired
  }

  override suspend fun agents(): List<Agent> = script.agents

  override suspend fun presets(): List<TaskPreset> = script.presets

  override suspend fun history(afterSeq: Long, limit: Int): List<BridgeEvent> =
    historyEvents.filter { it.seq > afterSeq }.take(limit)

  override suspend fun sendMessage(
    clientMsgId: String,
    text: String,
    mentions: List<AgentId>,
    replyToId: String?,
    attachments: List<OutgoingAttachment>,
  ): ChatMessage {
    if (text.contains("fail", ignoreCase = true)) {
      throw BridgeException("network", "Sample failure")
    }
    val msgSeq = seqCounter.incrementAndGet()
    val sentMessage =
      ChatMessage(
        id = "msg_$msgSeq",
        clientMsgId = clientMsgId,
        seq = msgSeq,
        author = Author.Me,
        text = text,
        sentAt = clock.now(),
        replyToId = replyToId,
        mentions = mentions,
        attachments = attachments.mapIndexed { index, attachment -> attachment.preview("$clientMsgId-$index") },
        delivery = Delivery.Sent,
      )
    _events.emit(BridgeEvent.MessageCreated(msgSeq, sentMessage))

    val responder = mentions.firstOrNull() ?: AgentId("claude")
    trackJob {
      delay(script.replyTypingDelayMs)
      _events.emit(BridgeEvent.AgentTyping(seqCounter.incrementAndGet(), responder, typing = true))
      delay(script.replyMessageDelayMs)
      val replySeq = seqCounter.incrementAndGet()
      _events.emit(
        BridgeEvent.MessageCreated(
          seq = replySeq,
          message =
            ChatMessage(
              id = "msg_$replySeq",
              clientMsgId = null,
              seq = replySeq,
              author = Author.AgentAuthor(responder),
              text = "(sample reply) Got it: \"${text.take(40)}\"",
              sentAt = clock.now(),
            ),
        ),
      )
      _events.emit(BridgeEvent.AgentTyping(seqCounter.incrementAndGet(), responder, typing = false))
    }
    return sentMessage
  }

  override suspend fun assignTask(
    clientTaskId: String,
    general: AgentId,
    legionaries: List<AgentId>,
    presetId: String,
    personality: Personality,
  ): Task {
    val taskNumber = taskCounter.incrementAndGet()
    val taskId = "t_$taskNumber"
    val presetLabel = script.presets.firstOrNull { it.id == presetId }?.label ?: presetId
    val task =
      Task(
        id = taskId,
        number = taskNumber,
        general = general,
        legionaries = legionaries,
        presetId = presetId,
        personality = personality,
        state = TaskState.Queued,
      )
    _events.emit(
      BridgeEvent.TaskCreated(
        seq = seqCounter.incrementAndGet(),
        task = task,
        assignedBy = Author.Me,
        presetLabel = presetLabel,
      ),
    )

    trackJob {
      delay(script.taskRunningDelayMs)
      _events.emit(
        BridgeEvent.TaskStatusChanged(
          seq = seqCounter.incrementAndGet(),
          taskId = taskId,
          state = TaskState.Running,
          detail = null,
        ),
      )
      delay(script.taskHandoffDelayMs)
      legionaries.forEachIndexed { index, legionary ->
        _events.emit(
          BridgeEvent.TaskHandoff(
            seq = seqCounter.incrementAndGet(),
            taskId = taskId,
            childTaskId = "${taskId}_c${index + 1}",
            from = general,
            to = legionary,
            summary = "Delegated $presetLabel",
          ),
        )
      }
      delay(script.taskCompleteDelayMs)
      _events.emit(
        BridgeEvent.TaskStatusChanged(
          seq = seqCounter.incrementAndGet(),
          taskId = taskId,
          state = TaskState.Succeeded,
          detail = "Sample result",
        ),
      )
    }
    return task
  }

  private fun trackJob(block: suspend CoroutineScope.() -> Unit) {
    lateinit var job: Job
    job = scope.launch(block = block)
    synchronized(jobs) {
      jobs.removeAll { !it.isActive }
      jobs.add(job)
    }
  }
}
