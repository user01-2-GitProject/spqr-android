package io.github.user012gitproject.spqr.bridge

import io.github.user012gitproject.spqr.model.Agent
import io.github.user012gitproject.spqr.model.AgentId
import io.github.user012gitproject.spqr.model.BridgeEvent
import io.github.user012gitproject.spqr.model.ChatMessage
import io.github.user012gitproject.spqr.model.ConnectionState
import io.github.user012gitproject.spqr.model.OutgoingAttachment
import io.github.user012gitproject.spqr.model.Personality
import io.github.user012gitproject.spqr.model.Task
import io.github.user012gitproject.spqr.model.TaskPreset
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class BridgeException(
  val code: String,
  override val message: String,
  cause: Throwable? = null,
) : Exception(message, cause)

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

  suspend fun sendMessage(
    clientMsgId: String,
    text: String,
    mentions: List<AgentId>,
    replyToId: String?,
    attachments: List<OutgoingAttachment> = emptyList(),
  ): ChatMessage

  suspend fun assignTask(
    clientTaskId: String,
    general: AgentId,
    legionaries: List<AgentId>,
    presetId: String,
    personality: Personality,
  ): Task
}
