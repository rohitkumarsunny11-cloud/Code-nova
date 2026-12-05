package com.example.settings

import com.example.database.UserSettingsEntity
import com.example.model.EditorColorSchemeOption
import com.example.model.EditorFontFamilyOption
import com.example.model.EditorSettings
import com.example.model.ThemeMode

object SettingsMapper {
  fun toEntity(settings: EditorSettings): UserSettingsEntity =
    UserSettingsEntity(
      id = 1,
      themeMode = settings.themeMode.name,
      editorTheme = settings.editorTheme.name,
      fontSizeSp = settings.fontSizeSp.coerceIn(11, 24),
      fontFamily = settings.fontFamily.name,
      tabSize = settings.tabSize.coerceIn(2, 8),
      wordWrap = settings.wordWrap,
      minimap = settings.minimap,
      lineNumbers = settings.lineNumbers,
      autoSave = settings.autoSave,
      terminalVisible = settings.terminalVisible,
      compactExplorer = settings.compactExplorer,
      showSymbolToolbar = settings.showSymbolToolbar,
      hardwareTabInsertsSpaces = settings.hardwareTabInsertsSpaces,
      autoCloseBrackets = settings.autoCloseBrackets,
      judge0BaseUrl = settings.judge0BaseUrl.trim().ifBlank { "https://ce.judge0.com" },
      judge0ApiKey = settings.judge0ApiKey.trim(),
      updatedAt = System.currentTimeMillis(),
    )

  fun fromEntity(entity: UserSettingsEntity): EditorSettings =
    EditorSettings(
      themeMode = ThemeMode.entries.firstOrNull { it.name == entity.themeMode } ?: ThemeMode.DARK,
      editorTheme =
        EditorColorSchemeOption.entries.firstOrNull { it.name == entity.editorTheme }
          ?: EditorColorSchemeOption.NOVA_NAVY,
      fontSizeSp = entity.fontSizeSp.coerceIn(11, 24),
      fontFamily =
        EditorFontFamilyOption.entries.firstOrNull { it.name == entity.fontFamily }
          ?: EditorFontFamilyOption.JETBRAINS_MONO,
      tabSize = entity.tabSize.coerceIn(2, 8),
      wordWrap = entity.wordWrap,
      minimap = entity.minimap,
      lineNumbers = entity.lineNumbers,
      autoSave = entity.autoSave,
      terminalVisible = entity.terminalVisible,
      compactExplorer = entity.compactExplorer,
      showSymbolToolbar = entity.showSymbolToolbar,
      hardwareTabInsertsSpaces = entity.hardwareTabInsertsSpaces,
      autoCloseBrackets = entity.autoCloseBrackets,
      judge0BaseUrl = entity.judge0BaseUrl,
      judge0ApiKey = entity.judge0ApiKey,
    )
}
