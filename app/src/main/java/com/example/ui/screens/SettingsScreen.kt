package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.EditorColorSchemeOption
import com.example.model.EditorFontFamilyOption
import com.example.model.EditorSettings
import com.example.model.ThemeMode
import com.example.ui.theme.LocalCodeNovaColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  settings: EditorSettings,
  onUpdateSettings: ((EditorSettings) -> EditorSettings) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Application Settings") },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Appearance
      item {
        SettingsGroupCard(title = "Appearance & Theme", borderColor = ext.border) {
          Text("App Theme", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = settings.themeMode == mode,
                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                label = { Text(mode.name.lowercase().replaceFirstChar { c -> c.uppercase() }) },
                modifier = Modifier.testTag("theme_chip_${mode.name}"),
              )
            }
          }
          Text("Editor Color Scheme", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EditorColorSchemeOption.entries.forEach { scheme ->
              FilterChip(
                selected = settings.editorTheme == scheme,
                onClick = { onUpdateSettings { it.copy(editorTheme = scheme) } },
                label = { Text(scheme.label) },
                modifier = Modifier.testTag("editor_theme_${scheme.name}"),
              )
            }
          }
        }
      }

      // Editor Preferences
      item {
        SettingsGroupCard(title = "Code Editor", borderColor = ext.border) {
          Text("Font Size: ${settings.fontSizeSp} sp", style = MaterialTheme.typography.labelLarge)
          Slider(
            value = settings.fontSizeSp.toFloat(),
            onValueChange = { value -> onUpdateSettings { it.copy(fontSizeSp = value.toInt()) } },
            valueRange = 11f..22f,
          )
          Text("Font Family", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EditorFontFamilyOption.entries.forEach { fontOpt ->
              FilterChip(
                selected = settings.fontFamily == fontOpt,
                onClick = { onUpdateSettings { it.copy(fontFamily = fontOpt) } },
                label = { Text(fontOpt.label) },
              )
            }
          }
          Text("Tab Size", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 4, 8).forEach { size ->
              FilterChip(
                selected = settings.tabSize == size,
                onClick = { onUpdateSettings { it.copy(tabSize = size) } },
                label = { Text("$size spaces") },
              )
            }
          }
          SettingSwitchRow(
            label = "Word Wrap",
            checked = settings.wordWrap,
            onCheckedChange = { v -> onUpdateSettings { it.copy(wordWrap = v) } },
          )
          SettingSwitchRow(
            label = "Minimap Rail",
            checked = settings.minimap,
            onCheckedChange = { v -> onUpdateSettings { it.copy(minimap = v) } },
          )
          SettingSwitchRow(
            label = "Line Numbers",
            checked = settings.lineNumbers,
            onCheckedChange = { v -> onUpdateSettings { it.copy(lineNumbers = v) } },
          )
          SettingSwitchRow(
            label = "Auto Save Changes",
            checked = settings.autoSave,
            onCheckedChange = { v -> onUpdateSettings { it.copy(autoSave = v) } },
          )
        }
      }

      // Keyboard Preferences
      item {
        SettingsGroupCard(title = "Keyboard & Input Preferences", borderColor = ext.border) {
          SettingSwitchRow(
            label = "Show Touch Quick-Symbol Toolbar",
            checked = settings.showSymbolToolbar,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showSymbolToolbar = v) } },
          )
          SettingSwitchRow(
            label = "Hardware Tab Key Inserts Spaces",
            checked = settings.hardwareTabInsertsSpaces,
            onCheckedChange = { v -> onUpdateSettings { it.copy(hardwareTabInsertsSpaces = v) } },
          )
          SettingSwitchRow(
            label = "Auto-Close Brackets & Quotes",
            checked = settings.autoCloseBrackets,
            onCheckedChange = { v -> onUpdateSettings { it.copy(autoCloseBrackets = v) } },
          )
          Text(
            "External Shortcuts: Ctrl+S (Save) • Ctrl+F (Find) • Ctrl+Enter / F5 (Run) • Ctrl+/ (Toggle Comment) • Ctrl+W (Close Tab)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Workspace Layout
      item {
        SettingsGroupCard(title = "IDE Layout", borderColor = ext.border) {
          SettingSwitchRow(
            label = "Show Terminal Panel by Default",
            checked = settings.terminalVisible,
            onCheckedChange = { v -> onUpdateSettings { it.copy(terminalVisible = v) } },
          )
          SettingSwitchRow(
            label = "Compact File Explorer",
            checked = settings.compactExplorer,
            onCheckedChange = { v -> onUpdateSettings { it.copy(compactExplorer = v) } },
          )
        }
      }

      // Remote Judge0 CE Endpoint
      item {
        SettingsGroupCard(title = "Remote Compiler (Judge0 CE)", borderColor = ext.border) {
          Text(
            "Configure your Judge0 CE instance URL for Python, TypeScript, C, C++, Java, PHP, Ruby, and Go. Never share private keys publicly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = settings.judge0BaseUrl,
            onValueChange = { url -> onUpdateSettings { it.copy(judge0BaseUrl = url) } },
            label = { Text("Judge0 Base URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = settings.judge0ApiKey,
            onValueChange = { key -> onUpdateSettings { it.copy(judge0ApiKey = key) } },
            label = { Text("Optional Auth / RapidAPI Key (stored locally)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsGroupCard(
  title: String,
  borderColor: androidx.compose.ui.graphics.Color,
  content: @Composable () -> Unit,
) {
  Card(
    modifier =
      Modifier
        .fillMaxWidth()
        .widthIn(max = 780.dp)
        .border(1.dp, borderColor, MaterialTheme.shapes.medium),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
      content()
    }
  }
}

@Composable
private fun SettingSwitchRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
