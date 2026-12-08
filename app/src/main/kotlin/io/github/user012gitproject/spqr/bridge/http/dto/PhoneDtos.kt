package io.github.user012gitproject.spqr.bridge.http.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

val phoneJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

@Serializable data class HelloDto(@SerialName("bridge_id") val bridgeId: String, @SerialName("bridge_name") val bridgeName: String, val protocols: List<String>, val fingerprint: String)
@Serializable data class PairRequest(val code: String, @SerialName("device_name") val deviceName: String, @SerialName("device_model") val deviceModel: String, @SerialName("app_version") val appVersion: String) {
  override fun toString() = "PairRequest(code=<redacted>)"
}
@Serializable data class PairResponse(@SerialName("device_id") val deviceId: String, val token: String, @SerialName("bridge_id") val bridgeId: String, @SerialName("bridge_name") val bridgeName: String) {
  override fun toString() = "PairResponse(deviceId=$deviceId, bridgeId=$bridgeId)"
}
@Serializable data class MeDto(@SerialName("device_id") val deviceId: String, @SerialName("device_name") val deviceName: String, @SerialName("bridge_id") val bridgeId: String, @SerialName("bridge_name") val bridgeName: String, @SerialName("paired_at") val pairedAt: String)
@Serializable data class AgentDto(val id: String, @SerialName("display_name") val displayName: String, val icon: String, val status: String, @SerialName("current_task_id") val currentTaskId: String? = null, val enabled: Boolean)
@Serializable data class AgentsResponse(val agents: List<AgentDto>)
@Serializable data class PresetDto(val id: String, val label: String, val access: String)
@Serializable data class PresetsResponse(val presets: List<PresetDto>)
@Serializable data class AuthorDto(val kind: String, val name: String? = null, @SerialName("device_id") val deviceId: String? = null, @SerialName("agent_id") val agentId: String? = null)
@Serializable data class AttachmentDto(val id: String, @SerialName("file_name") val fileName: String, @SerialName("mime_type") val mimeType: String, @SerialName("size_bytes") val sizeBytes: Long)
@Serializable data class AttachmentResponse(val attachment: AttachmentDto)
@Serializable data class MessageDto(val id: String, @SerialName("client_msg_id") val clientMsgId: String? = null, val author: AuthorDto, val text: String, @SerialName("reply_to_id") val replyToId: String? = null, val mentions: List<String> = emptyList(), val attachments: List<AttachmentDto> = emptyList(), @SerialName("created_at") val createdAt: String)
@Serializable data class MessageRequest(@SerialName("client_msg_id") val clientMsgId: String, @SerialName("author_name") val authorName: String, val text: String, @SerialName("reply_to_id") val replyToId: String? = null, val mentions: List<String>, @SerialName("attachment_ids") val attachmentIds: List<String>)
@Serializable data class MessageResponse(val message: MessageDto)
@Serializable data class TaskDto(val id: String, val number: Int, val general: String, val legionaries: List<String>, @SerialName("preset_id") val presetId: String, @SerialName("preset_label") val presetLabel: String, val personality: String, val state: String, @SerialName("parent_task_id") val parentTaskId: String? = null)
@Serializable data class TaskRequest(@SerialName("client_task_id") val clientTaskId: String, @SerialName("author_name") val authorName: String, val general: String, val legionaries: List<String>, @SerialName("preset_id") val presetId: String, val personality: String)
@Serializable data class TaskResponse(val task: TaskDto)
@Serializable data class ErrorDto(val code: String, val message: String)
@Serializable data class ErrorResponse(val error: ErrorDto)
@Serializable data class EventEnvelopeDto(val seq: Long, val type: String, val at: String, val data: JsonObject)
@Serializable data class EventsResponse(val events: List<EventEnvelopeDto>, @SerialName("has_more") val hasMore: Boolean)

@Serializable data class MessageCreatedDto(val message: MessageDto)
@Serializable data class AgentTypingDto(@SerialName("agent_id") val agentId: String, val typing: Boolean)
@Serializable data class AgentStatusDto(@SerialName("agent_id") val agentId: String, val status: String, @SerialName("current_task_id") val currentTaskId: String? = null)
@Serializable data class TaskCreatedDto(val task: TaskDto, @SerialName("assigned_by") val assignedBy: AuthorDto)
@Serializable data class TaskStatusDto(@SerialName("task_id") val taskId: String, val state: String, val detail: String? = null)
@Serializable data class TaskHandoffDto(@SerialName("task_id") val taskId: String, @SerialName("child_task_id") val childTaskId: String, val from: String, val to: String, val summary: String)
