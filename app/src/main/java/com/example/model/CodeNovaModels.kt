package com.example.model

import com.squareup.moshi.JsonClass

const val CODENOVA_SCHEMA_VERSION = "1.0.0"
const val MAX_IMPORT_BYTES = 2 * 1024 * 1024 // 2 MB upload limit

enum class RuntimeType(val label: String) {
  ON_DEVICE_JS("Isolated WebView JS Runtime"),
  ON_DEVICE_HTML_PREVIEW("Sandboxed WebView Preview"),
  ON_DEVICE_SQLITE("On-Device SQLite Engine"),
  REMOTE_JUDGE0("Judge0 CE Remote Runtime"),
  PLANNED("Planned Local Runtime"),
}

enum class ExecutionAvailability(val badge: String) {
  OFFLINE_READY("Offline Ready"),
  ONLINE_REMOTE("Backend Required"),
  PLANNED("Planned"),
}

enum class ThemeMode(val label: String) {
  DARK("Deep Navy Dark"),
  LIGHT("Crisp Daylight"),
  SYSTEM("Follow System"),
}

enum class EditorColorSchemeOption(val label: String) {
  NOVA_NAVY("Nova Navy"),
  NEBULA_PURPLE("Nebula Purple"),
  DAYLIGHT_CRISP("Daylight Crisp"),
  HIGH_CONTRAST("High Contrast"),
}

enum class EditorFontFamilyOption(val label: String) {
  JETBRAINS_MONO("JetBrains Mono"),
  SYSTEM_MONOSPACE("System Monospace"),
}

enum class ExecutionStatus(val label: String) {
  IDLE("Ready"),
  LOADING_RUNTIME("Loading Runtime"),
  COMPILING("Compiling"),
  RUNNING("Running"),
  SUCCESS("Completed"),
  ERROR("Failed"),
  TIMEOUT("Timed Out"),
  UNAVAILABLE("Unavailable"),
}

enum class DiagnosticSeverity {
  ERROR,
  WARNING,
  INFO,
}

data class ProblemDiagnostic(
  val filePath: String,
  val line: Int,
  val column: Int,
  val severity: DiagnosticSeverity,
  val message: String,
)

data class LanguageConfig(
  val id: String,
  val displayName: String,
  val extensions: List<String>,
  val editorLanguageId: String,
  val defaultFilename: String,
  val runtimeType: RuntimeType,
  val availability: ExecutionAvailability,
  val judge0LanguageId: Int?,
  val browserSupported: Boolean,
  val offlineSupported: Boolean,
  val backendRequired: Boolean,
  val planned: Boolean = false,
  val badgeCode: String,
  val description: String,
  val starterCode: String,
)

data class EditorSettings(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val editorTheme: EditorColorSchemeOption = EditorColorSchemeOption.NOVA_NAVY,
  val fontSizeSp: Int = 14,
  val fontFamily: EditorFontFamilyOption = EditorFontFamilyOption.JETBRAINS_MONO,
  val tabSize: Int = 2,
  val wordWrap: Boolean = true,
  val minimap: Boolean = true,
  val lineNumbers: Boolean = true,
  val autoSave: Boolean = true,
  val terminalVisible: Boolean = true,
  val compactExplorer: Boolean = false,
  val showSymbolToolbar: Boolean = true,
  val hardwareTabInsertsSpaces: Boolean = true,
  val autoCloseBrackets: Boolean = true,
  val judge0BaseUrl: String = "https://ce.judge0.com",
  val judge0ApiKey: String = "",
)

data class ExecutionRequest(
  val languageId: String,
  val sourceCode: String,
  val stdin: String = "",
  val relatedFiles: Map<String, String> = emptyMap(),
  val timeoutMs: Long = 8000L,
  val judge0BaseUrl: String = "https://ce.judge0.com",
  val judge0ApiKey: String = "",
)

data class ExecutionResponse(
  val status: ExecutionStatus,
  val stdout: String = "",
  val stderr: String = "",
  val exitCode: Int? = null,
  val durationMs: Long = 0L,
  val htmlPreviewContent: String? = null,
  val sqlColumns: List<String> = emptyList(),
  val sqlRows: List<List<String>> = emptyList(),
  val runtimeLabel: String = "",
  val compilationStatus: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class CodeProjectSchema(
  val id: String,
  val name: String,
  val description: String,
  val primaryLanguageId: String,
  val createdAt: Long,
  val updatedAt: Long,
  val schemaVersion: String = CODENOVA_SCHEMA_VERSION,
)

@JsonClass(generateAdapter = true)
data class CodeFileSchema(
  val id: String,
  val projectId: String,
  val parentPath: String,
  val name: String,
  val path: String,
  val isFolder: Boolean,
  val languageId: String,
  val content: String,
  val updatedAt: Long,
)

@JsonClass(generateAdapter = true)
data class ProjectExportBundle(
  val schemaVersion: String = CODENOVA_SCHEMA_VERSION,
  val exportedAt: Long = System.currentTimeMillis(),
  val platform: String = "android",
  val project: CodeProjectSchema,
  val files: List<CodeFileSchema>,
)

data class OpenEditorTab(
  val fileId: String,
  val path: String,
  val name: String,
  val languageId: String,
  val content: String,
  val savedContent: String,
  val cursorLine: Int = 1,
  val cursorColumn: Int = 1,
) {
  val isDirty: Boolean
    get() = content != savedContent
}

data class LearningLesson(
  val id: String,
  val trackId: String,
  val title: String,
  val summary: String,
  val durationMinutes: Int,
  val difficulty: String,
  val languageId: String,
  val explanation: String,
  val keyConcepts: List<String>,
  val starterCode: String,
  val challengePrompt: String,
)

data class LearningTrack(
  val id: String,
  val title: String,
  val subtitle: String,
  val languageId: String,
  val lessons: List<LearningLesson>,
)
