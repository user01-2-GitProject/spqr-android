package io.github.user012gitproject.spqr.model

enum class TaskState { Queued, Running, Succeeded, Failed, Cancelled, TimedOut, Interrupted }

enum class Personality { Off, Cicero, Agrippa }

data class TaskPreset(val id: String, val label: String, val prompt: String)

data class Task(
  val id: String,
  val number: Int,
  val general: AgentId,
  val legionaries: List<AgentId>,
  val presetId: String,
  val personality: Personality,
  val state: TaskState,
  val parentTaskId: String? = null,
)
