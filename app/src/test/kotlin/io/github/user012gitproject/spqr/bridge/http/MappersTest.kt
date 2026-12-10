package io.github.user012gitproject.spqr.bridge.http

import io.github.user012gitproject.spqr.bridge.http.dto.*
import io.github.user012gitproject.spqr.model.*
import org.junit.Assert.*
import org.junit.Test

class MappersTest {
  private fun event(name: String, id: String = "dev_fixture"): BridgeEvent? =
    phoneJson.decodeFromString<EventEnvelopeDto>(fixture("event.$name")).toModel(id)

  @Test fun eventPayloadsMapToDomainBehaviors() {
    val mine = event("message.created") as BridgeEvent.MessageCreated
    assertEquals(Author.Me, mine.message.author)
    assertEquals(mine.seq, mine.message.seq)
    assertEquals("notes.pdf", mine.message.attachments.single().fileName)
    assertEquals(BridgeEvent.AgentTyping(2, AgentId("claude"), true), event("agent.typing"))
    assertEquals(BridgeEvent.AgentStatusChanged(3, AgentId("claude"), AgentStatus.Working, "t_1"), event("agent.status"))
    val created = event("task.created") as BridgeEvent.TaskCreated
    assertEquals(Author.Me, created.assignedBy)
    assertEquals("Review", created.presetLabel)
    assertEquals(12, created.task.number)
    assertEquals(BridgeEvent.TaskStatusChanged(5, "t_1", TaskState.Running, null), event("task.status"))
    assertEquals(BridgeEvent.TaskHandoff(6, "t_1", "t_2", AgentId("claude"), AgentId("codex"), "Review fixture notes"), event("task.handoff"))
  }

  @Test fun anotherPhoneIsNotMisattributedToMe() {
    val other = (event("message.created", "dev_other") as BridgeEvent.MessageCreated).message
    assertEquals(Author.Bridge, other.author)
    assertEquals("Jimmy", other.remoteOwnerName)
    val assignment = event("task.created", "dev_other") as BridgeEvent.TaskCreated
    assertEquals("Jimmy", assignment.remoteOwnerName)
  }

  @Test fun unknownStatusesUseConservativeDefaults() {
    val a = phoneJson.decodeFromString<AgentDto>(fixture("object.agent"))
    val t = phoneJson.decodeFromString<TaskDto>(fixture("object.task"))
    assertEquals(AgentStatus.Offline, a.copy(status = "future").toModel().status)
    assertEquals(TaskState.Interrupted, t.copy(state = "future").toModel().state)
  }
}
