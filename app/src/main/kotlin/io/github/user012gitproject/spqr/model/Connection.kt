package io.github.user012gitproject.spqr.model

import kotlin.time.Instant

sealed interface ConnectionState {
  data object Unpaired : ConnectionState
  data object Connecting : ConnectionState
  data class Connected(val bridgeName: String, val isFixture: Boolean) : ConnectionState
  data class Offline(val reason: String, val nextRetryAt: Instant?) : ConnectionState
  data object Unauthorized : ConnectionState
}
