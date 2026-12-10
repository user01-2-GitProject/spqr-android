package io.github.user012gitproject.spqr

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.user012gitproject.spqr.data.AppSettings
import io.github.user012gitproject.spqr.ui.chat.ChatScreen
import io.github.user012gitproject.spqr.ui.chat.ChatViewModel

@Composable
fun MainNavigation(container: AppContainer, settings: AppSettings) {
  val chat = viewModel { ChatViewModel(container.chat, container.settings, container.appScope) }
  ChatScreen(chat, settings)
}
