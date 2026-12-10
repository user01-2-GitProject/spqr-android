package io.github.user012gitproject.spqr.bridge.http

import io.github.user012gitproject.spqr.bridge.http.dto.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

internal fun fixture(name: String): String = requireNotNull(
  ContractFixturesTest::class.java.getResourceAsStream("/phone-v1/$name.json"),
).bufferedReader().use { it.readText() }

class ContractFixturesTest {
  private inline fun <reified T> decode(vararg names: String) {
    for (name in names) phoneJson.decodeFromString<T>(fixture(name))
  }

  @Test fun everyGoldenFixtureHasADecoder() {
    decode<HelloDto>("hello.response")
    decode<PairRequest>("pair.request")
    decode<PairResponse>("pair.response")
    decode<MeDto>("me.response")
    decode<AgentDto>("object.agent")
    decode<AgentsResponse>("agents.response")
    decode<PresetDto>("object.preset")
    decode<PresetsResponse>("presets.response")
    decode<AuthorDto>("object.author.owner", "object.author.agent", "object.author.bridge")
    decode<AttachmentDto>("object.attachment")
    decode<AttachmentResponse>("attachments.response")
    decode<MessageDto>("object.message")
    decode<MessageRequest>("messages.request")
    decode<MessageResponse>("messages.response")
    decode<TaskDto>("object.task")
    decode<TaskRequest>("tasks.request")
    decode<TaskResponse>("tasks.response", "tasks.cancel.response")
    decode<ErrorResponse>("error.unknown_agent")
    decode<EventsResponse>("events.response")
    decode<EventEnvelopeDto>("event.message.created", "event.agent.typing", "event.agent.status",
      "event.task.created", "event.task.status", "event.task.handoff", "event.unknown")
  }

  private inline fun <reified T> roundTrip(name: String) {
    val raw = fixture(name)
    assertEquals(phoneJson.parseToJsonElement(raw),
      phoneJson.parseToJsonElement(phoneJson.encodeToString(phoneJson.decodeFromString<T>(raw))))
  }

  @Test fun requestsRoundTrip() {
    roundTrip<PairRequest>("pair.request")
    roundTrip<MessageRequest>("messages.request")
    roundTrip<TaskRequest>("tasks.request")
  }

  @Test fun unknownFieldsAndEventsRemainForwardCompatible() {
    val o = phoneJson.parseToJsonElement(fixture("hello.response")).jsonObject
    val expanded = JsonObject(o + ("future_field" to JsonPrimitive(true)))
    assertEquals("br_fixture", phoneJson.decodeFromString<HelloDto>(expanded.toString()).bridgeId)
    assertNull(phoneJson.decodeFromString<EventEnvelopeDto>(fixture("event.unknown")).toModel("dev_fixture"))
  }
}
