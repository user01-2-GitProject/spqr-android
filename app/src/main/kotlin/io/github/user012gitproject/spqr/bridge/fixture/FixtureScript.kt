package io.github.user012gitproject.spqr.bridge.fixture

import io.github.user012gitproject.spqr.model.Agent
import io.github.user012gitproject.spqr.model.AgentId
import io.github.user012gitproject.spqr.model.AgentStatus
import io.github.user012gitproject.spqr.model.Author
import io.github.user012gitproject.spqr.model.BridgeEvent
import io.github.user012gitproject.spqr.model.ChatMessage
import io.github.user012gitproject.spqr.model.TaskPreset
import kotlin.time.Instant

data class FixtureScript(
  val agents: List<Agent>,
  val presets: List<TaskPreset>,
  val connectDelayMs: Long = 300L,
  val initialReplyDelayMs: Long = 2_000L,
  val replyTypingDelayMs: Long = 600L,
  val replyMessageDelayMs: Long = 1_500L,
  val taskRunningDelayMs: Long = 500L,
  val taskHandoffDelayMs: Long = 500L,
  val taskCompleteDelayMs: Long = 3_000L,
) {
  fun initialHistory(at: Instant): List<BridgeEvent> =
    listOf(
      BridgeEvent.MessageCreated(
        seq = 1L,
        message =
          ChatMessage(
            id = "msg_1",
            clientMsgId = null,
            seq = 1L,
            author = Author.Me,
            text = "Can you review the setup notes?",
            sentAt = at,
          ),
      ),
      BridgeEvent.MessageCreated(
        seq = 2L,
        message =
          ChatMessage(
            id = "msg_2",
            clientMsgId = null,
            seq = 2L,
            author = Author.AgentAuthor(AgentId("codex")),
            text = "I found two steps that could be clearer. I'll ask Claude for a second pass.",
            sentAt = at,
          ),
      ),
      BridgeEvent.TaskHandoff(
        seq = 3L,
        taskId = "t_sample_1",
        childTaskId = "t_sample_2",
        from = AgentId("codex"),
        to = AgentId("claude"),
        summary = "Second pass on setup notes",
      ),
      BridgeEvent.AgentTyping(
        seq = 4L,
        agentId = AgentId("claude"),
        typing = true,
      ),
    )

  companion object {
    val Default =
      FixtureScript(
        agents =
          listOf(
            Agent(AgentId("codex"), "Codex", "terminal", AgentStatus.Idle),
            Agent(AgentId("claude"), "Claude", "asterisk", AgentStatus.Idle),
            Agent(AgentId("gemini"), "Gemini", "sparkles", AgentStatus.Idle),
          ),
        presets =
          listOf(
            TaskPreset(
              id = "review",
              label = "Review",
              prompt = "Review the work in the current workspace. List the top problems with file and line, most important first, and say what you would change.",
            ),
            TaskPreset(
              id = "fix",
              label = "Fix a bug",
              prompt = "Find the cause of the problem described in the chat, fix it with the smallest change, and show how you verified the fix.",
            ),
            TaskPreset(
              id = "plan",
              label = "Plan",
              prompt = "Turn the request in the chat into a short, ordered plan with concrete steps, owners from the selected agents, and blockers. Do not change files.",
            ),
            TaskPreset(
              id = "summarize",
              label = "Summarize",
              prompt = "Summarize the conversation and any task results so far in five bullet points or fewer.",
            ),
            TaskPreset(
              id = "test",
              label = "Write tests",
              prompt = "Add tests for the code discussed in the chat. Run them and report which pass.",
            ),
          ),
      )
  }
}
