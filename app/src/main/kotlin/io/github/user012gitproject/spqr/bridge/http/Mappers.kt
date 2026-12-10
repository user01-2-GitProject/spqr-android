package io.github.user012gitproject.spqr.bridge.http

import io.github.user012gitproject.spqr.bridge.http.dto.*
import io.github.user012gitproject.spqr.model.*
import kotlin.time.Instant
import kotlinx.serialization.json.decodeFromJsonElement
import java.util.logging.Logger

private val logger = Logger.getLogger("spqr.phone.v1")

private fun agentStatus(value: String): AgentStatus = when (value) {
  "idle" -> AgentStatus.Idle
  "typing" -> AgentStatus.Typing
  "working" -> AgentStatus.Working
  "offline" -> AgentStatus.Offline
  else -> AgentStatus.Offline.also { logger.fine("Unrecognized phone/v1 agent status") }
}

private fun taskState(value: String): TaskState = when (value) {
  "queued" -> TaskState.Queued
  "running" -> TaskState.Running
  "succeeded" -> TaskState.Succeeded
  "failed" -> TaskState.Failed
  "cancelled" -> TaskState.Cancelled
  "timed_out" -> TaskState.TimedOut
  "interrupted" -> TaskState.Interrupted
  else -> TaskState.Interrupted.also { logger.fine("Unrecognized phone/v1 task status") }
}

fun AuthorDto.toModel(myDeviceId: String): Author = when (kind) {
  "owner" -> if (deviceId == myDeviceId) Author.Me else Author.Bridge
  "agent" -> agentId?.let { Author.AgentAuthor(AgentId(it)) } ?: Author.Bridge
  else -> Author.Bridge
}

private fun AuthorDto.otherOwnerName(myDeviceId: String): String? =
  name?.takeIf { kind == "owner" && deviceId != myDeviceId }

fun AgentDto.toModel() = Agent(AgentId(id), displayName, icon, agentStatus(status), currentTaskId)

fun MessageDto.toModel(myDeviceId: String, seq: Long? = null) = ChatMessage(
  id, clientMsgId, seq, author.toModel(myDeviceId), text, Instant.parse(createdAt), replyToId,
  mentions.map(::AgentId), attachments.map { Attachment(it.id, it.fileName, it.mimeType, it.sizeBytes) },
  remoteOwnerName = author.otherOwnerName(myDeviceId),
)

fun TaskDto.toModel() = Task(
  id, number, AgentId(general), legionaries.map(::AgentId), presetId,
  when (personality) {
    "cicero" -> Personality.Cicero
    "agrippa" -> Personality.Agrippa
    else -> Personality.Off
  }, taskState(state), parentTaskId,
)

fun EventEnvelopeDto.toModel(myDeviceId: String): BridgeEvent? = when (type) {
  "message.created" -> phoneJson.decodeFromJsonElement<MessageCreatedDto>(data).let {
    BridgeEvent.MessageCreated(seq, it.message.toModel(myDeviceId, seq))
  }
  "agent.typing" -> phoneJson.decodeFromJsonElement<AgentTypingDto>(data).let {
    BridgeEvent.AgentTyping(seq, AgentId(it.agentId), it.typing)
  }
  "agent.status" -> phoneJson.decodeFromJsonElement<AgentStatusDto>(data).let {
    BridgeEvent.AgentStatusChanged(seq, AgentId(it.agentId), agentStatus(it.status), it.currentTaskId)
  }
  "task.created" -> phoneJson.decodeFromJsonElement<TaskCreatedDto>(data).let {
    BridgeEvent.TaskCreated(seq, it.task.toModel(), it.assignedBy.toModel(myDeviceId), it.task.presetLabel,
      it.assignedBy.otherOwnerName(myDeviceId))
  }
  "task.status" -> phoneJson.decodeFromJsonElement<TaskStatusDto>(data).let {
    BridgeEvent.TaskStatusChanged(seq, it.taskId, taskState(it.state), it.detail)
  }
  "task.handoff" -> phoneJson.decodeFromJsonElement<TaskHandoffDto>(data).let {
    BridgeEvent.TaskHandoff(seq, it.taskId, it.childTaskId, AgentId(it.from), AgentId(it.to), it.summary)
  }
  else -> null
}
