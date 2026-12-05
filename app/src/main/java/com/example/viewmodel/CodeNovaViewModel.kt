package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.LanguageRegistry
import com.example.database.CodeNovaDatabase
import com.example.database.ExecutionHistoryEntity
import com.example.database.ProjectEntity
import com.example.database.ProjectFileEntity
import com.example.model.EditorSettings
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.example.model.OpenEditorTab
import com.example.model.ProblemDiagnostic
import com.example.model.ThemeMode
import com.example.runtime.CodeExecutionService
import com.example.runtime.DefaultCodeExecutionService
import com.example.services.ProjectRepository
import com.example.services.ProjectSerializer
import com.example.services.RepoResult
import com.example.services.SettingsRepository
import com.example.utils.CodeDiagnostics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CodeNovaViewModel(
  application: Application,
  private val repository: ProjectRepository,
  private val settingsRepository: SettingsRepository,
  private val executionService: CodeExecutionService,
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    repository = ProjectRepository(CodeNovaDatabase.getInstance(application).projectDao()),
    settingsRepository =
      SettingsRepository(
        application,
        CodeNovaDatabase.getInstance(application).userSettingsDao(),
      ),
    executionService = DefaultCodeExecutionService(),
  )

  private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val toastEvents = _toastEvents.asSharedFlow()

  val settings: StateFlow<EditorSettings> =
    settingsRepository.settings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = EditorSettings(),
    )

  val projects: StateFlow<List<ProjectEntity>> =
    repository.projects.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val executionHistory: StateFlow<List<ExecutionHistoryEntity>> =
    repository.executionHistory.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _activeProjectId = MutableStateFlow<String?>(null)
  val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

  val activeProject: StateFlow<ProjectEntity?> =
    _activeProjectId
      .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeProject(id) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val activeProjectFiles: StateFlow<List<ProjectFileEntity>> =
    _activeProjectId
      .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeFiles(id) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _openTabs = MutableStateFlow<List<OpenEditorTab>>(emptyList())
  val openTabs: StateFlow<List<OpenEditorTab>> = _openTabs.asStateFlow()

  private val _activeTabFileId = MutableStateFlow<String?>(null)
  val activeTabFileId: StateFlow<String?> = _activeTabFileId.asStateFlow()

  val activeTab: StateFlow<OpenEditorTab?> =
    combine(_openTabs, _activeTabFileId) { tabs, activeId ->
        tabs.firstOrNull { it.fileId == activeId } ?: tabs.firstOrNull()
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val activeProblems: StateFlow<List<ProblemDiagnostic>> =
    activeTab
      .combine(MutableStateFlow(Unit)) { tab, _ ->
        if (tab == null) emptyList()
        else CodeDiagnostics.analyze(tab.path, tab.content, tab.languageId)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _executionStatus = MutableStateFlow(ExecutionStatus.IDLE)
  val executionStatus: StateFlow<ExecutionStatus> = _executionStatus.asStateFlow()

  private val _executionResponse = MutableStateFlow(ExecutionResponse(ExecutionStatus.IDLE))
  val executionResponse: StateFlow<ExecutionResponse> = _executionResponse.asStateFlow()

  private val _stdinText = MutableStateFlow("")
  val stdinText: StateFlow<String> = _stdinText.asStateFlow()

  // Playground isolated state
  private val _playgroundLanguageId = MutableStateFlow("javascript")
  val playgroundLanguageId: StateFlow<String> = _playgroundLanguageId.asStateFlow()

  private val _playgroundCode =
    MutableStateFlow(LanguageRegistry.getById("javascript").starterCode)
  val playgroundCode: StateFlow<String> = _playgroundCode.asStateFlow()

  private val _playgroundStatus = MutableStateFlow(ExecutionStatus.IDLE)
  val playgroundStatus: StateFlow<ExecutionStatus> = _playgroundStatus.asStateFlow()

  private val _playgroundResponse = MutableStateFlow(ExecutionResponse(ExecutionStatus.IDLE))
  val playgroundResponse: StateFlow<ExecutionResponse> = _playgroundResponse.asStateFlow()

  private var executionJob: Job? = null
  private var autoSaveJob: Job? = null

  init {
    viewModelScope.launch {
      settingsRepository.syncInitialSettingsToRoom()
      val seeded = repository.ensureSeededWorkspace()
      if (_activeProjectId.value == null) {
        openProject(seeded.id)
      }
    }
  }

  fun openProject(projectId: String) {
    viewModelScope.launch {
      _activeProjectId.value = projectId
      val files = repository.getFilesForProjectOnce(projectId)
      val firstFile = files.firstOrNull { !it.isFolder }
      _openTabs.value =
        if (firstFile != null) {
          listOf(firstFile.toTab())
        } else {
          emptyList()
        }
      _activeTabFileId.value = firstFile?.id
    }
  }

  fun selectFile(file: ProjectFileEntity) {
    if (file.isFolder) return
    val existing = _openTabs.value.firstOrNull { it.fileId == file.id }
    if (existing == null) {
      _openTabs.value = _openTabs.value + file.toTab()
    }
    _activeTabFileId.value = file.id
  }

  fun selectTab(fileId: String) {
    _activeTabFileId.value = fileId
  }

  fun closeTab(fileId: String) {
    val updated = _openTabs.value.filterNot { it.fileId == fileId }
    _openTabs.value = updated
    if (_activeTabFileId.value == fileId) {
      _activeTabFileId.value = updated.lastOrNull()?.fileId
    }
  }

  fun updateActiveTabContent(newContent: String) {
    val tabId = _activeTabFileId.value ?: return
    val projectId = _activeProjectId.value ?: return
    _openTabs.value =
      _openTabs.value.map { tab ->
        if (tab.fileId == tabId) tab.copy(content = newContent) else tab
      }
    if (settings.value.autoSave) {
      autoSaveJob?.cancel()
      autoSaveJob =
        viewModelScope.launch {
          delay(450L)
          saveFileInternal(tabId, projectId, showMessage = false)
        }
    }
  }

  fun updateCursorPosition(line: Int, column: Int) {
    val tabId = _activeTabFileId.value ?: return
    _openTabs.value =
      _openTabs.value.map { tab ->
        if (tab.fileId == tabId) tab.copy(cursorLine = line, cursorColumn = column) else tab
      }
  }

  private fun currentActiveTab(): OpenEditorTab? {
    val activeId = _activeTabFileId.value
    return _openTabs.value.firstOrNull { it.fileId == activeId } ?: _openTabs.value.firstOrNull()
  }

  fun changeActiveLanguage(languageId: String) {
    val tab = currentActiveTab() ?: return
    _openTabs.value =
      _openTabs.value.map {
        if (it.fileId == tab.fileId) it.copy(languageId = languageId) else it
      }
    viewModelScope.launch { repository.updateFileLanguage(tab.fileId, languageId) }
  }

  fun saveActiveTab() {
    val tabId = currentActiveTab()?.fileId ?: return
    val projectId = _activeProjectId.value ?: return
    viewModelScope.launch { saveFileInternal(tabId, projectId, showMessage = true) }
  }

  private suspend fun saveFileInternal(fileId: String, projectId: String, showMessage: Boolean) {
    val tab = _openTabs.value.firstOrNull { it.fileId == fileId } ?: return
    repository.saveFileContent(fileId, tab.content, projectId)
    _openTabs.value =
      _openTabs.value.map {
        if (it.fileId == fileId) it.copy(savedContent = tab.content) else it
      }
    if (showMessage) _toastEvents.tryEmit("Saved ${tab.name}")
  }

  fun createProject(name: String, description: String, primaryLanguageId: String, openAfter: Boolean = true) {
    viewModelScope.launch {
      when (val res = repository.createProject(name, description, primaryLanguageId)) {
        is RepoResult.Success -> {
          _toastEvents.tryEmit("Created project '${res.data.name}'")
          if (openAfter) openProject(res.data.id)
        }
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun renameProject(projectId: String, newName: String) {
    viewModelScope.launch {
      when (val res = repository.renameProject(projectId, newName)) {
        is RepoResult.Success -> _toastEvents.tryEmit("Project renamed")
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun duplicateProject(projectId: String) {
    viewModelScope.launch {
      when (val res = repository.duplicateProject(projectId)) {
        is RepoResult.Success -> _toastEvents.tryEmit("Duplicated '${res.data.name}'")
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun deleteProject(projectId: String) {
    viewModelScope.launch {
      repository.deleteProject(projectId)
      if (_activeProjectId.value == projectId) {
        _openTabs.value = emptyList()
        _activeTabFileId.value = null
        val remaining = projects.value.firstOrNull { it.id != projectId }
        if (remaining != null) {
          openProject(remaining.id)
        } else {
          val seeded = repository.ensureSeededWorkspace()
          openProject(seeded.id)
        }
      }
      _toastEvents.tryEmit("Project deleted")
    }
  }

  fun createFileOrFolder(parentPath: String, name: String, isFolder: Boolean) {
    val projectId = _activeProjectId.value ?: return
    viewModelScope.launch {
      when (val res = repository.createFileOrFolder(projectId, parentPath, name, isFolder)) {
        is RepoResult.Success -> {
          if (!res.data.isFolder) selectFile(res.data)
          _toastEvents.tryEmit("Created ${res.data.name}")
        }
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun renameFileOrFolder(file: ProjectFileEntity, newName: String) {
    viewModelScope.launch {
      when (val res = repository.renameFileOrFolder(file.id, newName)) {
        is RepoResult.Success -> {
          val renamed = res.data
          _openTabs.value =
            _openTabs.value.map { tab ->
              if (tab.fileId == renamed.id) {
                tab.copy(name = renamed.name, path = renamed.path, languageId = renamed.languageId)
              } else tab
            }
          _toastEvents.tryEmit("Renamed to ${renamed.name}")
        }
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun deleteFileOrFolder(file: ProjectFileEntity) {
    viewModelScope.launch {
      repository.deleteFileOrFolder(file)
      closeTab(file.id)
      _toastEvents.tryEmit("Deleted ${file.name}")
    }
  }

  fun importSingleFile(fileName: String, content: String, byteLength: Int) {
    val projectId = _activeProjectId.value ?: return
    viewModelScope.launch {
      when (val res = repository.importSingleFileIntoProject(projectId, fileName, content, byteLength)) {
        is RepoResult.Success -> {
          selectFile(res.data)
          _toastEvents.tryEmit("Imported ${res.data.name}")
        }
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  suspend fun buildExportJson(projectId: String): Result<Pair<String, String>> {
    return when (val res = repository.exportProjectBundle(projectId)) {
      is RepoResult.Success -> {
        val json = ProjectSerializer.serializeBundle(res.data)
        val safeName = res.data.project.name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        Result.success("${safeName}.codenova.json" to json)
      }
      is RepoResult.Error -> Result.failure(IllegalStateException(res.message))
    }
  }

  suspend fun buildExportZip(projectId: String): Result<Pair<String, ByteArray>> {
    val project = projects.value.firstOrNull { it.id == projectId }
      ?: return Result.failure(IllegalStateException("Project not found"))
    val files = repository.getFilesForProjectOnce(projectId)
    val bytes = ProjectSerializer.buildZipArchive(project.name, files)
    val safeName = project.name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    return Result.success("${safeName}.zip" to bytes)
  }

  fun importProjectFromJson(jsonText: String, rawByteCount: Int) {
    viewModelScope.launch {
      val parsed = ProjectSerializer.parseBundle(jsonText)
      parsed.onFailure { err -> _toastEvents.tryEmit(err.message ?: "Import failed") }
      parsed.onSuccess { bundle ->
        when (val res = repository.importProjectBundle(bundle, rawByteCount)) {
          is RepoResult.Success -> {
            openProject(res.data.id)
            _toastEvents.tryEmit("Imported '${res.data.name}'")
          }
          is RepoResult.Error -> _toastEvents.tryEmit(res.message)
        }
      }
    }
  }

  fun updateStdin(value: String) {
    _stdinText.value = value
  }

  fun runActiveCode() {
    val tab = currentActiveTab() ?: return
    val currentSettings = settings.value
    val projectFiles = activeProjectFiles.value
    executionJob?.cancel()
    executionJob =
      viewModelScope.launch {
        _executionStatus.value = ExecutionStatus.RUNNING
        val related =
          projectFiles
            .filter { !it.isFolder && it.id != tab.fileId }
            .associate { it.path to it.content }
        val response =
          executionService.execute(
            context = getApplication(),
            request =
              ExecutionRequest(
                languageId = tab.languageId,
                sourceCode = tab.content,
                stdin = _stdinText.value,
                relatedFiles = related,
                judge0BaseUrl = currentSettings.judge0BaseUrl,
                judge0ApiKey = currentSettings.judge0ApiKey,
              ),
          )
        _executionResponse.value = response
        _executionStatus.value = response.status
        repository.recordExecution(
          projectId = _activeProjectId.value,
          fileName = tab.name,
          languageId = tab.languageId,
          runtimeLabel = response.runtimeLabel,
          status = response.status.label,
          durationMs = response.durationMs,
          outputPreview = response.stdout.ifBlank { response.stderr },
        )
      }
  }

  fun stopExecution() {
    executionJob?.cancel()
    executionJob = null
    _executionStatus.value = ExecutionStatus.IDLE
    _playgroundStatus.value = ExecutionStatus.IDLE
    _toastEvents.tryEmit("Execution stopped")
  }

  fun clearOutput() {
    _executionResponse.value = ExecutionResponse(ExecutionStatus.IDLE)
    _executionStatus.value = ExecutionStatus.IDLE
  }

  // Playground actions
  fun selectPlaygroundLanguage(languageId: String) {
    val lang = LanguageRegistry.getById(languageId)
    _playgroundLanguageId.value = lang.id
    _playgroundCode.value = lang.starterCode
    _playgroundResponse.value = ExecutionResponse(ExecutionStatus.IDLE)
    _playgroundStatus.value = ExecutionStatus.IDLE
  }

  fun loadIntoPlayground(languageId: String, code: String) {
    _playgroundLanguageId.value = languageId
    _playgroundCode.value = code
    _playgroundResponse.value = ExecutionResponse(ExecutionStatus.IDLE)
    _playgroundStatus.value = ExecutionStatus.IDLE
  }

  fun updatePlaygroundCode(code: String) {
    _playgroundCode.value = code
  }

  fun runPlaygroundCode() {
    val langId = _playgroundLanguageId.value
    val code = _playgroundCode.value
    val currentSettings = settings.value
    executionJob?.cancel()
    executionJob =
      viewModelScope.launch {
        _playgroundStatus.value = ExecutionStatus.RUNNING
        val res =
          executionService.execute(
            context = getApplication(),
            request =
              ExecutionRequest(
                languageId = langId,
                sourceCode = code,
                stdin = _stdinText.value,
                judge0BaseUrl = currentSettings.judge0BaseUrl,
                judge0ApiKey = currentSettings.judge0ApiKey,
              ),
          )
        _playgroundResponse.value = res
        _playgroundStatus.value = res.status
      }
  }

  fun promotePlaygroundToProject(projectName: String) {
    val lang = LanguageRegistry.getById(_playgroundLanguageId.value)
    val code = _playgroundCode.value
    viewModelScope.launch {
      when (val res = repository.createProject(projectName, "Created from Playground", lang.id)) {
        is RepoResult.Success -> {
          val files = repository.getFilesForProjectOnce(res.data.id)
          val entry = files.firstOrNull { !it.isFolder }
          if (entry != null) {
            repository.saveFileContent(entry.id, code, res.data.id)
          }
          openProject(res.data.id)
          _toastEvents.tryEmit("Saved playground as '${res.data.name}'")
        }
        is RepoResult.Error -> _toastEvents.tryEmit(res.message)
      }
    }
  }

  fun updateSettings(transform: (EditorSettings) -> EditorSettings) {
    viewModelScope.launch { settingsRepository.updateSettings(transform) }
  }

  fun toggleThemeQuick() {
    updateSettings { current ->
      val next = if (current.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
      current.copy(themeMode = next)
    }
  }

  fun emitMessage(message: String) {
    _toastEvents.tryEmit(message)
  }

  private fun ProjectFileEntity.toTab() =
    OpenEditorTab(
      fileId = id,
      path = path,
      name = name,
      languageId = languageId,
      content = content,
      savedContent = content,
    )
}
