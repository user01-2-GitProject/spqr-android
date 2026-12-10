package io.github.user012gitproject.spqr.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.user012gitproject.spqr.data.ChatRepository
import io.github.user012gitproject.spqr.data.SettingsStore
import io.github.user012gitproject.spqr.model.OutgoingAttachment
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
  val chat: ChatRepository,
  private val settings: SettingsStore,
  private val appScope: CoroutineScope,
) : ViewModel() {
  private val _draft = MutableStateFlow("")
  val draft = _draft.asStateFlow()
  private val _attachments = MutableStateFlow<List<OutgoingAttachment>>(emptyList())
  val attachments = _attachments.asStateFlow()

  fun addAttachments(items: List<OutgoingAttachment>): Boolean {
    val merged = (_attachments.value + items).distinctBy { it.uri }
    if (merged.size > 4 || merged.any { it.sizeBytes !in 0..10_000_000 }) return false
    _attachments.value = merged
    return true
  }

  fun removeAttachment(item: OutgoingAttachment) {
    _attachments.value = _attachments.value - item
  }

  private val _startupFailed = MutableStateFlow(false)
  val startupFailed = _startupFailed.asStateFlow()

  init {
    start()
  }

  fun start() {
    _startupFailed.value = false
    viewModelScope.launch {
      try {
        chat.start()
      } catch (error: CancellationException) {
        throw error
      } catch (_: Exception) {
        _startupFailed.value = true
      }
    }
  }

  fun mention(agentId: String) {
    val text = _draft.value
    val separator = if (text.isNotEmpty() && !text.last().isWhitespace()) " " else ""
    _draft.value = "$text$separator@$agentId "
  }

  fun setVisibleAgents(ids: Set<String>?) {
    viewModelScope.launch { settings.setVisibleAgents(ids) }
  }

  fun edit(text: String) {
    _draft.value = text
  }

  fun send() {
    val text = _draft.value.trim()
    val files = _attachments.value
    if (text.isEmpty() && files.isEmpty()) return
    _draft.value = ""
    _attachments.value = emptyList()
    appScope.launch { chat.send(text, attachments = files) }
  }

  fun sendEmojiOrText(text: String) {
    appScope.launch { chat.send(text) }
  }

  fun retry(id: String) {
    appScope.launch { chat.retry(id) }
  }

  fun setRomanMode(on: Boolean) {
    viewModelScope.launch { settings.setRomanMode(on, fromSettings = true) }
  }

  fun setProfile(name: String) {
    viewModelScope.launch { settings.setProfile(name.trim(), "initial") }
  }

  fun clearProfile() {
    viewModelScope.launch { settings.clearProfile() }
  }
}
