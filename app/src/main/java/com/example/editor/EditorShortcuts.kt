package com.example.editor

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

sealed class EditorShortcutAction {
  data object Save : EditorShortcutAction()

  data object ToggleFindReplace : EditorShortcutAction()

  data object RunCode : EditorShortcutAction()

  data object CloseTab : EditorShortcutAction()

  data object ToggleLineComment : EditorShortcutAction()

  data object InsertTabSpaces : EditorShortcutAction()
}

object EditorShortcuts {

  fun resolveShortcut(
    event: KeyEvent,
    hardwareTabInsertsSpaces: Boolean,
  ): EditorShortcutAction? {
    if (event.type != KeyEventType.KeyDown) return null
    val primaryMod = event.isCtrlPressed || event.isMetaPressed

    return when {
      primaryMod && event.key == Key.S -> EditorShortcutAction.Save
      primaryMod && event.key == Key.F -> EditorShortcutAction.ToggleFindReplace
      primaryMod && (event.key == Key.Enter || event.key == Key.NumPadEnter) ->
        EditorShortcutAction.RunCode
      event.key == Key.F5 -> EditorShortcutAction.RunCode
      primaryMod && event.key == Key.W -> EditorShortcutAction.CloseTab
      primaryMod && event.key == Key.Slash -> EditorShortcutAction.ToggleLineComment
      hardwareTabInsertsSpaces && event.key == Key.Tab -> EditorShortcutAction.InsertTabSpaces
      else -> null
    }
  }

  fun toggleCommentOnCurrentLine(
    value: TextFieldValue,
    languageId: String,
  ): TextFieldValue {
    val prefix =
      when (languageId) {
        "python", "ruby" -> "# "
        "sql" -> "-- "
        else -> "// "
      }
    val cursor = value.selection.start.coerceIn(0, value.text.length)
    val lineStart = value.text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
    val lineEnd = value.text.indexOf('\n', cursor).let { if (it == -1) value.text.length else it }
    val currentLine = value.text.substring(lineStart, lineEnd)

    val trimmed = currentLine.trimStart()
    val indentLen = currentLine.length - trimmed.length
    val updatedLine =
      if (trimmed.startsWith(prefix.trimEnd())) {
        val removeCount = if (trimmed.startsWith(prefix)) prefix.length else prefix.trimEnd().length
        currentLine.take(indentLen) + trimmed.drop(removeCount)
      } else {
        currentLine.take(indentLen) + prefix + trimmed
      }
    val nextText = value.text.replaceRange(lineStart, lineEnd, updatedLine)
    val delta = updatedLine.length - currentLine.length
    val nextCursor = (cursor + delta).coerceIn(0, nextText.length)
    return TextFieldValue(nextText, TextRange(nextCursor))
  }

  fun applyAutoCloseBracketIfTyped(
    previous: TextFieldValue,
    incoming: TextFieldValue,
    enabled: Boolean,
  ): TextFieldValue {
    if (!enabled || incoming.text.length != previous.text.length + 1) return incoming
    val cursor = incoming.selection.start
    if (cursor <= 0 || cursor > incoming.text.length) return incoming
    val pair =
      when (incoming.text[cursor - 1]) {
        '(' -> ')'
        '[' -> ']'
        '{' -> '}'
        '"' -> '"'
        '\'' -> '\''
        else -> return incoming
      }
    val nextChar = incoming.text.getOrNull(cursor)
    if (nextChar != null && !nextChar.isWhitespace() && nextChar !in listOf(')', ']', '}', ',', ';')) {
      return incoming
    }
    val nextText = incoming.text.substring(0, cursor) + pair + incoming.text.substring(cursor)
    return incoming.copy(text = nextText, selection = TextRange(cursor))
  }
}
