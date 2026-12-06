package io.github.user012gitproject.spqr

import io.github.user012gitproject.spqr.bridge.BridgeClient
import io.github.user012gitproject.spqr.bridge.fixture.FixtureBridgeClient
import io.github.user012gitproject.spqr.data.ChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock

class AppContainer(appScope: CoroutineScope) {
  val bridge: BridgeClient = FixtureBridgeClient(appScope, Clock.System)
  val chat: ChatRepository = ChatRepository(bridge, appScope)
}
