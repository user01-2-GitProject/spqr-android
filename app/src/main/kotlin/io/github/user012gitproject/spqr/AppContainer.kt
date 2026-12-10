package io.github.user012gitproject.spqr

import android.content.Context
import io.github.user012gitproject.spqr.bridge.BridgeClient
import io.github.user012gitproject.spqr.bridge.fixture.FixtureBridgeClient
import io.github.user012gitproject.spqr.data.ChatRepository
import io.github.user012gitproject.spqr.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock

class AppContainer(context: Context, val appScope: CoroutineScope) {
  val settings: SettingsStore = SettingsStore(context)
  val bridge: BridgeClient = FixtureBridgeClient(appScope, Clock.System)
  val chat: ChatRepository = ChatRepository(bridge, appScope)
}
