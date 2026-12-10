package io.github.user012gitproject.spqr.ui.chat

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.user012gitproject.spqr.MainActivity
import org.junit.Rule
import org.junit.Test

class ChatScreenTest {
  @get:Rule val compose = createAndroidComposeRule<MainActivity>()

  @Test
  fun sendsMessageThroughSampleBridge() {
    waitForText("Sample data")
    compose.onNodeWithText("Send").assertIsNotEnabled()
    compose.onNodeWithText("Message the group").performTextInput("Hello council")
    compose.onNodeWithText("Send").assertIsEnabled().performClick()
    waitForText("Hello council")
    waitForText("(sample reply) Got it:", substring = true)
  }

  @Test
  fun assignsTaskAndShowsHandoffInChat() {
    waitForText("Sample data")
    compose.onNodeWithContentDescription("Assign a task").performClick()
    val unselected = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Unselected")
    compose.onNode(hasText("Codex") and unselected).performClick()
    compose.onNode(hasText("Claude") and unselected).performClick()
    compose.onNodeWithText("Review").performClick()
    compose.onNodeWithText("Assign").performClick()
    waitForText("assigned Task", substring = true)
    waitForText("handed Delegated Review to Claude", substring = true)
  }

  private fun waitForText(text: String, substring: Boolean = false) {
    compose.waitUntil(10_000) { compose.onAllNodes(hasText(text, substring)).fetchSemanticsNodes().isNotEmpty() }
  }
}
