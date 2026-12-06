package io.github.user012gitproject.spqr.bridge.fixture

import io.github.user012gitproject.spqr.bridge.BridgeException
import io.github.user012gitproject.spqr.model.AgentId
import io.github.user012gitproject.spqr.model.Author
import io.github.user012gitproject.spqr.model.BridgeEvent
import io.github.user012gitproject.spqr.model.ConnectionState
import io.github.user012gitproject.spqr.model.Personality
import io.github.user012gitproject.spqr.model.TaskState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class FixtureBridgeClientTest {
  private val fixedClock =
    object : Clock {
      override fun now(): Instant = Instant.fromEpochSeconds(1_700_000_000L)
    }

  @Test
  fun history_returnsFourEventsInOrder() = runTest {
    val client = FixtureBridgeClient(backgroundScope, fixedClock)
    val history = client.history(0)
    assertEquals(listOf(1L, 2L, 3L, 4L), history.map { it.seq })
    assertTrue(history[0] is BridgeEvent.MessageCreated)
    assertTrue(history[1] is BridgeEvent.MessageCreated)
    assertTrue(history[2] is BridgeEvent.TaskHandoff)
    assertTrue(history[3] is BridgeEvent.AgentTyping)
  }

  @Test
  fun sendMessage_producesTypingReplyAndTypingOffOnVirtualTime() = runTest {
    val client = FixtureBridgeClient(backgroundScope, fixedClock)
    val collected = mutableListOf<BridgeEvent>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      client.events.toList(collected)
    }

    client.connect()
    assertTrue(client.connection.value is ConnectionState.Connected)
    // Drain the initial 2s post-connect reply before testing sendMessage.
    advanceTimeBy(2_001)
    runCurrent()
    collected.clear()

    client.sendMessage("c1", "Hello Claude", emptyList(), null)
    runCurrent()
    assertEquals(1, collected.size)
    assertTrue(collected[0] is BridgeEvent.MessageCreated)

    advanceTimeBy(600)
    runCurrent()
    assertEquals(
      BridgeEvent.AgentTyping(collected[1].seq, AgentId("claude"), true),
      collected[1],
    )

    advanceTimeBy(1_500)
    runCurrent()
    assertEquals(4, collected.size)
    val reply = (collected[2] as BridgeEvent.MessageCreated).message
    assertEquals(Author.AgentAuthor(AgentId("claude")), reply.author)
    assertTrue(reply.text.contains("Got it: \"Hello Claude\""))
    assertEquals(
      BridgeEvent.AgentTyping(collected[3].seq, AgentId("claude"), false),
      collected[3],
    )
  }

  @Test
  fun sendMessage_textContainingFail_throwsBridgeException() = runTest {
    val client = FixtureBridgeClient(backgroundScope, fixedClock)
    try {
      client.sendMessage("c1", "please fail now", emptyList(), null)
      fail("Expected BridgeException")
    } catch (e: BridgeException) {
      assertEquals("network", e.code)
    }
  }

  @Test
  fun assignTask_emitsCreatedRunningHandoffsAndSucceeded() = runTest {
    val client = FixtureBridgeClient(backgroundScope, fixedClock)
    val collected = mutableListOf<BridgeEvent>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      client.events.toList(collected)
    }

    val task =
      client.assignTask(
        clientTaskId = "t1",
        general = AgentId("claude"),
        legionaries = listOf(AgentId("codex"), AgentId("gemini")),
        presetId = "review",
        personality = Personality.Off,
      )
    runCurrent()
    assertEquals(1, task.number)
    assertTrue(collected[0] is BridgeEvent.TaskCreated)

    advanceTimeBy(500)
    runCurrent()
    assertEquals(TaskState.Running, (collected[1] as BridgeEvent.TaskStatusChanged).state)

    advanceTimeBy(500)
    runCurrent()
    assertEquals(AgentId("codex"), (collected[2] as BridgeEvent.TaskHandoff).to)
    assertEquals(AgentId("gemini"), (collected[3] as BridgeEvent.TaskHandoff).to)

    advanceTimeBy(3_000)
    runCurrent()
    val done = collected[4] as BridgeEvent.TaskStatusChanged
    assertEquals(TaskState.Succeeded, done.state)
    assertEquals("Sample result", done.detail)
  }
}
