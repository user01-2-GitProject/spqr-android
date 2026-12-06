package io.github.user012gitproject.spqr.model

import kotlinx.serialization.Serializable

@JvmInline
@Serializable
value class AgentId(val value: String)

data class Agent(
  val id: AgentId,
  val displayName: String,
  val iconKey: String,
  val status: AgentStatus,
  val currentTaskId: String? = null,
)

enum class AgentStatus { Idle, Typing, Working, Offline }
