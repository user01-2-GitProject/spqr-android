package io.github.user012gitproject.spqr.ui.task

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import io.github.user012gitproject.spqr.R
import io.github.user012gitproject.spqr.data.ChatRepository
import io.github.user012gitproject.spqr.model.Agent
import io.github.user012gitproject.spqr.model.AgentStatus
import io.github.user012gitproject.spqr.model.Personality
import io.github.user012gitproject.spqr.model.TaskPreset
import io.github.user012gitproject.spqr.ui.theme.LocalSpqrStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun TaskSheet(chat: ChatRepository, agents: List<Agent>, onDismiss: () -> Unit) {
  var selection by remember { mutableStateOf(TaskSelection()) }
  var presets by remember { mutableStateOf<List<TaskPreset>?>(null) }
  var preset by remember { mutableStateOf<String?>(null) }
  var personality by remember { mutableStateOf(Personality.Off) }
  var submitting by remember { mutableStateOf(false) }
  var loadingAttempt by remember { mutableIntStateOf(0) }
  var loadFailed by remember { mutableStateOf(false) }
  var assignFailed by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()
  LaunchedEffect(chat, loadingAttempt) {
    loadFailed = false
    try {
      presets = chat.presets()
    } catch (error: CancellationException) {
      throw error
    } catch (_: Exception) {
      loadFailed = true
    }
  }
  val available = agents.filter { it.status != AgentStatus.Offline }.map { it.id }.toSet()
  val general = agents.firstOrNull { it.id == selection.general && it.id in available }
  val missing = when {
    general == null -> R.string.pick_general
    selection.legionaries.none { it in available } -> R.string.pick_legionary
    preset == null -> R.string.pick_preset
    else -> null
  }

  ModalBottomSheet(
    onDismissRequest = { if (!submitting) onDismiss() },
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    LazyVerticalGrid(
      columns = GridCells.Adaptive(96.dp),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
        Text(stringResource(R.string.assign_task), style = MaterialTheme.typography.headlineSmall)
      }
      items(agents, key = { it.id.value }) { agent ->
        val role = when (agent.id) {
          selection.general -> R.string.general
          in selection.legionaries -> R.string.legionary
          else -> R.string.unselected
        }
        TaskPortrait(agent, role, !submitting && agent.id in available) {
          selection = selection.toggle(agent.id)
        }
      }
      item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(stringResource(R.string.presets), style = MaterialTheme.typography.titleMedium)
          when {
            loadFailed -> TextButton(onClick = { loadingAttempt++ }) {
              Text(stringResource(R.string.retry_presets))
            }
            presets == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            presets.orEmpty().isEmpty() -> Text(stringResource(R.string.no_presets))
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.orEmpty().forEach { option ->
              FilterChip(
                selected = option.id == preset,
                onClick = { preset = option.id },
                label = { Text(option.label) },
                enabled = !submitting,
              )
            }
          }
          Text(stringResource(R.string.personality), style = MaterialTheme.typography.titleMedium)
          val personalities = listOf(
            Personality.Off to R.string.personality_off,
            Personality.Cicero to R.string.personality_cicero,
            Personality.Agrippa to R.string.personality_agrippa,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            personalities.forEach { (option, label) ->
              FilterChip(
                selected = option == personality,
                onClick = { personality = option },
                label = { Text(stringResource(label)) },
                enabled = !submitting,
              )
            }
          }
          if (personality != Personality.Off && general != null) {
            val name = stringResource(personalities.first { it.first == personality }.second)
            Text(stringResource(R.string.personality_caption, general.displayName, name))
          }
          if (missing != null) Text(stringResource(missing))
          if (assignFailed) {
            Text(stringResource(R.string.assign_failed), color = MaterialTheme.colorScheme.error)
          }
          Button(
            enabled = !submitting && missing == null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            onClick = {
              val leader = general?.id ?: return@Button
              val selectedPreset = preset ?: return@Button
              submitting = true
              assignFailed = false
              scope.launch {
                try {
                  chat.assign(leader, selection.legionaries.filter { it in available }, selectedPreset, personality)
                  onDismiss()
                } catch (error: CancellationException) {
                  throw error
                } catch (_: Exception) {
                  assignFailed = true
                } finally {
                  submitting = false
                }
              }
            },
          ) {
            Text(stringResource(if (submitting) R.string.assigning else R.string.assign))
          }
        }
      }
    }
  }
}

@Composable
private fun TaskPortrait(agent: Agent, @androidx.annotation.StringRes role: Int, enabled: Boolean, onClick: () -> Unit) {
  val style = LocalSpqrStyle.current
  val selected = role != R.string.unselected
  val description = stringResource(role)
  val scale = when (role) {
    R.string.general -> 1.25f
    R.string.legionary -> 1.1f
    else -> 1f
  }
  OutlinedCard(
    onClick = onClick,
    enabled = enabled,
    border = BorderStroke(
      1.dp,
      when (role) {
        R.string.general -> style.generalGlow
        R.string.legionary -> style.legionaryGlow
        else -> MaterialTheme.colorScheme.outlineVariant
      },
    ),
    colors = CardDefaults.outlinedCardColors(
      containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceContainer,
    ),
    modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp).semantics {
      stateDescription = description
      this.selected = selected
    },
  ) {
    Column(
      Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      val marker = when (role) {
        R.string.general -> "❧"
        R.string.legionary -> "⚔"
        else -> " "
      }
      Text(marker, Modifier.clearAndSetSemantics { })
      Text(agent.displayName.take(1), Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        style = MaterialTheme.typography.titleLarge)
      Text(agent.displayName, style = MaterialTheme.typography.labelMedium)
    }
  }
}
