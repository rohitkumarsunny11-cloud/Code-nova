package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.config.LanguageRegistry
import com.example.database.CodeNovaDatabase
import com.example.editor.EditorShortcuts
import com.example.model.EditorColorSchemeOption
import com.example.model.EditorSettings
import com.example.model.ExecutionAvailability
import com.example.model.ExecutionRequest
import com.example.model.ExecutionStatus
import com.example.model.MAX_IMPORT_BYTES
import com.example.model.ThemeMode
import com.example.navigation.Routes
import com.example.runtime.DefaultCodeExecutionService
import com.example.runtime.HtmlPreviewRuntime
import com.example.runtime.ModularPythonRuntime
import com.example.runtime.RemoteCompilerRuntime
import com.example.runtime.SqlLocalRuntime
import com.example.services.ProjectRepository
import com.example.services.ProjectSerializer
import com.example.services.RepoResult
import com.example.services.SettingsRepository
import com.example.ui.components.CodeEditorPane
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.CodeNovaTheme
import com.example.utils.CodeDiagnostics
import com.example.viewmodel.CodeNovaViewModel
import java.util.zip.ZipInputStream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CodeNovaUnitAndCujTest {

  @get:Rule val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var db: CodeNovaDatabase
  private lateinit var repository: ProjectRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, CodeNovaDatabase::class.java).allowMainThreadQueries().build()
    repository = ProjectRepository(db.projectDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun projectCreationPersistenceAndFileEditing() = runTest {
    val created = repository.createProject("Algorithms", "Sorting algorithms", "javascript")
    assertTrue(created is RepoResult.Success)
    val proj = (created as RepoResult.Success).data

    val fileCreated = repository.createFileOrFolder(proj.id, "src", "sort.js", isFolder = false)
    assertTrue(fileCreated is RepoResult.Success)
    val file = (fileCreated as RepoResult.Success).data

    repository.saveFileContent(file.id, "console.log('sorted');", proj.id)
    val loaded = repository.getFilesForProjectOnce(proj.id).first { it.id == file.id }
    assertEquals("console.log('sorted');", loaded.content)
  }

  @Test
  fun preventSilentOverwriteAndRejectUnsafeImport() = runTest {
    val proj = (repository.createProject("SafeProj", "", "javascript") as RepoResult.Success).data
    val first = repository.createFileOrFolder(proj.id, "", "main.js", isFolder = false)
    assertTrue(first is RepoResult.Error)

    val bundle =
      (repository.exportProjectBundle(proj.id) as RepoResult.Success).data.let {
        it.copy(files = it.files.map { f -> f.copy(path = "../../etc/passwd") })
      }
    val imported = repository.importProjectBundle(bundle, 512)
    assertTrue(imported is RepoResult.Error)

    val oversized = repository.importSingleFileIntoProject(proj.id, "big.js", "a", MAX_IMPORT_BYTES + 1)
    assertTrue(oversized is RepoResult.Error)
  }

  @Test
  fun jsonExportImportAndZipArchiveRoundtrip() = runTest {
    val proj = (repository.createProject("WebDemo", "HTML demo", "html") as RepoResult.Success).data
    val bundle = (repository.exportProjectBundle(proj.id) as RepoResult.Success).data
    val json = ProjectSerializer.serializeBundle(bundle)
    val parsed = ProjectSerializer.parseBundle(json).getOrThrow()
    val reimported = repository.importProjectBundle(parsed, json.toByteArray().size)
    assertTrue(reimported is RepoResult.Success)

    val files = repository.getFilesForProjectOnce(proj.id)
    val zipBytes = ProjectSerializer.buildZipArchive(proj.name, files)
    val names = mutableListOf<String>()
    ZipInputStream(zipBytes.inputStream()).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        names += entry.name
        entry = zis.nextEntry
      }
    }
    assertTrue(names.any { it.endsWith("index.html") })
  }

  @Test
  fun languageRegistryAndModularPythonRuntimeAreHonest() {
    assertEquals(12, LanguageRegistry.languages.size)
    val py = LanguageRegistry.getById("python")
    assertFalse(py.offlineSupported)
    assertEquals(ExecutionAvailability.ONLINE_REMOTE, py.availability)

    val pyRuntime = ModularPythonRuntime(RemoteCompilerRuntime())
    assertFalse(pyRuntime.isLocalPythonBundled)

    val sql = LanguageRegistry.getById("sql")
    assertTrue(sql.offlineSupported)
    assertEquals(ExecutionAvailability.OFFLINE_READY, sql.availability)
  }

  @Test
  fun sqlLocalRuntimeExecutesAndHandlesErrors() = runTest {
    val runtime = SqlLocalRuntime()
    val ok =
      runtime.execute(
        context,
        ExecutionRequest(
          languageId = "sql",
          sourceCode = "CREATE TABLE t(x INT); INSERT INTO t VALUES (42); SELECT x FROM t;",
        ),
      )
    assertEquals(ExecutionStatus.SUCCESS, ok.status)
    assertEquals(listOf("x"), ok.sqlColumns)
    assertEquals(listOf(listOf("42")), ok.sqlRows)

    val err =
      runtime.execute(
        context,
        ExecutionRequest(languageId = "sql", sourceCode = "SELECT * FROM missing_table;"),
      )
    assertEquals(ExecutionStatus.ERROR, err.status)
    assertTrue(err.stderr.isNotBlank())
  }

  @Test
  fun htmlPreviewRuntimeInjectsCspAndAssets() = runTest {
    val res =
      HtmlPreviewRuntime().execute(
        context,
        ExecutionRequest(
          languageId = "html",
          sourceCode = "<html><head></head><body><h1>Hi</h1></body></html>",
          relatedFiles = mapOf("styles.css" to "h1 { color: cyan; }"),
        ),
      )
    assertEquals(ExecutionStatus.SUCCESS, res.status)
    val previewHtml = res.htmlPreviewContent
    assertNotNull(previewHtml)
    assertTrue(previewHtml!!.contains("Content-Security-Policy"))
    assertTrue(previewHtml.contains("color: cyan"))
  }

  @Test
  fun diagnosticsAndEditorShortcutHelpersWork() {
    val problems = CodeDiagnostics.analyze("test.js", "function f() {\n  return (1;\n}", "javascript")
    assertTrue(problems.isNotEmpty())
    val (ln, col) = CodeDiagnostics.computeCursorPosition("abc\ndef", 5)
    assertEquals(2, ln)
    assertEquals(2, col)

    val toggled =
      EditorShortcuts.toggleCommentOnCurrentLine(
        TextFieldValue("const x = 1;", TextRange(3)),
        "javascript",
      )
    assertEquals("// const x = 1;", toggled.text)

    val untoggled = EditorShortcuts.toggleCommentOnCurrentLine(toggled, "javascript")
    assertEquals("const x = 1;", untoggled.text)

    val autoClosed =
      EditorShortcuts.applyAutoCloseBracketIfTyped(
        previous = TextFieldValue("fn", TextRange(2)),
        incoming = TextFieldValue("fn(", TextRange(3)),
        enabled = true,
      )
    assertEquals("fn()", autoClosed.text)
    assertEquals(3, autoClosed.selection.start)
  }

  @Test
  fun viewModelTabsLanguageSwitchingAndRoomSettingsPersistence() {
    val app = context as Application
    val settingsRepo = SettingsRepository(context, db.userSettingsDao())

    val (proj, f2) =
      kotlinx.coroutines.runBlocking {
        val p = (repository.createProject("TabsProj", "", "javascript") as RepoResult.Success).data
        val f =
          (repository.createFileOrFolder(p.id, "", "second.sql", isFolder = false) as RepoResult.Success)
            .data
        p to f
      }

    val vm = CodeNovaViewModel(app, repository, settingsRepo, DefaultCodeExecutionService())
    awaitCondition { vm.openTabs.value.isNotEmpty() }

    vm.openProject(proj.id)
    awaitCondition { vm.activeProjectId.value == proj.id && vm.openTabs.value.isNotEmpty() }
    vm.selectFile(f2)
    awaitCondition { vm.openTabs.value.size >= 2 }
    assertTrue(vm.openTabs.value.any { it.name == "second.sql" })

    vm.changeActiveLanguage("python")
    awaitCondition { vm.openTabs.value.firstOrNull { it.fileId == f2.id }?.languageId == "python" }
    assertEquals("python", vm.openTabs.value.first { it.fileId == f2.id }.languageId)

    val updatedSettings =
      kotlinx.coroutines.runBlocking {
        settingsRepo.updateSettings {
          it.copy(
            themeMode = ThemeMode.LIGHT,
            editorTheme = EditorColorSchemeOption.NEBULA_PURPLE,
            fontSizeSp = 18,
            autoCloseBrackets = false,
          )
        }
        settingsRepo.settings.first { it.themeMode == ThemeMode.LIGHT }
      }
    assertEquals(18, updatedSettings.fontSizeSp)
    assertEquals(EditorColorSchemeOption.NEBULA_PURPLE, updatedSettings.editorTheme)
    assertFalse(updatedSettings.autoCloseBrackets)

    val roomStored = kotlinx.coroutines.runBlocking { settingsRepo.getRoomSettingsOnce() }
    assertNotNull(roomStored)
    assertEquals(ThemeMode.LIGHT, roomStored?.themeMode)
    assertEquals(18, roomStored?.fontSizeSp)
  }

  @Test
  fun splashScreenAndLandingNavigationWork() {
    var splashCompleted = false
    composeTestRule.setContent {
      CodeNovaTheme(themeMode = ThemeMode.DARK) {
        SplashScreen(onSplashFinished = { splashCompleted = true })
      }
    }
    composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("CodeNova").assertIsDisplayed()
    composeTestRule.mainClock.advanceTimeBy(1300L)
    composeTestRule.waitUntil(3000L) { splashCompleted }
    assertTrue(splashCompleted)
  }

  @Test
  fun landingScreenRendersRecentProjectsAndNavigates() {
    var navigated = ""
    composeTestRule.setContent {
      CodeNovaTheme(themeMode = ThemeMode.DARK) {
        LandingScreen(
          themeMode = ThemeMode.DARK,
          onToggleTheme = {},
          onNavigate = { navigated = it },
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Your Ideas. Your Code. One Workspace.").assertIsDisplayed()
    composeTestRule.onNodeWithTag("start_coding_button").performClick()
    assertEquals(Routes.WORKSPACE, navigated)
  }

  @Test
  fun editorInteractionUpdatesCodeAndShowsSymbolToolbar() {
    var currentCode = "const a = 1;"
    composeTestRule.setContent {
      CodeNovaTheme {
        CodeEditorPane(
          code = currentCode,
          languageId = "javascript",
          settings = EditorSettings(showSymbolToolbar = true),
          findReplaceVisible = false,
          onToggleFindReplace = {},
          onCodeChange = { currentCode = it },
          onCursorChanged = { _, _ -> },
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("symbol_toolbar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("code_editor_input").performTextInput(" // ok")
    composeTestRule.waitForIdle()
    assertTrue(currentCode.contains("// ok"))
  }

  @Test
  @Config(qualifiers = "w360dp-h780dp")
  fun workspaceCompactMobilePortraitLayoutRenders() {
    composeTestRule.setContent {
      CodeNovaTheme {
        WorkspaceScreen(
          project = null,
          files = emptyList(),
          openTabs = emptyList(),
          activeTab = null,
          problems = emptyList(),
          executionStatus = ExecutionStatus.IDLE,
          executionResponse = com.example.model.ExecutionResponse(ExecutionStatus.IDLE),
          history = emptyList(),
          settings = EditorSettings(),
          stdinText = "",
          onSelectFile = {},
          onSelectTab = {},
          onCloseTab = {},
          onCodeChange = {},
          onCursorChanged = { _, _ -> },
          onLanguageChange = {},
          onSaveFile = {},
          onRunCode = {},
          onStopExecution = {},
          onClearOutput = {},
          onStdinChange = {},
          onCreateFileOrFolder = { _, _, _ -> },
          onRenameItem = { _, _ -> },
          onDeleteItem = {},
          onImportSingleFile = { _, _, _ -> },
          onBuildExportZip = { Result.failure(IllegalStateException()) },
          onToggleTheme = {},
          onNavigate = {},
          onNotify = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mobile_explorer_toggle").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "w780dp-h360dp")
  fun workspaceLandscapeLayoutShowsRailAndExplorer() {
    composeTestRule.setContent {
      CodeNovaTheme {
        WorkspaceScreen(
          project = null,
          files = emptyList(),
          openTabs = emptyList(),
          activeTab = null,
          problems = emptyList(),
          executionStatus = ExecutionStatus.IDLE,
          executionResponse = com.example.model.ExecutionResponse(ExecutionStatus.IDLE),
          history = emptyList(),
          settings = EditorSettings(),
          stdinText = "",
          onSelectFile = {},
          onSelectTab = {},
          onCloseTab = {},
          onCodeChange = {},
          onCursorChanged = { _, _ -> },
          onLanguageChange = {},
          onSaveFile = {},
          onRunCode = {},
          onStopExecution = {},
          onClearOutput = {},
          onStdinChange = {},
          onCreateFileOrFolder = { _, _, _ -> },
          onRenameItem = { _, _ -> },
          onDeleteItem = {},
          onImportSingleFile = { _, _, _ -> },
          onBuildExportZip = { Result.failure(IllegalStateException()) },
          onToggleTheme = {},
          onNavigate = {},
          onNotify = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("explorer_new_file_btn").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "w1024dp-h768dp")
  fun workspaceTabletDesktopLayoutShowsRailAndExplorer() {
    composeTestRule.setContent {
      CodeNovaTheme {
        WorkspaceScreen(
          project = null,
          files = emptyList(),
          openTabs = emptyList(),
          activeTab = null,
          problems = emptyList(),
          executionStatus = ExecutionStatus.IDLE,
          executionResponse = com.example.model.ExecutionResponse(ExecutionStatus.IDLE),
          history = emptyList(),
          settings = EditorSettings(),
          stdinText = "",
          onSelectFile = {},
          onSelectTab = {},
          onCloseTab = {},
          onCodeChange = {},
          onCursorChanged = { _, _ -> },
          onLanguageChange = {},
          onSaveFile = {},
          onRunCode = {},
          onStopExecution = {},
          onClearOutput = {},
          onStdinChange = {},
          onCreateFileOrFolder = { _, _, _ -> },
          onRenameItem = { _, _ -> },
          onDeleteItem = {},
          onImportSingleFile = { _, _, _ -> },
          onBuildExportZip = { Result.failure(IllegalStateException()) },
          onToggleTheme = {},
          onNavigate = {},
          onNotify = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("explorer_new_file_btn").assertIsDisplayed()
  }

  private fun awaitCondition(timeoutMs: Long = 5000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!predicate()) {
      if (System.currentTimeMillis() > deadline) {
        throw AssertionError("Condition was not met within ${timeoutMs}ms")
      }
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
  }
}
