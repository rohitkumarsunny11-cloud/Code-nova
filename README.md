# CodeNova — Native Android Coding IDE

**Tagline:** *Code Beyond Limits.*

CodeNova is a native Android coding IDE built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Navigation Compose**, **Room Database**, **DataStore**, **Storage Access Framework (SAF)**, and sandboxed on-device & remote runtimes.

## Modular Package Architecture

- `com.example.model` & `com.example.domain` — Cross-platform data contracts (`CodeProjectSchema`, `CodeFileSchema`, `ProjectExportBundle` v1.0.0, `EditorSettings`, `LanguageConfig`, `CodeNovaDomain`).
- `com.example.config` — Central `LanguageRegistry` (12 languages with honest runtime classification) and `AcademyCurriculum`.
- `com.example.database` — Room persistence (`ProjectEntity`, `ProjectFileEntity`, `ExecutionHistoryEntity`, `UserSettingsEntity`, `ProjectDao`, `UserSettingsDao`, `CodeNovaDatabase`).
- `com.example.data` & `com.example.services` — Repository layer (`ProjectRepository`, `SettingsRepository`, `CodeNovaDataModule`).
- `com.example.storage` — Android Storage Access Framework helper (`SafProjectStorage`) and Moshi/ZIP serialization (`ProjectSerializer`).
- `com.example.editor` — Native Compose code editor shortcuts (`EditorShortcuts`: `Ctrl+S`, `Ctrl+F`, `Ctrl+Enter`/`F5`, `Ctrl+/`, `Ctrl+W`, `Tab` spaces) and auto-closing brackets.
- `com.example.runtime` — Modular execution interfaces & adapters:
  - `JavaScriptRuntime` (`JavaScriptBrowserRuntime`): Isolated headless `WebView` sandbox with `blockNetworkLoads = true`, disabled file/content access, console capture, and execution timeout.
  - `HTMLPreviewRuntime` (`HtmlPreviewRuntime`): Sandboxed HTML/CSS live preview with strict Content-Security-Policy and linked project CSS/JS injection.
  - `SqlRuntime` (`SqlLocalRuntime`): Offline on-device `SQLiteDatabase.create(null)` in-memory relational engine with tabular result output.
  - `PythonRuntime` (`ModularPythonRuntime`) & `RemoteExecutionRuntime` (`RemoteCompilerRuntime`): Future local Python module interface + Judge0 CE remote execution adapter for Python, TypeScript, C, C++, Java, PHP, Ruby, and Go.
- `com.example.settings` — Room/DataStore settings mapping (`SettingsMapper`).
- `com.example.utils` — Multi-language `CodeSyntaxHighlighter` and static `CodeDiagnostics` analyzer.
- `com.example.ui` & `com.example.navigation` — Splash screen, Home Dashboard, Adaptive Workspace IDE (phones portrait/landscape & tablets), Projects, Playground, Language Library, Programming Academy, Settings, and About.

## Build & Test Instructions

Compile debug APK:
```bash
gradle :app:assembleDebug
```

Run JVM unit & Robolectric UI tests:
```bash
gradle :app:testDebugUnitTest
```
