package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.config.LanguageRegistry
import com.example.database.ProjectEntity
import com.example.model.MAX_IMPORT_BYTES
import com.example.ui.theme.LocalCodeNovaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectsScreen(
  projects: List<ProjectEntity>,
  activeProjectId: String?,
  onBack: () -> Unit,
  onOpenProject: (ProjectEntity) -> Unit,
  onCreateProject: (name: String, desc: String, langId: String) -> Unit,
  onRenameProject: (projectId: String, newName: String) -> Unit,
  onDuplicateProject: (projectId: String) -> Unit,
  onDeleteProject: (projectId: String) -> Unit,
  onBuildExportJson: suspend (projectId: String) -> Result<Pair<String, String>>,
  onBuildExportZip: suspend (projectId: String) -> Result<Pair<String, ByteArray>>,
  onImportProjectJson: (jsonText: String, bytes: Int) -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val ext = LocalCodeNovaColors.current

  var searchQuery by remember { mutableStateOf("") }
  var showCreateDialog by remember { mutableStateOf(false) }
  var renameTarget by remember { mutableStateOf<ProjectEntity?>(null) }
  var pendingJsonExport by remember { mutableStateOf<String?>(null) }
  var pendingZipExport by remember { mutableStateOf<ByteArray?>(null) }

  val createJsonLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
      val content = pendingJsonExport
      pendingJsonExport = null
      if (uri != null && content != null) {
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
          }
          onNotify("Exported project JSON")
        }.onFailure { onNotify("Export failed: ${it.message}") }
      }
    }

  val createZipLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri: Uri? ->
      val bytes = pendingZipExport
      pendingZipExport = null
      if (uri != null && bytes != null) {
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { out -> out.write(bytes) }
          onNotify("Exported project ZIP")
        }.onFailure { onNotify("ZIP export failed: ${it.message}") }
      }
    }

  val importJsonLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        runCatching {
          val bytes =
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
              ?: throw IllegalStateException("Could not read file")
          if (bytes.size > MAX_IMPORT_BYTES) {
            onNotify("Import rejected: file exceeds 2 MB limit")
          } else {
            onImportProjectJson(bytes.toString(Charsets.UTF_8), bytes.size)
          }
        }.onFailure { onNotify("Import failed: ${it.message}") }
      }
    }

  val filtered =
    remember(projects, searchQuery) {
      if (searchQuery.isBlank()) projects
      else
        projects.filter {
          it.name.contains(searchQuery, ignoreCase = true) ||
            it.description.contains(searchQuery, ignoreCase = true)
        }
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Projects") },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("import_project_btn"),
          ) {
            Icon(Icons.Default.UploadFile, contentDescription = "Import Project JSON")
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        modifier = Modifier.testTag("new_project_fab"),
      ) {
        Icon(Icons.Default.Add, contentDescription = "New Project")
      }
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Search local projects") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp),
        )
      }

      items(filtered, key = { it.id }) { project ->
        val isActive = project.id == activeProjectId
        val lang = LanguageRegistry.getById(project.primaryLanguageId)
        val formattedDate =
          remember(project.updatedAt) {
            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(project.updatedAt))
          }

        Card(
          modifier =
            Modifier
              .fillMaxWidth()
              .widthIn(max = 860.dp)
              .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) MaterialTheme.colorScheme.primary else ext.border,
                shape = MaterialTheme.shapes.medium,
              )
              .testTag("project_card_${project.name}"),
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
              Column(modifier = Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleLarge)
                Text(
                  "${lang.displayName} • Updated $formattedDate • v${project.schemaVersion}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Button(
                onClick = { onOpenProject(project) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isActive) "Active" else "Open")
              }
            }
            Text(
              project.description,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              OutlinedButton(
                onClick = { renameTarget = project },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.DriveFileRenameOutline, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Rename")
              }
              OutlinedButton(
                onClick = { onDuplicateProject(project.id) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Duplicate")
              }
              OutlinedButton(
                onClick = {
                  scope.launch {
                    onBuildExportJson(project.id)
                      .onSuccess { (name, json) ->
                        pendingJsonExport = json
                        createJsonLauncher.launch(name)
                      }
                      .onFailure { onNotify(it.message ?: "Export error") }
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("JSON")
              }
              OutlinedButton(
                onClick = {
                  scope.launch {
                    onBuildExportZip(project.id)
                      .onSuccess { (name, bytes) ->
                        pendingZipExport = bytes
                        createZipLauncher.launch(name)
                      }
                      .onFailure { onNotify(it.message ?: "ZIP error") }
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("ZIP")
              }
              IconButton(
                onClick = { onDeleteProject(project.id) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  Icons.Default.DeleteOutline,
                  contentDescription = "Delete project",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateProjectDialog(
      onDismiss = { showCreateDialog = false },
      onCreate = { name, desc, langId ->
        showCreateDialog = false
        onCreateProject(name, desc, langId)
      },
    )
  }

  renameTarget?.let { target ->
    var nextName by remember(target.id) { mutableStateOf(target.name) }
    AlertDialog(
      onDismissRequest = { renameTarget = null },
      title = { Text("Rename Project") },
      text = {
        OutlinedTextField(
          value = nextName,
          onValueChange = { nextName = it },
          label = { Text("Project Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRenameProject(target.id, nextName)
            renameTarget = null
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateProjectDialog(
  onDismiss: () -> Unit,
  onCreate: (String, String, String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var selectedLang by remember { mutableStateOf("javascript") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create New Project") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Project Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("new_project_name_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Primary Language", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          LanguageRegistry.languages.take(8).forEach { lang ->
            FilterChip(
              selected = selectedLang == lang.id,
              onClick = { selectedLang = lang.id },
              label = { Text(lang.displayName) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onCreate(name, description, selectedLang) },
        enabled = name.isNotBlank(),
        modifier = Modifier.testTag("confirm_create_project_btn"),
      ) {
        Text("Create")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
