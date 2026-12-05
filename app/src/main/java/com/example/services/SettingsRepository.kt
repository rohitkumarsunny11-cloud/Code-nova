package com.example.services

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.database.UserSettingsDao
import com.example.model.EditorColorSchemeOption
import com.example.model.EditorFontFamilyOption
import com.example.model.EditorSettings
import com.example.model.ThemeMode
import com.example.settings.SettingsMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.codeNovaDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "codenova_settings")

class SettingsRepository(
  private val context: Context,
  private val userSettingsDao: UserSettingsDao? = null,
) {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val EDITOR_THEME = stringPreferencesKey("editor_theme")
    val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
    val FONT_FAMILY = stringPreferencesKey("font_family")
    val TAB_SIZE = intPreferencesKey("tab_size")
    val WORD_WRAP = booleanPreferencesKey("word_wrap")
    val MINIMAP = booleanPreferencesKey("minimap")
    val LINE_NUMBERS = booleanPreferencesKey("line_numbers")
    val AUTO_SAVE = booleanPreferencesKey("auto_save")
    val TERMINAL_VISIBLE = booleanPreferencesKey("terminal_visible")
    val COMPACT_EXPLORER = booleanPreferencesKey("compact_explorer")
    val SHOW_SYMBOL_TOOLBAR = booleanPreferencesKey("show_symbol_toolbar")
    val HARDWARE_TAB_SPACES = booleanPreferencesKey("hardware_tab_spaces")
    val AUTO_CLOSE_BRACKETS = booleanPreferencesKey("auto_close_brackets")
    val JUDGE0_BASE_URL = stringPreferencesKey("judge0_base_url")
    val JUDGE0_API_KEY = stringPreferencesKey("judge0_api_key")
  }

  val settings: Flow<EditorSettings> =
    context.codeNovaDataStore.data.map { prefs -> prefs.toEditorSettings() }

  suspend fun getRoomSettingsOnce(): EditorSettings? {
    return userSettingsDao?.getSettingsOnce()?.let { SettingsMapper.fromEntity(it) }
  }

  suspend fun updateSettings(transform: (EditorSettings) -> EditorSettings) {
    var updated = EditorSettings()
    context.codeNovaDataStore.edit { prefs ->
      val current = prefs.toEditorSettings()
      val next = transform(current)
      updated = next
      prefs[Keys.THEME_MODE] = next.themeMode.name
      prefs[Keys.EDITOR_THEME] = next.editorTheme.name
      prefs[Keys.FONT_SIZE_SP] = next.fontSizeSp.coerceIn(11, 24)
      prefs[Keys.FONT_FAMILY] = next.fontFamily.name
      prefs[Keys.TAB_SIZE] = next.tabSize.coerceIn(2, 8)
      prefs[Keys.WORD_WRAP] = next.wordWrap
      prefs[Keys.MINIMAP] = next.minimap
      prefs[Keys.LINE_NUMBERS] = next.lineNumbers
      prefs[Keys.AUTO_SAVE] = next.autoSave
      prefs[Keys.TERMINAL_VISIBLE] = next.terminalVisible
      prefs[Keys.COMPACT_EXPLORER] = next.compactExplorer
      prefs[Keys.SHOW_SYMBOL_TOOLBAR] = next.showSymbolToolbar
      prefs[Keys.HARDWARE_TAB_SPACES] = next.hardwareTabInsertsSpaces
      prefs[Keys.AUTO_CLOSE_BRACKETS] = next.autoCloseBrackets
      prefs[Keys.JUDGE0_BASE_URL] = next.judge0BaseUrl.trim().ifBlank { "https://ce.judge0.com" }
      prefs[Keys.JUDGE0_API_KEY] = next.judge0ApiKey.trim()
    }
    userSettingsDao?.upsertSettings(SettingsMapper.toEntity(updated))
  }

  suspend fun syncInitialSettingsToRoom() {
    if (userSettingsDao != null && userSettingsDao.getSettingsOnce() == null) {
      val current = settings.first()
      userSettingsDao.upsertSettings(SettingsMapper.toEntity(current))
    }
  }

  private fun Preferences.toEditorSettings(): EditorSettings {
    return EditorSettings(
      themeMode =
        this[Keys.THEME_MODE]?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
          ?: ThemeMode.DARK,
      editorTheme =
        this[Keys.EDITOR_THEME]?.let { name ->
          EditorColorSchemeOption.entries.firstOrNull { it.name == name }
        } ?: EditorColorSchemeOption.NOVA_NAVY,
      fontSizeSp = (this[Keys.FONT_SIZE_SP] ?: 14).coerceIn(11, 24),
      fontFamily =
        this[Keys.FONT_FAMILY]?.let { name ->
          EditorFontFamilyOption.entries.firstOrNull { it.name == name }
        } ?: EditorFontFamilyOption.JETBRAINS_MONO,
      tabSize = (this[Keys.TAB_SIZE] ?: 2).coerceIn(2, 8),
      wordWrap = this[Keys.WORD_WRAP] ?: true,
      minimap = this[Keys.MINIMAP] ?: true,
      lineNumbers = this[Keys.LINE_NUMBERS] ?: true,
      autoSave = this[Keys.AUTO_SAVE] ?: true,
      terminalVisible = this[Keys.TERMINAL_VISIBLE] ?: true,
      compactExplorer = this[Keys.COMPACT_EXPLORER] ?: false,
      showSymbolToolbar = this[Keys.SHOW_SYMBOL_TOOLBAR] ?: true,
      hardwareTabInsertsSpaces = this[Keys.HARDWARE_TAB_SPACES] ?: true,
      autoCloseBrackets = this[Keys.AUTO_CLOSE_BRACKETS] ?: true,
      judge0BaseUrl = this[Keys.JUDGE0_BASE_URL] ?: "https://ce.judge0.com",
      judge0ApiKey = this[Keys.JUDGE0_API_KEY] ?: "",
    )
  }
}
