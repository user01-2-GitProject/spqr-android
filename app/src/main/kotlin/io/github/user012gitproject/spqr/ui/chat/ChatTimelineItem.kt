package io.github.user012gitproject.spqr.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import android.text.format.Formatter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.user012gitproject.spqr.R
import io.github.user012gitproject.spqr.model.*

@Composable
internal fun ChatTimelineItem(
  item: TimelineItem,
  agents: List<Agent>,
  myName: String,
  roman: Boolean,
  maxWidth: Dp,
  onRetry: (String) -> Unit,
) {
  val agentName: (AgentId) -> String = { id ->
    agents.firstOrNull { it.id == id }?.displayName ?: id.value
  }
  val bridge = stringResource(R.string.bridge)
  val authorName: (Author) -> String = { author ->
    when (author) {
      Author.Me -> myName
      Author.Bridge -> bridge
      is Author.AgentAuthor -> agentName(author.id)
    }
  }
  when (item) {
    is TimelineItem.Message -> {
      val message = item.message
      val mine = message.author == Author.Me
      Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
      ) {
        Surface(
          modifier = Modifier.widthIn(max = maxWidth),
          color = if (mine) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Column(Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text(authorName(message.author), style = MaterialTheme.typography.labelSmall)
            if (message.text.isNotEmpty()) Text(message.text, style = MaterialTheme.typography.bodyMedium)
            val context = LocalContext.current
            message.attachments.forEach { attachment ->
              val size = Formatter.formatShortFileSize(context, attachment.sizeBytes)
              Text(
                stringResource(R.string.attachment_label, attachment.fileName, size),
                style = MaterialTheme.typography.labelMedium,
              )
            }
            if (message.delivery == Delivery.Pending) {
              Text(stringResource(R.string.sending), style = MaterialTheme.typography.labelSmall)
            }
          }
        }
        val id = message.clientMsgId
        if (message.delivery == Delivery.Failed && id != null) {
          TextButton(onClick = { onRetry(id) }) {
            Text(stringResource(R.string.message_retry), color = MaterialTheme.colorScheme.error)
          }
        }
      }
    }
    is TimelineItem.TaskEvent -> {
      val number = if (roman) item.taskNumber.toRoman() else item.taskNumber.toString()
      val text = when (val kind = item.kind) {
        is TaskEventKind.Assigned -> stringResource(
          R.string.task_assigned, authorName(kind.by), number, agentName(kind.general),
          kind.legionaries.joinToString(transform = agentName), kind.presetLabel,
        )
        is TaskEventKind.Handoff -> stringResource(
          R.string.task_handoff, agentName(kind.from), kind.summary, agentName(kind.to),
        )
        is TaskEventKind.StatusChanged -> {
          val status = stringResource(
            when (kind.state) {
              TaskState.Queued -> R.string.task_queued
              TaskState.Running -> R.string.task_running
              TaskState.Succeeded -> R.string.task_succeeded
              TaskState.Failed -> R.string.task_failed
              TaskState.Cancelled -> R.string.task_cancelled
              TaskState.TimedOut -> R.string.task_timeout
              TaskState.Interrupted -> R.string.task_interrupted
            },
          )
          val detail = kind.detail
          if (detail.isNullOrBlank()) stringResource(R.string.task_status, number, status)
          else stringResource(R.string.task_status_detail, number, status, detail)
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("↳", Modifier.clearAndSetSemantics { }, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}
