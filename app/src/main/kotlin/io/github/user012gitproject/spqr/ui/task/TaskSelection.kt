package io.github.user012gitproject.spqr.ui.task

import io.github.user012gitproject.spqr.model.AgentId

internal data class TaskSelection(
  val general: AgentId? = null,
  val legionaries: List<AgentId> = emptyList(),
) {
  fun toggle(agent: AgentId): TaskSelection = when {
    general == null -> copy(general = agent)
    agent == general -> TaskSelection(legionaries.firstOrNull(), legionaries.drop(1))
    agent in legionaries -> copy(legionaries = legionaries - agent)
    else -> copy(legionaries = legionaries + agent)
  }
}
