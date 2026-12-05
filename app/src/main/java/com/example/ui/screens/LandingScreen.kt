package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.config.LanguageRegistry
import com.example.model.ThemeMode
import com.example.navigation.Routes
import com.example.ui.components.CodeNovaBrandMark
import com.example.ui.theme.LocalCodeNovaColors

import com.example.database.ProjectEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
  themeMode: ThemeMode,
  recentProjects: List<ProjectEntity> = emptyList(),
  onOpenProject: (ProjectEntity) -> Unit = {},
  onToggleTheme: () -> Unit,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.background,
              MaterialTheme.colorScheme.surface,
              MaterialTheme.colorScheme.background,
            )
          )
        )
  ) {
    val isWide = maxWidth >= 720.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      // Top Navigation Bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          CodeNovaBrandMark()
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (isWide) {
              TextButton(onClick = { onNavigate(Routes.PROJECTS) }) { Text("Projects") }
              TextButton(onClick = { onNavigate(Routes.PLAYGROUND) }) { Text("Playground") }
              TextButton(onClick = { onNavigate(Routes.LANGUAGES) }) { Text("Languages") }
              TextButton(onClick = { onNavigate(Routes.LEARN) }) { Text("Academy") }
            }
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("landing_theme_toggle"),
            ) {
              Icon(
                if (themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "Toggle theme",
              )
            }
            IconButton(
              onClick = { onNavigate(Routes.SETTINGS) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
          }
        }
      }

      // Hero Section
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 1040.dp)
              .clip(MaterialTheme.shapes.large)
              .border(1.dp, ext.border, MaterialTheme.shapes.large)
              .background(
                Brush.linearGradient(
                  listOf(
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.surfaceVariant,
                  )
                )
              )
              .padding(24.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AssistChip(
            onClick = { onNavigate(Routes.ABOUT) },
            label = {
              Text(
                text = stringResource(R.string.tagline),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
              )
            },
          )
          Text(
            text = stringResource(R.string.hero_headline),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.hero_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { onNavigate(Routes.WORKSPACE) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("start_coding_button"),
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("Start Coding", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { onNavigate(Routes.PLAYGROUND) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_features_button"),
            ) {
              Icon(Icons.Default.Code, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("Quick Playground")
            }
            OutlinedButton(
              onClick = { onNavigate(Routes.PROJECTS) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.FolderOpen, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("Open Projects")
            }
          }

          // IDE Preview Artwork Banner
          Image(
            painter = painterResource(id = R.drawable.img_hero_ide_banner_1796324430974),
            contentDescription = "CodeNova multi-panel IDE preview artwork",
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(if (isWide) 240.dp else 170.dp)
                .clip(MaterialTheme.shapes.medium)
                .border(1.dp, ext.border, MaterialTheme.shapes.medium),
          )
        }
      }

      // Recent Projects Dashboard Section
      if (recentProjects.isNotEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Recent Projects", style = MaterialTheme.typography.headlineMedium)
              TextButton(onClick = { onNavigate(Routes.PROJECTS) }) {
                Text("Manage All")
                Spacer(Modifier.width(4.dp))
                Icon(
                  Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              recentProjects.take(4).forEach { proj ->
                val projLang = LanguageRegistry.getById(proj.primaryLanguageId)
                Card(
                  modifier =
                    Modifier
                      .widthIn(min = 240.dp, max = 330.dp)
                      .border(1.dp, ext.border, MaterialTheme.shapes.medium)
                      .clickable { onOpenProject(proj) }
                      .testTag("home_recent_project_${proj.name}"),
                  colors =
                    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(proj.name, style = MaterialTheme.typography.titleMedium)
                      Text(
                        projLang.badgeCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                    Text(
                      proj.description,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Supported Languages Section
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Supported Languages", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = { onNavigate(Routes.LANGUAGES) }) {
              Text("Full Registry")
              Spacer(Modifier.width(4.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LanguageRegistry.languages.forEach { lang ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .border(
                      1.dp,
                      if (lang.offlineSupported) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                      else ext.border,
                      MaterialTheme.shapes.small,
                    )
                    .clickable { onNavigate(Routes.LANGUAGES) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = lang.badgeCode,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (lang.offlineSupported) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.secondary,
                  )
                  Text(lang.displayName, style = MaterialTheme.typography.labelLarge)
                  Text(
                    text = if (lang.offlineSupported) "Offline" else "Remote",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Feature Cards
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Built for Real Workflows", style = MaterialTheme.typography.headlineMedium)
          val features =
            listOf(
              Triple(
                Icons.Default.Code,
                "Multi-Tab Syntax Editor",
                "Line numbers, auto-indentation, find & replace, minimap, and mobile symbol bar.",
              ),
              Triple(
                Icons.Default.Terminal,
                "Sandboxed Runtimes & Terminal",
                "Offline JavaScript, HTML/CSS live preview, and in-memory SQLite plus Judge0 CE remote execution.",
              ),
              Triple(
                Icons.Default.Storage,
                "Persistent Local Projects",
                "Room-backed folder trees, auto-save, ZIP export, and versioned cross-platform JSON bundles.",
              ),
              Triple(
                Icons.Default.School,
                "Programming Academy",
                "Interactive tracks with runnable challenges that launch straight into the Playground.",
              ),
            )
          features.chunked(if (isWide) 2 else 1).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              rowItems.forEach { (icon, title, desc) ->
                FeatureCard(
                  icon = icon,
                  title = title,
                  description = desc,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Offline vs Online Coding Sections
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val blocks =
            listOf(
              Triple(
                Icons.Default.OfflineBolt,
                "Offline Coding",
                "Edit any file, manage folders, and execute JavaScript, HTML, CSS, and SQL completely offline using on-device sandboxed WebView & SQLite.",
              ),
              Triple(
                Icons.Default.Cloud,
                "Online Remote Execution",
                "Compile Python, TypeScript, C, C++, Java, PHP, Ruby, and Go remotely through an isolated Judge0 CE backend when online.",
              ),
            )
          if (isWide) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              blocks.forEach { (ic, t, d) ->
                FeatureCard(icon = ic, title = t, description = d, modifier = Modifier.weight(1f))
              }
            }
          } else {
            blocks.forEach { (ic, t, d) ->
              FeatureCard(icon = ic, title = t, description = d, modifier = Modifier.fillMaxWidth())
            }
          }
        }
      }

      // FAQ Section
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 1040.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("Frequently Asked Questions", style = MaterialTheme.typography.headlineMedium)
          val faqs =
            listOf(
              "Which languages run offline?" to
                "JavaScript (isolated headless WebView), HTML & CSS (sandboxed live preview), and SQL (on-device SQLite engine) run 100% offline.",
              "How do Python, C, C++, Java, Go, and others run?" to
                "They connect to a remote Judge0 CE compiler endpoint configurable in Settings. If offline or unreachable, CodeNova displays a clear diagnostic instead of faking output.",
              "Can I share projects with the web IDE later?" to
                "Yes. CodeNova exports projects in a versioned JSON schema (v1.0.0) alongside standard ZIP archives.",
            )
          faqs.forEach { (q, a) -> FaqAccordionItem(question = q, answer = a) }
        }
      }

      // Footer
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 1040.dp)
              .border(1.dp, ext.border, MaterialTheme.shapes.medium)
              .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CodeNovaBrandMark(symbolSize = 22.dp)
            Text(
              "Code Beyond Limits.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { onNavigate(Routes.WORKSPACE) }) { Text("IDE Workspace") }
            TextButton(onClick = { onNavigate(Routes.PROJECTS) }) { Text("Projects") }
            TextButton(onClick = { onNavigate(Routes.LEARN) }) { Text("Academy") }
            TextButton(onClick = { onNavigate(Routes.SETTINGS) }) { Text("Settings") }
            TextButton(onClick = { onNavigate(Routes.ABOUT) }) { Text("About") }
          }
        }
      }
    }
  }
}

@Composable
private fun FeatureCard(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  Card(
    modifier = modifier.border(1.dp, ext.border, MaterialTheme.shapes.medium),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(26.dp),
      )
      Text(title, style = MaterialTheme.typography.titleMedium)
      Text(
        description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FaqAccordionItem(question: String, answer: String) {
  var expanded by remember { mutableStateOf(false) }
  val ext = LocalCodeNovaColors.current
  Card(
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, ext.border, MaterialTheme.shapes.small)
        .clickable { expanded = !expanded },
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(question, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(
          if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (expanded) "Collapse" else "Expand",
        )
      }
      AnimatedVisibility(visible = expanded) {
        Text(
          text = answer,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
    }
  }
}
