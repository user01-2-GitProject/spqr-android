package io.github.user012gitproject.spqr.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.user012gitproject.spqr.R
import io.github.user012gitproject.spqr.data.AppSettings
import io.github.user012gitproject.spqr.model.Agent

@Composable
internal fun CouncilSettings(
  settings: AppSettings,
  agents: List<Agent>,
  isFixture: Boolean,
  onRomanMode: (Boolean) -> Unit,
  onVisibleAgents: (Set<String>?) -> Unit,
  onDismiss: () -> Unit,
) {
  val all = agents.map { it.id.value }.toSet()
  val visible = settings.visibleAgentIds ?: all
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.settings)) },
    text = {
      Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val roman = stringResource(R.string.roman_mode)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(roman, Modifier.weight(1f))
          Switch(
            checked = settings.romanMode,
            onCheckedChange = onRomanMode,
            modifier = Modifier.semantics { contentDescription = roman },
          )
        }
        HorizontalDivider()
        Text(stringResource(R.string.council_agents), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(if (isFixture) R.string.fixture_roster else R.string.bridge_roster))
        agents.forEach { agent ->
          val id = agent.id.value
          val label = stringResource(R.string.show_agent_in_header, agent.displayName)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(agent.displayName, Modifier.weight(1f))
            Checkbox(
              checked = id in visible,
              onCheckedChange = { checked ->
                onVisibleAgents(if (checked) visible + id else visible - id)
              },
              modifier = Modifier.semantics { contentDescription = label },
            )
          }
        }
        if (settings.visibleAgentIds != null) {
          TextButton(onClick = { onVisibleAgents(null) }) { Text(stringResource(R.string.show_all_agents)) }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
    },
  )
}
