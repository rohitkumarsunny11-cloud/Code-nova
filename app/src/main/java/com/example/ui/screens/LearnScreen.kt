package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.config.AcademyCurriculum
import com.example.model.LearningLesson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCodeNovaColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearnScreen(
  onBack: () -> Unit,
  onTryLesson: (LearningLesson) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  var expandedLessonId by remember { mutableStateOf<String?>("js_1") }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Programming Academy") },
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_academy_banner_1796324430158),
            contentDescription = "Programming Academy banner",
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(MaterialTheme.shapes.medium)
                .border(1.dp, ext.border, MaterialTheme.shapes.medium),
          )
          Text(
            "Hands-On Interactive Tracks",
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            "Study core programming concepts and launch starter exercises directly inside the CodeNova Playground.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      items(AcademyCurriculum.tracks, key = { it.id }) { track ->
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 860.dp)
              .border(1.dp, ext.border, MaterialTheme.shapes.medium)
              .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(track.title, style = MaterialTheme.typography.titleLarge)
          }
          Text(
            track.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          track.lessons.forEach { lesson ->
            val isExpanded = expandedLessonId == lesson.id
            Card(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .border(1.dp, ext.border, MaterialTheme.shapes.small)
                  .clickable { expandedLessonId = if (isExpanded) null else lesson.id },
              colors =
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                      "${lesson.difficulty} • ${lesson.durationMinutes} min • ${lesson.summary}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                AnimatedVisibility(visible = isExpanded) {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      lesson.keyConcepts.forEach { concept ->
                        AssistChip(onClick = {}, label = { Text(concept) })
                      }
                    }
                    Text(
                      text = lesson.starterCode,
                      fontFamily = JetBrainsMonoFontFamily,
                      style = MaterialTheme.typography.labelSmall,
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .background(ext.editorBg, MaterialTheme.shapes.small)
                          .padding(10.dp),
                    )
                    Text(
                      text = "Challenge: ${lesson.challengePrompt}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Button(
                      onClick = { onTryLesson(lesson) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.Default.PlayArrow, contentDescription = null)
                      Spacer(Modifier.width(6.dp))
                      Text("Try in Playground")
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
