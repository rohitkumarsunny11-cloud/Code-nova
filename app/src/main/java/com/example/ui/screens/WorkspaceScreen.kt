package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.LanguageRegistry
import com.example.database.ExecutionHistoryEntity
import com.example.database.ProjectEntity
import com.example.database.ProjectFileEntity
import com.example.model.EditorSettings
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.example.model.MAX_IMPORT_BYTES
import com.example.model.OpenEditorTab
import com.example.model.ProblemDiagnostic
import com.example.model.ThemeMode
import com.example.navigation.Routes
import com.example.ui.components.CodeEditorPane
import com.example.ui.components.CodeNovaSymbol
import com.example.ui.components.FileExplorerPane
import com.example.ui.components.TerminalBottomPanel
import com.example.ui.theme.LocalCodeNovaColors
import kotlinx.coroutines.launch

private enum class SidebarMode {
  EXPLORER,
  SEARCH,
  NONE,
}

@Composable
fun WorkspaceScreen(
  project: ProjectEntity?,
  files: List<ProjectFileEntity>,
  openTabs: List<OpenEditorTab>,
  activeTab: OpenEditorTab?,
  problems: List<ProblemDiagnostic>,
  executionStatus: ExecutionStatus,
  executionResponse: ExecutionResponse,
  history: List<ExecutionHistoryEntity>,
  settings: EditorSettings,
  stdinText: String,
  onSelectFile: (ProjectFileEntity) -> Unit,
  onSelectTab: (String) -> Unit,
  onCloseTab: (String) -> Unit,
  onCodeChange: (String) -> Unit,
  onCursorChanged: (Int, Int) -> Unit,
  onLanguageChange: (String) -> Unit,
  onSaveFile: () -> Unit,
  onRunCode: () -> Unit,
  onStopExecution: () -> Unit,
  onClearOutput: () -> Unit,
  onStdinChange: (String) -> Unit,
  onCreateFileOrFolder: (parentPath: String, name: String, isFolder: Boolean) -> Unit,
  onRenameItem: (ProjectFileEntity, String) -> Unit,
  onDeleteItem: (ProjectFileEntity) -> Unit,
  onImportSingleFile: (fileName: String, content: String, bytes: Int) -> Unit,
  onBuildExportZip: suspend (String) -> Result<Pair<String, ByteArray>>,
  onToggleTheme: () -> Unit,
  onNavigate: (String) -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var sidebarMode by remember { mutableStateOf(SidebarMode.EXPLORER) }
  var findReplaceOpen by remember { mutableStateOf(false) }
  var terminalOpen by remember(settings.terminalVisible) { mutableStateOf(settings.terminalVisible) }
  var terminalExpanded by remember { mutableStateOf(false) }
  var langDropdownOpen by remember { mutableStateOf(false) }
  var projectSearchQuery by remember { mutableStateOf("") }

  var createDialogState by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
  var renameTarget by remember { mutableStateOf<ProjectFileEntity?>(null) }
  var pendingZipBytes by remember { mutableStateOf<ByteArray?>(null) }

  val importFileLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        runCatching {
          val bytes =
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
              ?: throw IllegalStateException("Cannot read selected file")
          if (bytes.size > MAX_IMPORT_BYTES) {
            onNotify("File exceeds 2 MB import limit")
          } else {
            val fileName =
              uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')
                ?: "imported_${System.currentTimeMillis()}.txt"
            onImportSingleFile(fileName, bytes.toString(Charsets.UTF_8), bytes.size)
          }
        }.onFailure { onNotify("Import failed: ${it.message}") }
      }
    }

  val exportZipLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri: Uri? ->
      val bytes = pendingZipBytes
      pendingZipBytes = null
      if (uri != null && bytes != null) {
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
          onNotify("Project ZIP downloaded")
        }.onFailure { onNotify("Export failed: ${it.message}") }
      }
    }

  val activeLang = LanguageRegistry.getById(activeTab?.languageId ?: project?.primaryLanguageId ?: "javascript")

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()
  ) {
    val isWide = maxWidth >= 720.dp

    Column(modifier = Modifier.fillMaxSize()) {
      // A. Top IDE Toolbar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, ext.border),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = { onNavigate(Routes.LANDING) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            CodeNovaSymbol(size = 24.dp)
          }

          Column(modifier = Modifier.padding(end = 6.dp)) {
            Text(
              text = project?.name ?: "Workspace",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = activeTab?.name ?: "No file open",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Language Selector
          Box {
            TextButton(
              onClick = { langDropdownOpen = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("workspace_language_selector"),
            ) {
              Text(activeLang.displayName)
              Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Language")
            }
            DropdownMenu(expanded = langDropdownOpen, onDismissRequest = { langDropdownOpen = false }) {
              LanguageRegistry.languages.forEach { lang ->
                DropdownMenuItem(
                  text = { Text("${lang.displayName} (${if (lang.offlineSupported) "Offline" else "Remote"})") },
                  onClick = {
                    langDropdownOpen = false
                    onLanguageChange(lang.id)
                  },
                )
              }
            }
          }

          // Run / Stop
          if (executionStatus == ExecutionStatus.RUNNING) {
            Button(
              onClick = onStopExecution,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("stop_code_button"),
            ) {
              Icon(Icons.Default.Stop, contentDescription = "Stop")
              Spacer(Modifier.width(4.dp))
              Text("Stop")
            }
          } else {
            Button(
              onClick = {
                terminalOpen = true
                onRunCode()
              },
              enabled = activeTab != null,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("run_code_button"),
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = "Run")
              Spacer(Modifier.width(4.dp))
              Text("Run")
            }
          }

          IconButton(
            onClick = onSaveFile,
            enabled = activeTab != null,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("save_file_button"),
          ) {
            Icon(Icons.Default.Save, contentDescription = "Save")
          }
          IconButton(
            onClick = { findReplaceOpen = !findReplaceOpen },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_find_btn"),
          ) {
            Icon(Icons.Default.Search, contentDescription = "Find and Replace")
          }
          IconButton(
            onClick = {
              val proj = project ?: return@IconButton
              scope.launch {
                onBuildExportZip(proj.id)
                  .onSuccess { (name, bytes) ->
                    pendingZipBytes = bytes
                    exportZipLauncher.launch(name)
                  }
                  .onFailure { onNotify(it.message ?: "Export failed") }
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Default.Download, contentDescription = "Download ZIP")
          }
          IconButton(
            onClick = {
              val tab = activeTab ?: return@IconButton
              val sendIntent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, "${project?.name ?: "CodeNova"} - ${tab.name}")
                  putExtra(Intent.EXTRA_TEXT, tab.content)
                }
              context.startActivity(Intent.createChooser(sendIntent, "Share Code"))
            },
            enabled = activeTab != null,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Default.Share, contentDescription = "Share Code")
          }
          IconButton(
            onClick = { terminalOpen = !terminalOpen },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_terminal_btn"),
          ) {
            Icon(Icons.Default.Terminal, contentDescription = "Toggle Terminal")
          }
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              if (settings.themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
              contentDescription = "Theme",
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

      // Main Workspace Body (Left Sidebar + Explorer/Search + Editor + Terminal)
      Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
        if (isWide) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.border(1.dp, ext.border),
          ) {
            NavigationRailItem(
              selected = sidebarMode == SidebarMode.EXPLORER,
              onClick = {
                sidebarMode = if (sidebarMode == SidebarMode.EXPLORER) SidebarMode.NONE else SidebarMode.EXPLORER
              },
              icon = { Icon(Icons.Default.FolderOpen, contentDescription = "Explorer") },
              label = { Text("Files") },
            )
            NavigationRailItem(
              selected = sidebarMode == SidebarMode.SEARCH,
              onClick = {
                sidebarMode = if (sidebarMode == SidebarMode.SEARCH) SidebarMode.NONE else SidebarMode.SEARCH
              },
              icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
              label = { Text("Search") },
            )
            NavigationRailItem(
              selected = false,
              onClick = { onNavigate(Routes.PROJECTS) },
              icon = { Icon(Icons.Default.Workspaces, contentDescription = "Projects") },
              label = { Text("Projects") },
            )
            NavigationRailItem(
              selected = false,
              onClick = { onNavigate(Routes.LANGUAGES) },
              icon = { Icon(Icons.Default.Code, contentDescription = "Languages") },
              label = { Text("Langs") },
            )
            NavigationRailItem(
              selected = false,
              onClick = { onNavigate(Routes.LEARN) },
              icon = { Icon(Icons.Default.School, contentDescription = "Learn") },
              label = { Text("Learn") },
            )
            NavigationRailItem(
              selected = false,
              onClick = { onNavigate(Routes.SETTINGS) },
              icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
              label = { Text("Settings") },
            )
          }
        }

        // Collapsible Explorer or Search Pane (side panel on wide screens)
        if (isWide && sidebarMode != SidebarMode.NONE) {
          Box(
            modifier =
              Modifier
                .width(if (settings.compactExplorer) 200.dp else 245.dp)
                .fillMaxHeight()
                .border(1.dp, ext.border)
          ) {
            when (sidebarMode) {
              SidebarMode.EXPLORER ->
                FileExplorerPane(
                  projectName = project?.name ?: "Project",
                  files = files,
                  activeFileId = activeTab?.fileId,
                  onSelectFile = onSelectFile,
                  onCreateFile = { parent -> createDialogState = parent to false },
                  onCreateFolder = { parent -> createDialogState = parent to true },
                  onRenameItem = { item -> renameTarget = item },
                  onDeleteItem = onDeleteItem,
                  onImportFile = { importFileLauncher.launch(arrayOf("*/*")) },
                )
              SidebarMode.SEARCH ->
                ProjectSearchPane(
                  query = projectSearchQuery,
                  onQueryChange = { projectSearchQuery = it },
                  files = files,
                  onSelectFile = onSelectFile,
                )
              SidebarMode.NONE -> Unit
            }
          }
        }

        // Center Editor + Bottom Terminal
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          // Mobile compact sidebar toggle strip
          if (!isWide) {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .background(MaterialTheme.colorScheme.surface)
                  .border(1.dp, ext.border)
                  .horizontalScroll(rememberScrollState())
                  .padding(horizontal = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              TextButton(
                onClick = {
                  sidebarMode = if (sidebarMode == SidebarMode.EXPLORER) SidebarMode.NONE else SidebarMode.EXPLORER
                },
                modifier = Modifier.testTag("mobile_explorer_toggle"),
              ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Explorer")
              }
              TextButton(
                onClick = {
                  sidebarMode = if (sidebarMode == SidebarMode.SEARCH) SidebarMode.NONE else SidebarMode.SEARCH
                },
              ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Search")
              }
              TextButton(onClick = { onNavigate(Routes.PROJECTS) }) { Text("Projects") }
              TextButton(onClick = { onNavigate(Routes.PLAYGROUND) }) { Text("Playground") }
              TextButton(onClick = { onNavigate(Routes.LEARN) }) { Text("Learn") }
            }

            if (sidebarMode != SidebarMode.NONE) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, ext.border)
              ) {
                if (sidebarMode == SidebarMode.EXPLORER) {
                  FileExplorerPane(
                    projectName = project?.name ?: "Project",
                    files = files,
                    activeFileId = activeTab?.fileId,
                    onSelectFile = {
                      onSelectFile(it)
                      sidebarMode = SidebarMode.NONE
                    },
                    onCreateFile = { parent -> createDialogState = parent to false },
                    onCreateFolder = { parent -> createDialogState = parent to true },
                    onRenameItem = { renameTarget = it },
                    onDeleteItem = onDeleteItem,
                    onImportFile = { importFileLauncher.launch(arrayOf("*/*")) },
                  )
                } else {
                  ProjectSearchPane(
                    query = projectSearchQuery,
                    onQueryChange = { projectSearchQuery = it },
                    files = files,
                    onSelectFile = {
                      onSelectFile(it)
                      sidebarMode = SidebarMode.NONE
                    },
                  )
                }
              }
            }
          }

          // Editor Tabs Strip
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ext.border)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            openTabs.forEach { tab ->
              val isSelected = tab.fileId == activeTab?.fileId
              Row(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .background(
                      if (isSelected) ext.editorBg else MaterialTheme.colorScheme.surface
                    )
                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else ext.border.copy(alpha = 0.3f))
                    .clickable { onSelectTab(tab.fileId) }
                    .padding(start = 12.dp, end = 4.dp)
                    .testTag("editor_tab_${tab.name}"),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (tab.isDirty) "● ${tab.name}" else tab.name,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconButton(
                  onClick = { onCloseTab(tab.fileId) },
                  modifier = Modifier.size(32.dp),
                ) {
                  Icon(Icons.Default.Close, contentDescription = "Close tab", modifier = Modifier.size(14.dp))
                }
              }
            }
          }

          // Active Code Editor
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (activeTab == null) {
              Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text("No file selected", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                  "Select a file from Explorer or create a new file to start coding.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { createDialogState = "" to false }) { Text("New File") }
              }
            } else {
              CodeEditorPane(
                code = activeTab.content,
                languageId = activeTab.languageId,
                settings = settings,
                findReplaceVisible = findReplaceOpen,
                onToggleFindReplace = { findReplaceOpen = it },
                onCodeChange = onCodeChange,
                onCursorChanged = onCursorChanged,
                onShortcutSave = onSaveFile,
                onShortcutRun = {
                  terminalOpen = true
                  onRunCode()
                },
                onShortcutCloseTab = { onCloseTab(activeTab.fileId) },
              )
            }
          }

          // E. Bottom Terminal / Output / Problems / Debug Panel
          if (terminalOpen) {
            TerminalBottomPanel(
              executionResponse = executionResponse,
              executionStatus = executionStatus,
              problems = problems,
              history = history,
              stdinText = stdinText,
              onStdinChange = onStdinChange,
              onClearOutput = onClearOutput,
              onRunWithInput = onRunCode,
              isExpandedHeight = terminalExpanded,
              onToggleExpandHeight = { terminalExpanded = !terminalExpanded },
              onCollapsePanel = { terminalOpen = false },
              modifier = Modifier.height(if (terminalExpanded) 300.dp else 195.dp),
            )
          }
        }
      }

      // F. Status Bar
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().border(1.dp, ext.border),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = activeLang.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Ln ${activeTab?.cursorLine ?: 1}, Col ${activeTab?.cursorColumn ?: 1}",
            style = MaterialTheme.typography.labelSmall,
          )
          Text("Spaces: ${settings.tabSize}", style = MaterialTheme.typography.labelSmall)
          Text("UTF-8", style = MaterialTheme.typography.labelSmall)
          Text(
            text = activeLang.availability.badge,
            style = MaterialTheme.typography.labelSmall,
            color = if (activeLang.offlineSupported) ext.success else MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = if (activeTab?.isDirty == true) "Unsaved" else "Saved",
            style = MaterialTheme.typography.labelSmall,
            color = if (activeTab?.isDirty == true) ext.warning else ext.success,
          )
        }
      }
    }
  }

  createDialogState?.let { (parentPath, isFolder) ->
    var itemName by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { createDialogState = null },
      title = { Text(if (isFolder) "New Folder" else "New File") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          if (parentPath.isNotEmpty()) {
            Text("Parent: $parentPath/", style = MaterialTheme.typography.labelSmall)
          }
          OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            label = { Text(if (isFolder) "Folder name (e.g. utils)" else "File name (e.g. app.js)") },
            singleLine = true,
            modifier = Modifier.testTag("create_item_name_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onCreateFileOrFolder(parentPath, itemName, isFolder)
            createDialogState = null
          },
          enabled = itemName.isNotBlank(),
          modifier = Modifier.testTag("confirm_create_item_btn"),
        ) {
          Text("Create")
        }
      },
      dismissButton = { TextButton(onClick = { createDialogState = null }) { Text("Cancel") } },
    )
  }

  renameTarget?.let { target ->
    var newName by remember(target.id) { mutableStateOf(target.name) }
    AlertDialog(
      onDismissRequest = { renameTarget = null },
      title = { Text("Rename ${target.name}") },
      text = {
        OutlinedTextField(
          value = newName,
          onValueChange = { newName = it },
          label = { Text("New name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRenameItem(target, newName)
            renameTarget = null
          },
          enabled = newName.isNotBlank(),
        ) {
          Text("Rename")
        }
      },
      dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun ProjectSearchPane(
  query: String,
  onQueryChange: (String) -> Unit,
  files: List<ProjectFileEntity>,
  onSelectFile: (ProjectFileEntity) -> Unit,
) {
  val matches =
    remember(query, files) {
      if (query.isBlank()) emptyList()
      else
        files.filter {
          !it.isFolder &&
            (it.name.contains(query, ignoreCase = true) ||
              it.content.contains(query, ignoreCase = true))
        }
    }

  Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("SEARCH PROJECT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      placeholder = { Text("Search across files...") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      items(matches, key = { it.id }) { file ->
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
              .clickable { onSelectFile(file) }
              .padding(8.dp)
        ) {
          Text(file.path, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          val snippet =
            file.content.lines().firstOrNull { it.contains(query, ignoreCase = true) }?.trim()
              ?: file.name
          Text(snippet, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}
