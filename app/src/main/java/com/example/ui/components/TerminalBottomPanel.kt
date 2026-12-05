package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.database.ExecutionHistoryEntity
import com.example.model.DiagnosticSeverity
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.example.model.ProblemDiagnostic
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCodeNovaColors

@Composable
fun TerminalBottomPanel(
  executionResponse: ExecutionResponse,
  executionStatus: ExecutionStatus,
  problems: List<ProblemDiagnostic>,
  history: List<ExecutionHistoryEntity>,
  stdinText: String,
  onStdinChange: (String) -> Unit,
  onClearOutput: () -> Unit,
  onRunWithInput: () -> Unit,
  isExpandedHeight: Boolean,
  onToggleExpandHeight: () -> Unit,
  onCollapsePanel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  val clipboard = LocalClipboardManager.current
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("Output", "Terminal", "Problems (${problems.size})", "Debug Console")

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(ext.panelBg)
        .border(1.dp, ext.border),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier.weight(1f),
        containerColor = ext.panelBg,
      ) {
        tabs.forEachIndexed { idx, title ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(title, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier.testTag("bottom_tab_$idx"),
          )
        }
      }
      IconButton(
        onClick = {
          val text =
            buildString {
              if (executionResponse.stdout.isNotBlank()) appendLine(executionResponse.stdout)
              if (executionResponse.stderr.isNotBlank()) appendLine(executionResponse.stderr)
            }.trim()
          if (text.isNotEmpty()) clipboard.setText(AnnotatedString(text))
        },
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Output", modifier = Modifier.size(18.dp))
      }
      IconButton(
        onClick = onClearOutput,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_output_btn"),
      ) {
        Icon(Icons.Default.ClearAll, contentDescription = "Clear Output", modifier = Modifier.size(18.dp))
      }
      IconButton(
        onClick = onToggleExpandHeight,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          if (isExpandedHeight) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
          contentDescription = "Resize Panel",
        )
      }
      IconButton(
        onClick = onCollapsePanel,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Default.ExpandMore, contentDescription = "Hide Terminal")
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(10.dp)) {
      when (selectedTab) {
        0 -> OutputTabContent(executionResponse, executionStatus)
        1 ->
          TerminalTabContent(
            stdinText = stdinText,
            onStdinChange = onStdinChange,
            onRunWithInput = onRunWithInput,
            history = history,
          )
        2 -> ProblemsTabContent(problems)
        3 -> DebugConsoleContent(executionResponse, executionStatus)
      }
    }
  }
}

@Composable
private fun OutputTabContent(
  response: ExecutionResponse,
  status: ExecutionStatus,
) {
  val ext = LocalCodeNovaColors.current
  Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val badgeColor =
        when (status) {
          ExecutionStatus.SUCCESS -> ext.success
          ExecutionStatus.ERROR, ExecutionStatus.TIMEOUT, ExecutionStatus.UNAVAILABLE ->
            MaterialTheme.colorScheme.error
          else -> MaterialTheme.colorScheme.primary
        }
      AssistChip(
        onClick = {},
        label = { Text(status.label, color = badgeColor, style = MaterialTheme.typography.labelSmall) },
      )
      if (response.runtimeLabel.isNotBlank()) {
        Text(
          text = response.runtimeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (response.durationMs > 0) {
        Text(
          text = "${response.durationMs} ms",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }

    val html = response.htmlPreviewContent
    if (!html.isNullOrBlank()) {
      SandboxHtmlPreview(
        htmlContent = html,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    } else if (response.sqlColumns.isNotEmpty()) {
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
            .border(1.dp, ext.border, MaterialTheme.shapes.small)
            .padding(8.dp),
      ) {
        Row(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant).padding(6.dp)) {
          response.sqlColumns.forEach { col ->
            Text(
              text = col,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.width(120.dp),
            )
          }
        }
        response.sqlRows.forEach { row ->
          Row(modifier = Modifier.padding(6.dp)) {
            row.forEach { cell ->
              Text(
                text = cell,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(120.dp),
              )
            }
          }
        }
      }
    } else {
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(ext.editorBg, MaterialTheme.shapes.small)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (response.stdout.isBlank() && response.stderr.isBlank()) {
          Text(
            text = "Run your code to inspect live output, SQL tables, or sandboxed HTML previews.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (response.stdout.isNotBlank()) {
          Text(
            text = response.stdout,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("terminal_stdout"),
          )
        }
        if (response.stderr.isNotBlank()) {
          Text(
            text = response.stderr,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("terminal_stderr"),
          )
        }
      }
    }
  }
}

@Composable
private fun TerminalTabContent(
  stdinText: String,
  onStdinChange: (String) -> Unit,
  onRunWithInput: () -> Unit,
  history: List<ExecutionHistoryEntity>,
) {
  Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = stdinText,
        onValueChange = onStdinChange,
        label = { Text("Program stdin (one line per prompt)") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = onRunWithInput,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = "Run with stdin")
      }
    }
    Text("Execution History", style = MaterialTheme.typography.labelLarge)
    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      items(history, key = { it.id }) { item ->
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
              .padding(8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${item.fileName} (${item.languageId}) • ${item.status}",
              style = MaterialTheme.typography.labelLarge,
            )
            Text(
              text = item.outputPreview.ifBlank { item.runtimeLabel },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
            )
          }
          Text(
            text = "${item.durationMs} ms",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun ProblemsTabContent(problems: List<ProblemDiagnostic>) {
  if (problems.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text(
        "No syntax or delimiter issues detected in the active file.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  } else {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      items(problems) { diag ->
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
              .padding(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector =
              when (diag.severity) {
                DiagnosticSeverity.ERROR -> Icons.Default.ErrorOutline
                DiagnosticSeverity.WARNING -> Icons.Default.WarningAmber
                DiagnosticSeverity.INFO -> Icons.Default.Info
              },
            contentDescription = diag.severity.name,
            tint =
              when (diag.severity) {
                DiagnosticSeverity.ERROR -> MaterialTheme.colorScheme.error
                DiagnosticSeverity.WARNING -> LocalCodeNovaColors.current.warning
                DiagnosticSeverity.INFO -> MaterialTheme.colorScheme.primary
              },
            modifier = Modifier.size(18.dp),
          )
          Column {
            Text(diag.message, style = MaterialTheme.typography.bodyMedium)
            Text(
              "${diag.filePath} • Line ${diag.line}, Col ${diag.column}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DebugConsoleContent(
  response: ExecutionResponse,
  status: ExecutionStatus,
) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text("Execution State: ${status.label}", style = MaterialTheme.typography.labelLarge)
    Text(
      "Runtime Adapter: ${response.runtimeLabel.ifBlank { "Idle" }}",
      style = MaterialTheme.typography.bodyMedium,
    )
    Text(
      "Compilation / Parse Status: ${response.compilationStatus.ifBlank { "N/A" }}",
      style = MaterialTheme.typography.bodyMedium,
    )
    Text(
      "Exit Code: ${response.exitCode ?: "N/A"} | Duration: ${response.durationMs} ms",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
