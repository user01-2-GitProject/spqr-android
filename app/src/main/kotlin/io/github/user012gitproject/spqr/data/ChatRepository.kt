package io.github.user012gitproject.spqr.data

import io.github.user012gitproject.spqr.bridge.BridgeClient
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
import io.github.user012gitproject.spqr.model.TaskEventKind
import io.github.user012gitproject.spqr.model.TimelineItem
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

class ChatRepository(
  private val bridge: BridgeClient,
  private val scope: CoroutineScope,
  private val ids: () -> String = { UUID.randomUUID().toString() },
  private val clock: Clock = Clock.System,
) {
  private val stateLock = Any()
  private val seenSeqs = HashSet<Long>()
  private val taskNumbers = HashMap<String, Int>()
  private var collectorJob: Job? = null
  private val startLock = Mutex()
  private var started = false
  private val pendingAttachments = HashMap<String, List<OutgoingAttachment>>()

  var lastSeq: Long = 0L
    private set

  private val _timeline = MutableStateFlow<List<TimelineItem>>(emptyList())
  val timeline: StateFlow<List<TimelineItem>> = _timeline.asStateFlow()

  private val _agents = MutableStateFlow<List<Agent>>(emptyList())
  val agents: StateFlow<List<Agent>> = _agents.asStateFlow()

  val connection: StateFlow<ConnectionState> get() = bridge.connection
  suspend fun presets() = bridge.presets()

  suspend fun start() = startLock.withLock {
    if (started) return@withLock
    synchronized(stateLock) {
      if (collectorJob == null) {
        collectorJob =
          scope.launch(start = CoroutineStart.UNDISPATCHED) {
            bridge.events.collect { event -> applyEvent(event) }
          }
      }
    }
    bridge.connect()
    val loadedAgents = bridge.agents()
    synchronized(stateLock) {
      _agents.value = loadedAgents
    }
    bridge.history(lastSeq).forEach { applyEvent(it) }
    started = true
  }

  suspend fun send(
    text: String,
    replyToId: String? = null,
    attachments: List<OutgoingAttachment> = emptyList(),
  ) {
    val clientMsgId = ids()
    val mentions = parseMentions(text)
    val pending =
      ChatMessage(
        id = "local-$clientMsgId",
        clientMsgId = clientMsgId,
        seq = null,
        author = Author.Me,
        text = text,
        sentAt = clock.now(),
        replyToId = replyToId,
        mentions = mentions,
        attachments = attachments.mapIndexed { index, attachment -> attachment.preview("$clientMsgId-$index") },
        delivery = Delivery.Pending,
      )
    synchronized(stateLock) {
      if (attachments.isNotEmpty()) pendingAttachments[clientMsgId] = attachments
      _timeline.value = _timeline.value + TimelineItem.Message(pending)
    }
    deliverMessage(clientMsgId, text, mentions, replyToId)
  }

  suspend fun retry(clientMsgId: String) {
    val existing =
      synchronized(stateLock) {
        _timeline.value
          .filterIsInstance<TimelineItem.Message>()
          .map { it.message }
          .firstOrNull { it.clientMsgId == clientMsgId && it.delivery == Delivery.Failed }
          ?.also { updateMessageByClientId(clientMsgId) { it.copy(delivery = Delivery.Pending) } }
      } ?: return
    deliverMessage(clientMsgId, existing.text, existing.mentions, existing.replyToId)
  }

  suspend fun assign(
    general: AgentId,
    legionaries: List<AgentId>,
    presetId: String,
    personality: Personality,
  ) {
    bridge.assignTask(ids(), general, legionaries, presetId, personality)
  }

  private suspend fun deliverMessage(
    clientMsgId: String,
    text: String,
    mentions: List<AgentId>,
    replyToId: String?,
  ) {
    try {
      val attachments = synchronized(stateLock) { pendingAttachments[clientMsgId].orEmpty() }
      val sent = bridge.sendMessage(clientMsgId, text, mentions, replyToId, attachments)
      synchronized(stateLock) {
        if (sent.seq != null) {
          seenSeqs.add(sent.seq)
          lastSeq = maxOf(lastSeq, sent.seq)
        }
        pendingAttachments.remove(clientMsgId)
        upsertMessageLocked(sent)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      updateMessageByClientId(clientMsgId) {
        if (it.delivery == Delivery.Pending) it.copy(delivery = Delivery.Failed) else it
      }
    }
  }

  private fun applyEvent(event: BridgeEvent) {
    synchronized(stateLock) {
      if (!seenSeqs.add(event.seq)) return
      lastSeq = maxOf(lastSeq, event.seq)
      when (event) {
        is BridgeEvent.MessageCreated -> upsertMessageLocked(event.message)
        is BridgeEvent.AgentTyping ->
          _agents.value =
            _agents.value.map { agent ->
              if (agent.id == event.agentId) {
                agent.copy(status = if (event.typing) AgentStatus.Typing else AgentStatus.Idle)
              } else {
                agent
              }
            }
        is BridgeEvent.AgentStatusChanged ->
          _agents.value =
            _agents.value.map { agent ->
              if (agent.id == event.agentId) {
                agent.copy(status = event.status, currentTaskId = event.currentTaskId)
              } else {
                agent
              }
            }
        is BridgeEvent.TaskCreated -> {
          taskNumbers[event.task.id] = event.task.number
          _timeline.value =
            _timeline.value +
              TimelineItem.TaskEvent(
                key = "task-${event.seq}",
                taskId = event.task.id,
                taskNumber = event.task.number,
                kind =
                  TaskEventKind.Assigned(
                    by = event.assignedBy,
                    general = event.task.general,
                    legionaries = event.task.legionaries,
                    presetLabel = event.presetLabel,
                  ),
                at = clock.now(),
              )
        }
        is BridgeEvent.TaskHandoff -> {
          val number = taskNumbers[event.taskId] ?: 0
          _timeline.value =
            _timeline.value +
              TimelineItem.TaskEvent(
                key = "task-${event.seq}",
                taskId = event.taskId,
                taskNumber = number,
                kind = TaskEventKind.Handoff(event.from, event.to, event.summary),
                at = clock.now(),
              )
        }
        is BridgeEvent.TaskStatusChanged -> {
          val number = taskNumbers[event.taskId] ?: 0
          _timeline.value =
            _timeline.value +
              TimelineItem.TaskEvent(
                key = "task-${event.seq}",
                taskId = event.taskId,
                taskNumber = number,
                kind = TaskEventKind.StatusChanged(event.state, event.detail),
                at = clock.now(),
              )
        }
      }
    }
  }

  private fun upsertMessageLocked(message: ChatMessage) {
    val current = _timeline.value
    val matchIndex =
      current.indexOfFirst { item ->
        item is TimelineItem.Message &&
          ((message.clientMsgId != null && item.message.clientMsgId == message.clientMsgId) ||
            item.message.id == message.id)
      }
    _timeline.value =
      if (matchIndex >= 0) {
        current.toMutableList().apply { set(matchIndex, TimelineItem.Message(message)) }
      } else {
        current + TimelineItem.Message(message)
      }
  }

  private fun updateMessageByClientId(
    clientMsgId: String,
    transform: (ChatMessage) -> ChatMessage,
  ) {
    synchronized(stateLock) {
      _timeline.value =
        _timeline.value.map { item ->
          if (item is TimelineItem.Message && item.message.clientMsgId == clientMsgId) {
            TimelineItem.Message(transform(item.message))
          } else {
            item
          }
        }
    }
  }

  private fun parseMentions(text: String): List<AgentId> {
    val knownAgents = synchronized(stateLock) { _agents.value }
    if (knownAgents.isEmpty()) return emptyList()
    return MENTION_REGEX
      .findAll(text)
      .mapNotNull { match ->
        val token = match.groupValues[1]
        knownAgents
          .firstOrNull {
            it.displayName.equals(token, ignoreCase = true) ||
              it.id.value.equals(token, ignoreCase = true)
          }
          ?.id
      }.distinct()
      .toList()
  }

  private companion object {
    val MENTION_REGEX = Regex("""(?:^|\s)@([A-Za-z0-9_-]+)""")
  }
}
