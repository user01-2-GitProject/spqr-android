package io.github.user012gitproject.spqr.ui.chat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.user012gitproject.spqr.R
import io.github.user012gitproject.spqr.data.AppSettings
import io.github.user012gitproject.spqr.model.*
import io.github.user012gitproject.spqr.ui.task.TaskSheet
import io.github.user012gitproject.spqr.ui.theme.LocalSpqrStyle
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(viewModel: ChatViewModel, settings: AppSettings) {
  val agents by viewModel.chat.agents.collectAsStateWithLifecycle()
  val timeline by viewModel.chat.timeline.collectAsStateWithLifecycle()
  val connection by viewModel.chat.connection.collectAsStateWithLifecycle()
  val startupFailed by viewModel.startupFailed.collectAsStateWithLifecycle()
  val draft by viewModel.draft.collectAsStateWithLifecycle()
  val attachments by viewModel.attachments.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()
  val list = rememberLazyListState()
  var followLatest by remember { mutableStateOf(true) }
  var showNewMessages by remember { mutableStateOf(false) }
  var sheet by rememberSaveable { mutableStateOf<String?>(null) }
  var agentId by rememberSaveable { mutableStateOf<String?>(null) }
  val visibleAgents = agents.filter { settings.visibleAgentIds?.contains(it.id.value) != false }
  val typing = visibleAgents.filter { it.status == AgentStatus.Typing }
  val myName = settings.profileName.ifBlank { stringResource(R.string.you) }
  val connected = connection is ConnectionState.Connected && !startupFailed
  val typingLine = when (typing.size) {
    0 -> null
    1 -> stringResource(R.string.one_typing, typing[0].displayName)
    2 -> stringResource(R.string.two_typing, typing[0].displayName, typing[1].displayName)
    else -> stringResource(R.string.many_typing, typing.size)
  }
  val latestKey = timeline.lastOrNull()?.key
  val itemCount = timeline.size + if (typingLine == null) 0 else 1

  LaunchedEffect(list) {
    snapshotFlow {
      val info = list.layoutInfo
      val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
      if (list.isScrollInProgress) lastVisible >= info.totalItemsCount - 2 else null
    }.collect { nearEnd ->
      if (nearEnd != null) {
        followLatest = nearEnd
        if (nearEnd) showNewMessages = false
      }
    }
  }
  LaunchedEffect(latestKey, typingLine) {
    if (itemCount > 0 && followLatest) list.scrollToItem(itemCount - 1)
    else if (latestKey != null) showNewMessages = true
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      ChatComposer(
        draft = draft,
        attachments = attachments,
        onAddAttachments = viewModel::addAttachments,
        onRemoveAttachment = viewModel::removeAttachment,
        connected = connected,
        hasProfile = settings.profileName.isNotBlank(),
        onDraftChange = viewModel::edit,
        onSend = viewModel::send,
        onEmoji = viewModel::sendEmojiOrText,
        onProfile = { sheet = if (settings.profileName.isBlank()) "profile" else "logout" },
      )
    },
  ) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      if ((connection as? ConnectionState.Connected)?.isFixture == true) {
        Text(
          stringResource(R.string.sample_data),
          Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(12.dp),
      ) {
        items(visibleAgents, key = { it.id.value }) { agent ->
          AgentPortrait(agent) { agentId = agent.id.value }
        }
      }
      HorizontalDivider()
      Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        ChatRail(myName) { sheet = it }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
          Text(
            stringResource(R.string.app_name),
            Modifier.align(Alignment.Center).clearAndSetSemantics { },
            style = LocalSpqrStyle.current.watermark,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
          )
          if (!connected && timeline.isEmpty()) {
            if (startupFailed) {
              TextButton(onClick = viewModel::start, modifier = Modifier.align(Alignment.Center)) {
                Text(stringResource(R.string.retry_chat))
              }
            } else {
              Text(
                stringResource(R.string.connecting_chat),
                Modifier.align(Alignment.Center).padding(12.dp),
              )
            }
          }
          val bubbleWidth = maxWidth * 0.85f
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
          ) {
            items(timeline, key = { it.key }) { item ->
              ChatTimelineItem(item, agents, myName, settings.romanMode, bubbleWidth, viewModel::retry)
            }
            if (typingLine != null) {
              item(key = "typing") {
                Text(
                  typingLine,
                  Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          if (showNewMessages) {
            FilledTonalButton(
              onClick = {
                followLatest = true
                showNewMessages = false
                scope.launch { if (itemCount > 0) list.scrollToItem(itemCount - 1) }
              },
              modifier = Modifier.align(Alignment.BottomCenter),
            ) {
              Text(stringResource(R.string.new_messages))
            }
          }
        }
      }
    }
  }

  val selected = agents.firstOrNull { it.id.value == agentId }
  if (selected != null) {
    AlertDialog(
      onDismissRequest = { agentId = null },
      title = { Text(selected.displayName) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(agentStatus(selected.status))
          val task = timeline.filterIsInstance<TimelineItem.TaskEvent>()
            .lastOrNull { it.taskId == selected.currentTaskId && it.taskNumber > 0 }
          if (task != null) {
            val number = if (settings.romanMode) task.taskNumber.toRoman() else task.taskNumber.toString()
            Text(stringResource(R.string.current_task, number))
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { viewModel.mention(selected.id.value); agentId = null }) {
          Text(stringResource(R.string.mention_agent))
        }
      },
      dismissButton = {
        TextButton(onClick = { agentId = null }) { Text(stringResource(R.string.close)) }
      },
    )
  }
  when (sheet) {
    "task" -> TaskSheet(viewModel.chat, agents) { sheet = null }
    "profile" -> ProfileDialog(settings.profileName, onDismiss = { sheet = null }) {
      viewModel.setProfile(it)
      sheet = null
    }
    "logout" -> AlertDialog(
      onDismissRequest = { sheet = null },
      title = { Text(stringResource(R.string.log_out)) },
      text = { Text(stringResource(R.string.logout_caption)) },
      confirmButton = {
        TextButton(onClick = { viewModel.clearProfile(); sheet = null }) {
          Text(stringResource(R.string.log_out))
        }
      },
      dismissButton = {
        TextButton(onClick = { sheet = null }) { Text(stringResource(R.string.cancel)) }
      },
    )
    "settings" -> CouncilSettings(
      settings = settings,
      agents = agents,
      isFixture = (connection as? ConnectionState.Connected)?.isFixture == true,
      onRomanMode = viewModel::setRomanMode,
      onVisibleAgents = viewModel::setVisibleAgents,
      onDismiss = { sheet = null },
    )
    "export" -> AlertDialog(
      onDismissRequest = { sheet = null },
      title = { Text(stringResource(R.string.export_chat)) },
      text = { Text(stringResource(R.string.export_unavailable)) },
      confirmButton = {
        TextButton(onClick = { sheet = null }) { Text(stringResource(R.string.close)) }
      },
    )
  }
}

@Composable
private fun AgentPortrait(agent: Agent, onClick: () -> Unit) {
  val status = agentStatus(agent.status)
  val active = agent.status == AgentStatus.Typing || agent.status == AgentStatus.Working
  OutlinedCard(
    onClick = onClick,
    modifier = Modifier.widthIn(min = 52.dp, max = 112.dp).semantics { stateDescription = status },
    colors = CardDefaults.outlinedCardColors(
      containerColor = if (active) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceContainer,
    ),
  ) {
    Column(
      Modifier.heightIn(min = 52.dp).padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      val mark = when (agent.iconKey) {
        "terminal" -> ">_"
        "asterisk" -> "✳"
        "sparkles" -> "✦"
        else -> agent.displayName.take(1)
      }
      Text(mark, Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleMedium)
      Text(agent.displayName, style = MaterialTheme.typography.labelSmall)
    }
  }
}

@Composable
private fun agentStatus(status: AgentStatus): String = stringResource(
  when (status) {
    AgentStatus.Idle -> R.string.agent_idle
    AgentStatus.Typing -> R.string.agent_typing
    AgentStatus.Working -> R.string.agent_working
    AgentStatus.Offline -> R.string.agent_offline
  },
)

@Composable
private fun ChatRail(myName: String, onTool: (String) -> Unit) {
  val roman = LocalSpqrStyle.current.roman
  val divider = MaterialTheme.colorScheme.outline
  Row(Modifier.padding(start = 4.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
    Column {
      val labels = listOf(
        Triple("task", "≡", R.string.assign_task),
        Triple("export", "↓", R.string.export_chat),
        Triple("settings", "⚙", R.string.settings),
        Triple("profile", myName.take(1), R.string.profile),
      )
      labels.forEach { (key, glyph, res) ->
        val label = stringResource(res)
        IconButton(
          onClick = { onTool(key) },
          modifier = Modifier.size(48.dp).semantics { contentDescription = label },
        ) {
          Text(glyph, Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleLarge)
        }
      }
    }
    Canvas(Modifier.width(7.dp).height(164.dp)) {
      drawLine(divider, Offset(center.x, 0f), Offset(center.x, size.height), 1.dp.toPx())
      if (roman) {
        val tip = Path().apply {
          moveTo(center.x, 0f)
          lineTo(size.width, 10.dp.toPx())
          lineTo(center.x, 15.dp.toPx())
          lineTo(0f, 10.dp.toPx())
          close()
        }
        drawPath(tip, divider)
      }
    }
  }
}

@Composable
private fun ProfileDialog(name: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
  var value by rememberSaveable { mutableStateOf(name) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.profile)) },
    text = {
      OutlinedTextField(value, { value = it }, label = { Text(stringResource(R.string.profile_name)) },
        singleLine = true)
    },
    confirmButton = {
      TextButton(enabled = value.isNotBlank(), onClick = { onSave(value) }) {
        Text(stringResource(R.string.save))
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
  )
}
