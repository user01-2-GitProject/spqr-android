package io.github.user012gitproject.spqr.ui.task

import io.github.user012gitproject.spqr.model.AgentId
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskSelectionTest {
  private val codex = AgentId("codex")
  private val claude = AgentId("claude")
  private val gemini = AgentId("gemini")

  @Test
  fun removingGeneralPromotesFirstSelectedLegionary() {
    val assigned = TaskSelection().toggle(codex).toggle(claude).toggle(gemini)
    assertEquals(TaskSelection(codex, listOf(claude, gemini)), assigned)
    assertEquals(TaskSelection(claude, listOf(gemini)), assigned.toggle(codex))
  }

  @Test
  fun selectingLegionaryAgainRemovesItWithoutChangingGeneral() {
    val assigned = TaskSelection().toggle(codex).toggle(claude).toggle(gemini)
    assertEquals(TaskSelection(codex, listOf(gemini)), assigned.toggle(claude))
    assertEquals(TaskSelection(), TaskSelection().toggle(codex).toggle(codex))
  }
}
