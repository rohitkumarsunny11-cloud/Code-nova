package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.model.LanguageConfig
import com.example.ui.theme.LocalCodeNovaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagesScreen(
  onBack: () -> Unit,
  onTryInPlayground: (LanguageConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  var filter by remember { mutableStateOf("ALL") }
  val ext = LocalCodeNovaColors.current

  val itemsList =
    remember(filter) {
      when (filter) {
        "OFFLINE" -> LanguageRegistry.offlineLanguages()
        "REMOTE" -> LanguageRegistry.remoteLanguages()
        else -> LanguageRegistry.languages
      }
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Language Library") },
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = filter == "ALL",
            onClick = { filter = "ALL" },
            label = { Text("All (${LanguageRegistry.languages.size})") },
          )
          FilterChip(
            selected = filter == "OFFLINE",
            onClick = { filter = "OFFLINE" },
            label = { Text("Offline Ready (${LanguageRegistry.offlineLanguages().size})") },
          )
          FilterChip(
            selected = filter == "REMOTE",
            onClick = { filter = "REMOTE" },
            label = { Text("Backend Required (${LanguageRegistry.remoteLanguages().size})") },
          )
        }
      }

      items(itemsList, key = { it.id }) { lang ->
        Card(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 860.dp)
              .border(1.dp, ext.border, MaterialTheme.shapes.medium)
              .testTag("lang_card_${lang.id}"),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = lang.badgeCode,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(lang.displayName, style = MaterialTheme.typography.titleLarge)
                Text(
                  text = lang.extensions.joinToString(", ") { ".$it" },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector =
                    if (lang.offlineSupported) Icons.Default.OfflineBolt else Icons.Default.Cloud,
                  contentDescription = lang.availability.badge,
                  tint =
                    if (lang.offlineSupported) ext.success
                    else MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = lang.availability.badge,
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (lang.offlineSupported) ext.success
                    else MaterialTheme.colorScheme.secondary,
                )
              }
            }
            Text(
              text = lang.description,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Runtime: ${lang.runtimeType.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Button(
                onClick = { onTryInPlayground(lang) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Open in Playground")
              }
            }
          }
        }
      }
    }
  }
}
