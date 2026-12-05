package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.CODENOVA_SCHEMA_VERSION
import com.example.ui.components.CodeNovaBrandMark
import com.example.ui.theme.LocalCodeNovaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("About CodeNova") },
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
      item {
        Card(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 780.dp)
              .border(1.dp, ext.border, MaterialTheme.shapes.medium),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CodeNovaBrandMark(symbolSize = 32.dp)
            Text(
              "Code Beyond Limits.",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              "CodeNova is a cross-platform multi-language coding IDE built with Jetpack Compose, Material 3, Room local persistence, sandboxed WebView runtimes, on-device SQLite execution, and optional Judge0 CE remote compilation.",
              style = MaterialTheme.typography.bodyLarge,
            )
          }
        }
      }

      item {
        Card(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 780.dp)
              .border(1.dp, ext.border, MaterialTheme.shapes.medium),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("Security & Compatibility", style = MaterialTheme.typography.titleLarge)
            Text(
              "• Sandboxed Execution: JavaScript and HTML/CSS run in isolated WebViews with file/content access and network loading disabled.\n" +
                "• In-Memory SQLite: SQL executes inside ephemeral in-memory databases without touching app storage.\n" +
                "• Cross-Platform Schema v$CODENOVA_SCHEMA_VERSION: Exported .codenova.json bundles validate path safety and cap imports at 2 MB.\n" +
                "• Honest Runtimes: Remote languages require network connectivity and a reachable Judge0 CE endpoint.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
