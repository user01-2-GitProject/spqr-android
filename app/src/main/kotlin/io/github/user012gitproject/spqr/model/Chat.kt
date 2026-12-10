package io.github.user012gitproject.spqr.model

import kotlin.time.Instant

sealed interface Author {
  data object Me : Author
  data class AgentAuthor(val id: AgentId) : Author
  data object Bridge : Author
}

data class Attachment(
  val id: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
)

data class OutgoingAttachment(
  val uri: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
) {
  fun preview(id: String) = Attachment(id, fileName, mimeType, sizeBytes)
}

enum class Delivery { Pending, Sent, Failed }

data class ChatMessage(
  val id: String,
  val clientMsgId: String?,
  val seq: Long?,
  val author: Author,
  val text: String,
  val sentAt: Instant,
  val replyToId: String? = null,
  val mentions: List<AgentId> = emptyList(),
  val attachments: List<Attachment> = emptyList(),
  val delivery: Delivery = Delivery.Sent,
  val remoteOwnerName: String? = null,
)

sealed interface TimelineItem {
  val key: String

  data class Message(val message: ChatMessage) : TimelineItem {
    override val key = message.clientMsgId?.let { "local-$it" } ?: message.id
  }

  data class TaskEvent(
    override val key: String,
    val taskId: String,
    val taskNumber: Int,
    val kind: TaskEventKind,
    val at: Instant,
  ) : TimelineItem
}

sealed interface TaskEventKind {
  data class Assigned(
    val by: Author,
    val general: AgentId,
    val legionaries: List<AgentId>,
    val presetLabel: String,
  ) : TaskEventKind

  data class Handoff(
    val from: AgentId,
    val to: AgentId,
    val summary: String,
  ) : TaskEventKind

  data class StatusChanged(
    val state: TaskState,
    val detail: String?,
  ) : TaskEventKind
}
