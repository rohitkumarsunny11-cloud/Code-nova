package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.navigation.Routes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LanguagesScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.CodeNovaTheme
import com.example.viewmodel.CodeNovaViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { CodeNovaAppRoot() }
  }
}

@Composable
fun CodeNovaAppRoot(
  viewModel: CodeNovaViewModel = viewModel(),
  startDestination: String = Routes.SPLASH,
) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val projects by viewModel.projects.collectAsStateWithLifecycle()
  val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
  val activeProjectFiles by viewModel.activeProjectFiles.collectAsStateWithLifecycle()
  val openTabs by viewModel.openTabs.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val activeProblems by viewModel.activeProblems.collectAsStateWithLifecycle()
  val executionStatus by viewModel.executionStatus.collectAsStateWithLifecycle()
  val executionResponse by viewModel.executionResponse.collectAsStateWithLifecycle()
  val history by viewModel.executionHistory.collectAsStateWithLifecycle()
  val stdinText by viewModel.stdinText.collectAsStateWithLifecycle()

  val playgroundLangId by viewModel.playgroundLanguageId.collectAsStateWithLifecycle()
  val playgroundCode by viewModel.playgroundCode.collectAsStateWithLifecycle()
  val playgroundStatus by viewModel.playgroundStatus.collectAsStateWithLifecycle()
  val playgroundResponse by viewModel.playgroundResponse.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.toastEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  CodeNovaTheme(themeMode = settings.themeMode) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
      NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        composable(Routes.SPLASH) {
          SplashScreen(
            onSplashFinished = {
              navController.navigate(Routes.LANDING) {
                popUpTo(Routes.SPLASH) { inclusive = true }
              }
            }
          )
        }

        composable(Routes.LANDING) {
          LandingScreen(
            themeMode = settings.themeMode,
            recentProjects = projects,
            onOpenProject = { proj ->
              viewModel.openProject(proj.id)
              navController.navigate(Routes.WORKSPACE) { launchSingleTop = true }
            },
            onToggleTheme = viewModel::toggleThemeQuick,
            onNavigate = { route -> navController.navigate(route) },
          )
        }

        composable(Routes.WORKSPACE) {
          WorkspaceScreen(
            project = activeProject,
            files = activeProjectFiles,
            openTabs = openTabs,
            activeTab = activeTab,
            problems = activeProblems,
            executionStatus = executionStatus,
            executionResponse = executionResponse,
            history = history,
            settings = settings,
            stdinText = stdinText,
            onSelectFile = viewModel::selectFile,
            onSelectTab = viewModel::selectTab,
            onCloseTab = viewModel::closeTab,
            onCodeChange = viewModel::updateActiveTabContent,
            onCursorChanged = viewModel::updateCursorPosition,
            onLanguageChange = viewModel::changeActiveLanguage,
            onSaveFile = viewModel::saveActiveTab,
            onRunCode = viewModel::runActiveCode,
            onStopExecution = viewModel::stopExecution,
            onClearOutput = viewModel::clearOutput,
            onStdinChange = viewModel::updateStdin,
            onCreateFileOrFolder = viewModel::createFileOrFolder,
            onRenameItem = viewModel::renameFileOrFolder,
            onDeleteItem = viewModel::deleteFileOrFolder,
            onImportSingleFile = viewModel::importSingleFile,
            onBuildExportZip = viewModel::buildExportZip,
            onToggleTheme = viewModel::toggleThemeQuick,
            onNavigate = { route -> navController.navigate(route) },
            onNotify = viewModel::emitMessage,
          )
        }

        composable(Routes.PROJECTS) {
          ProjectsScreen(
            projects = projects,
            activeProjectId = activeProject?.id,
            onBack = { navController.popBackStack() },
            onOpenProject = { proj ->
              viewModel.openProject(proj.id)
              navController.navigate(Routes.WORKSPACE) { launchSingleTop = true }
            },
            onCreateProject = { name, desc, langId ->
              viewModel.createProject(name, desc, langId, openAfter = true)
              navController.navigate(Routes.WORKSPACE) { launchSingleTop = true }
            },
            onRenameProject = viewModel::renameProject,
            onDuplicateProject = viewModel::duplicateProject,
            onDeleteProject = viewModel::deleteProject,
            onBuildExportJson = viewModel::buildExportJson,
            onBuildExportZip = viewModel::buildExportZip,
            onImportProjectJson = viewModel::importProjectFromJson,
            onNotify = viewModel::emitMessage,
          )
        }

        composable(Routes.PLAYGROUND) {
          PlaygroundScreen(
            languageId = playgroundLangId,
            code = playgroundCode,
            status = playgroundStatus,
            response = playgroundResponse,
            settings = settings,
            stdinText = stdinText,
            onBack = { navController.popBackStack() },
            onSelectLanguage = viewModel::selectPlaygroundLanguage,
            onCodeChange = viewModel::updatePlaygroundCode,
            onStdinChange = viewModel::updateStdin,
            onRun = viewModel::runPlaygroundCode,
            onStop = viewModel::stopExecution,
            onClearOutput = viewModel::clearOutput,
            onSaveAsProject = { name ->
              viewModel.promotePlaygroundToProject(name)
              navController.navigate(Routes.WORKSPACE) { launchSingleTop = true }
            },
          )
        }

        composable(Routes.LANGUAGES) {
          LanguagesScreen(
            onBack = { navController.popBackStack() },
            onTryInPlayground = { lang ->
              viewModel.selectPlaygroundLanguage(lang.id)
              navController.navigate(Routes.PLAYGROUND)
            },
          )
        }

        composable(Routes.LEARN) {
          LearnScreen(
            onBack = { navController.popBackStack() },
            onTryLesson = { lesson ->
              viewModel.loadIntoPlayground(lesson.languageId, lesson.starterCode)
              navController.navigate(Routes.PLAYGROUND)
            },
          )
        }

        composable(Routes.SETTINGS) {
          SettingsScreen(
            settings = settings,
            onUpdateSettings = viewModel::updateSettings,
            onBack = { navController.popBackStack() },
          )
        }

        composable(Routes.ABOUT) {
          AboutScreen(onBack = { navController.popBackStack() })
        }
      }
    }
  }
}
