package io.github.user012gitproject.spqr.ui.chat

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import io.github.user012gitproject.spqr.R
import io.github.user012gitproject.spqr.model.OutgoingAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ChatComposer(
  draft: String,
  attachments: List<OutgoingAttachment>,
  onAddAttachments: (List<OutgoingAttachment>) -> Boolean,
  onRemoveAttachment: (OutgoingAttachment) -> Unit,
  connected: Boolean,
  hasProfile: Boolean,
  onDraftChange: (String) -> Unit,
  onSend: () -> Unit,
  onEmoji: (String) -> Unit,
  onProfile: () -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  var attachmentError by remember { mutableStateOf(false) }
  val resolver = LocalContext.current.contentResolver
  val scope = rememberCoroutineScope()
  val onPicked: (List<Uri>) -> Unit = { uris ->
    if (uris.isNotEmpty()) {
      scope.launch {
        val files = withContext(Dispatchers.IO) { uris.mapNotNull { resolver.describe(it) } }
        attachmentError = files.size != uris.size || !onAddAttachments(files)
      }
    }
  }
  val files = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments(), onPicked)
  val photos = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4), onPicked)
  Surface {
    Column(Modifier.imePadding().navigationBarsPadding()) {
      HorizontalDivider()
      if (attachments.isNotEmpty()) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(attachments, key = { it.uri }) { file ->
            val label = stringResource(R.string.remove_attachment, file.fileName)
            InputChip(
              selected = false,
              onClick = { onRemoveAttachment(file); attachmentError = false },
              label = { Text(file.fileName, maxLines = 1) },
              trailingIcon = { Text("×", Modifier.clearAndSetSemantics { }) },
              modifier = Modifier.widthIn(max = 220.dp).semantics { contentDescription = label },
            )
          }
        }
      }
      if (attachmentError) {
        Text(
          stringResource(R.string.attachment_error),
          Modifier.padding(horizontal = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }
      Row(
        Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box {
          val optionsLabel = stringResource(R.string.message_options)
          val expandedLabel = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
          OutlinedIconButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.size(48.dp).semantics {
              contentDescription = optionsLabel
              stateDescription = expandedLabel
            },
          ) {
            Text("+", Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleLarge)
          }
          DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            properties = PopupProperties(focusable = true),
          ) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.add_file)) },
              onClick = {
                expanded = false
                files.launch(arrayOf("text/*", "application/pdf", "application/json"))
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.add_image)) },
              onClick = {
                expanded = false
                photos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(if (hasProfile) R.string.log_out else R.string.log_in)) },
              onClick = { expanded = false; onProfile() },
            )
            Row {
              val emojis = listOf(
                "👍" to R.string.thumbs_up, "👎" to R.string.thumbs_down,
                "❤️" to R.string.heart, "🎉" to R.string.party_popper,
              )
              emojis.forEach { (emoji, res) ->
                val label = stringResource(res)
                IconButton(
                  enabled = connected,
                  onClick = { expanded = false; onEmoji(emoji) },
                  modifier = Modifier.size(48.dp).semantics { contentDescription = label },
                ) {
                  Text(emoji, Modifier.clearAndSetSemantics { })
                }
              }
            }
          }
        }
        OutlinedTextField(
          value = draft,
          onValueChange = onDraftChange,
          modifier = Modifier.weight(1f),
          placeholder = { Text(stringResource(R.string.message_group)) },
          maxLines = 5,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        FilledTonalButton(
          onClick = { onSend(); attachmentError = false },
          enabled = connected && (draft.isNotBlank() || attachments.isNotEmpty()),
          modifier = Modifier.heightIn(min = 48.dp),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Text(stringResource(R.string.send))
        }
      }
    }
  }
}

private fun ContentResolver.describe(uri: Uri): OutgoingAttachment? = runCatching {
  query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
    ?.use { cursor ->
      if (!cursor.moveToFirst()) return@use null
      val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
      if (nameIndex < 0 || sizeIndex < 0 || cursor.isNull(sizeIndex)) return@use null
      val name = cursor.getString(nameIndex) ?: return@use null
      OutgoingAttachment(uri.toString(), name, getType(uri) ?: "application/octet-stream", cursor.getLong(sizeIndex))
    }
}.getOrNull()
