package io.github.user012gitproject.spqr.model

sealed interface BridgeEvent {
  val seq: Long

  data class MessageCreated(
    override val seq: Long,
    val message: ChatMessage,
  ) : BridgeEvent

  data class AgentTyping(
    override val seq: Long,
    val agentId: AgentId,
    val typing: Boolean,
  ) : BridgeEvent

  data class AgentStatusChanged(
    override val seq: Long,
    val agentId: AgentId,
    val status: AgentStatus,
    val currentTaskId: String?,
  ) : BridgeEvent

  data class TaskCreated(
    override val seq: Long,
    val task: Task,
    val assignedBy: Author,
    val presetLabel: String,
    val remoteOwnerName: String? = null,
  ) : BridgeEvent

  data class TaskStatusChanged(
    override val seq: Long,
    val taskId: String,
    val state: TaskState,
    val detail: String?,
  ) : BridgeEvent

  data class TaskHandoff(
    override val seq: Long,
    val taskId: String,
    val childTaskId: String,
    val from: AgentId,
    val to: AgentId,
    val summary: String,
  ) : BridgeEvent
}
