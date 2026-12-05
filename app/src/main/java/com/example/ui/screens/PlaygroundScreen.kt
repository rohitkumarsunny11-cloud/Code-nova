package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.config.LanguageRegistry
import com.example.model.EditorSettings
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.example.ui.components.CodeEditorPane
import com.example.ui.components.TerminalBottomPanel
import com.example.utils.CodeDiagnostics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
  languageId: String,
  code: String,
  status: ExecutionStatus,
  response: ExecutionResponse,
  settings: EditorSettings,
  stdinText: String,
  onBack: () -> Unit,
  onSelectLanguage: (String) -> Unit,
  onCodeChange: (String) -> Unit,
  onStdinChange: (String) -> Unit,
  onRun: () -> Unit,
  onStop: () -> Unit,
  onClearOutput: () -> Unit,
  onSaveAsProject: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lang = LanguageRegistry.getById(languageId)
  var langMenuOpen by remember { mutableStateOf(false) }
  var findReplaceOpen by remember { mutableStateOf(false) }
  var showSaveDialog by remember { mutableStateOf(false) }
  var panelExpanded by remember { mutableStateOf(false) }
  var panelVisible by remember { mutableStateOf(true) }
  val problems = remember(code, languageId) { CodeDiagnostics.analyze(lang.defaultFilename, code, languageId) }

  Scaffold(
    modifier = modifier.fillMaxSize().imePadding(),
    topBar = {
      TopAppBar(
        title = {
          Box {
            OutlinedButton(
              onClick = { langMenuOpen = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("playground_lang_picker"),
            ) {
              Text(lang.displayName)
              Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose Language")
            }
            DropdownMenu(expanded = langMenuOpen, onDismissRequest = { langMenuOpen = false }) {
              LanguageRegistry.languages.forEach { opt ->
                DropdownMenuItem(
                  text = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text(opt.displayName)
                      Text(
                        if (opt.offlineSupported) "Offline" else "Remote",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  },
                  onClick = {
                    langMenuOpen = false
                    onSelectLanguage(opt.id)
                  },
                )
              }
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { showSaveDialog = true },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Default.Save, contentDescription = "Save as Project")
          }
          if (status == ExecutionStatus.RUNNING) {
            IconButton(
              onClick = onStop,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("playground_stop_btn"),
            ) {
              Icon(Icons.Default.Stop, contentDescription = "Stop")
            }
          } else {
            Button(
              onClick = {
                panelVisible = true
                onRun()
              },
              modifier = Modifier.padding(end = 8.dp).minimumInteractiveComponentSize().testTag("playground_run_btn"),
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(4.dp))
              Text("Run")
            }
          }
        },
      )
    },
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Playground • ${lang.runtimeType.label} (${lang.availability.badge})",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        TextButton(onClick = { findReplaceOpen = !findReplaceOpen }) { Text("Find") }
      }

      CodeEditorPane(
        code = code,
        languageId = languageId,
        settings = settings,
        findReplaceVisible = findReplaceOpen,
        onToggleFindReplace = { findReplaceOpen = it },
        onCodeChange = onCodeChange,
        onCursorChanged = { _, _ -> },
        onShortcutRun = {
          panelVisible = true
          onRun()
        },
        modifier = Modifier.weight(1f),
      )

      if (panelVisible) {
        TerminalBottomPanel(
          executionResponse = response,
          executionStatus = status,
          problems = problems,
          history = emptyList(),
          stdinText = stdinText,
          onStdinChange = onStdinChange,
          onClearOutput = onClearOutput,
          onRunWithInput = onRun,
          isExpandedHeight = panelExpanded,
          onToggleExpandHeight = { panelExpanded = !panelExpanded },
          onCollapsePanel = { panelVisible = false },
          modifier = Modifier.height(if (panelExpanded) 320.dp else 210.dp),
        )
      }
    }
  }

  if (showSaveDialog) {
    var projectName by remember { mutableStateOf("${lang.displayName} Snippet") }
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Playground to Project") },
      text = {
        OutlinedTextField(
          value = projectName,
          onValueChange = { projectName = it },
          label = { Text("Project Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveAsProject(projectName)
            showSaveDialog = false
          },
          enabled = projectName.isNotBlank(),
        ) {
          Text("Save")
        }
      },
      dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } },
    )
  }
}
