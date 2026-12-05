package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.editor.EditorShortcutAction
import com.example.editor.EditorShortcuts
import com.example.model.EditorColorSchemeOption
import com.example.model.EditorFontFamilyOption
import com.example.model.EditorSettings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCodeNovaColors
import com.example.utils.CodeDiagnostics
import com.example.utils.CodeSyntaxHighlighter

@Composable
fun CodeEditorPane(
  code: String,
  languageId: String,
  settings: EditorSettings,
  findReplaceVisible: Boolean,
  onToggleFindReplace: (Boolean) -> Unit,
  onCodeChange: (String) -> Unit,
  onCursorChanged: (line: Int, column: Int) -> Unit,
  onShortcutSave: () -> Unit = {},
  onShortcutRun: () -> Unit = {},
  onShortcutCloseTab: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val ext = LocalCodeNovaColors.current
  val (resolvedEditorBg, resolvedGutterBg, resolvedTextColor) =
    when (settings.editorTheme) {
      EditorColorSchemeOption.NOVA_NAVY ->
        Triple(ext.editorBg, ext.gutterBg, MaterialTheme.colorScheme.onBackground)
      EditorColorSchemeOption.NEBULA_PURPLE ->
        Triple(Color(0xFF0E0922), Color(0xFF150E32), Color(0xFFF3E8FF))
      EditorColorSchemeOption.DAYLIGHT_CRISP ->
        Triple(Color(0xFFFBFCFF), Color(0xFFF1F5F9), Color(0xFF0F172A))
      EditorColorSchemeOption.HIGH_CONTRAST ->
        Triple(Color(0xFF000000), Color(0xFF0D0D0D), Color(0xFFFFFFFF))
    }

  var searchQuery by remember { mutableStateOf("") }
  var replaceQuery by remember { mutableStateOf("") }

  var fieldValue by
    remember(languageId) { mutableStateOf(TextFieldValue(text = code, selection = TextRange(0))) }
  if (fieldValue.text != code) {
    val safeCursor = fieldValue.selection.start.coerceIn(0, code.length)
    fieldValue = TextFieldValue(text = code, selection = TextRange(safeCursor))
  }

  val fontFamily =
    when (settings.fontFamily) {
      EditorFontFamilyOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
      EditorFontFamilyOption.SYSTEM_MONOSPACE -> FontFamily.Monospace
    }

  val visualTransformation =
    remember(languageId, ext.syntax, searchQuery) {
      CodeSyntaxHighlighter.visualTransformation(languageId, ext.syntax, searchQuery)
    }

  val lineCount = remember(fieldValue.text) { fieldValue.text.count { it == '\n' } + 1 }
  val matchCount =
    remember(fieldValue.text, searchQuery) {
      if (searchQuery.isBlank()) 0
      else Regex.escape(searchQuery).toRegex(RegexOption.IGNORE_CASE).findAll(fieldValue.text).count()
    }

  val verticalScroll = rememberScrollState()
  val horizontalScroll = rememberScrollState()

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(resolvedEditorBg)
        .onPreviewKeyEvent { keyEvent ->
          when (EditorShortcuts.resolveShortcut(keyEvent, settings.hardwareTabInsertsSpaces)) {
            EditorShortcutAction.Save -> {
              onShortcutSave()
              true
            }
            EditorShortcutAction.ToggleFindReplace -> {
              onToggleFindReplace(!findReplaceVisible)
              true
            }
            EditorShortcutAction.RunCode -> {
              onShortcutRun()
              true
            }
            EditorShortcutAction.CloseTab -> {
              onShortcutCloseTab()
              true
            }
            EditorShortcutAction.ToggleLineComment -> {
              val toggled = EditorShortcuts.toggleCommentOnCurrentLine(fieldValue, languageId)
              fieldValue = toggled
              onCodeChange(toggled.text)
              true
            }
            EditorShortcutAction.InsertTabSpaces -> {
              val spaces = " ".repeat(settings.tabSize)
              val start = fieldValue.selection.start.coerceIn(0, fieldValue.text.length)
              val end = fieldValue.selection.end.coerceIn(0, fieldValue.text.length)
              val nextText = fieldValue.text.replaceRange(start, end, spaces)
              fieldValue = TextFieldValue(nextText, TextRange(start + spaces.length))
              onCodeChange(nextText)
              true
            }
            null -> false
          }
        }
  ) {
    AnimatedVisibility(visible = findReplaceVisible) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().border(1.dp, ext.border),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Default.Search, contentDescription = "Find", modifier = Modifier.width(18.dp))
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = { Text("Find...") },
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("find_input"),
            )
            Text(
              text = if (searchQuery.isBlank()) "0" else "$matchCount",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            IconButton(
              onClick = { onToggleFindReplace(false) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.Close, contentDescription = "Close find and replace")
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              Icons.Default.FindReplace,
              contentDescription = "Replace",
              modifier = Modifier.width(18.dp),
            )
            OutlinedTextField(
              value = replaceQuery,
              onValueChange = { replaceQuery = it },
              placeholder = { Text("Replace with...") },
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("replace_input"),
            )
            TextButton(
              onClick = {
                if (searchQuery.isNotBlank()) {
                  val idx = fieldValue.text.indexOf(searchQuery, ignoreCase = true)
                  if (idx >= 0) {
                    val updated =
                      fieldValue.text.replaceRange(idx, idx + searchQuery.length, replaceQuery)
                    onCodeChange(updated)
                  }
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("One")
            }
            TextButton(
              onClick = {
                if (searchQuery.isNotBlank()) {
                  val updated = fieldValue.text.replace(searchQuery, replaceQuery, ignoreCase = true)
                  onCodeChange(updated)
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("All")
            }
          }
        }
      }
    }

    // Main Editor Surface (Gutter + TextField + Optional Minimap)
    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val editorRowModifier =
        if (settings.wordWrap) {
          Modifier.weight(1f).fillMaxHeight().verticalScroll(verticalScroll)
        } else {
          Modifier.weight(1f).fillMaxHeight().verticalScroll(verticalScroll).horizontalScroll(horizontalScroll)
        }

      Row(modifier = editorRowModifier.padding(vertical = 10.dp)) {
        if (settings.lineNumbers) {
          Column(
            modifier =
              Modifier
                .background(resolvedGutterBg)
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.End,
          ) {
            for (lineNum in 1..lineCount) {
              Text(
                text = lineNum.toString(),
                style =
                  TextStyle(
                    fontFamily = fontFamily,
                    fontSize = (settings.fontSizeSp - 1).sp,
                    lineHeight = (settings.fontSizeSp + 7).sp,
                    color = resolvedTextColor.copy(alpha = 0.55f),
                  ),
              )
            }
          }
        }

        val textStyle =
          TextStyle(
            fontFamily = fontFamily,
            fontSize = settings.fontSizeSp.sp,
            lineHeight = (settings.fontSizeSp + 7).sp,
            color = resolvedTextColor,
          )

        BasicTextField(
          value = fieldValue,
          onValueChange = { incoming ->
            val indented = applyAutoIndentIfNewline(fieldValue, incoming, settings.tabSize)
            val adjusted =
              if (indented === incoming) {
                EditorShortcuts.applyAutoCloseBracketIfTyped(
                  previous = fieldValue,
                  incoming = incoming,
                  enabled = settings.autoCloseBrackets,
                )
              } else indented
            fieldValue = adjusted
            val (ln, col) = CodeDiagnostics.computeCursorPosition(adjusted.text, adjusted.selection.start)
            onCursorChanged(ln, col)
            if (adjusted.text != code) {
              onCodeChange(adjusted.text)
            }
          },
          textStyle = textStyle,
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          visualTransformation = visualTransformation,
          modifier =
            Modifier
              .let { base -> if (settings.wordWrap) base.fillMaxWidth() else base.width(1200.dp) }
              .padding(horizontal = 12.dp)
              .testTag("code_editor_input"),
        )
      }

      if (settings.minimap) {
        CodeMinimap(
          code = fieldValue.text,
          modifier =
            Modifier
              .width(42.dp)
              .fillMaxHeight()
              .background(resolvedGutterBg.copy(alpha = 0.75f))
              .border(1.dp, ext.border.copy(alpha = 0.4f))
              .padding(4.dp),
        )
      }
    }

    // Touch-friendly developer quick-symbol bar
    if (settings.showSymbolToolbar) {
      val symbols = listOf("TAB", "{", "}", "(", ")", "[", "]", ";", "\"", "'", "=", "=>")
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.border.copy(alpha = 0.5f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag("symbol_toolbar"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        symbols.forEach { sym ->
          val insertText = if (sym == "TAB") " ".repeat(settings.tabSize) else sym
          Box(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                .clickable {
                  val cursor = fieldValue.selection.start.coerceIn(0, fieldValue.text.length)
                  val end = fieldValue.selection.end.coerceIn(0, fieldValue.text.length)
                  val nextText = fieldValue.text.replaceRange(cursor, end, insertText)
                  val nextPos = cursor + insertText.length
                  fieldValue = TextFieldValue(nextText, TextRange(nextPos))
                  onCodeChange(nextText)
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = sym,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CodeMinimap(code: String, modifier: Modifier = Modifier) {
  val lines = remember(code) { code.lines().take(90) }
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    lines.forEach { line ->
      val ratio = (line.trim().length / 60f).coerceIn(0.08f, 1f)
      val isComment = line.trimStart().startsWith("//") || line.trimStart().startsWith("#")
      Box(
        modifier =
          Modifier
            .fillMaxWidth(ratio)
            .height(2.dp)
            .background(
              if (isComment) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
              else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            )
      )
    }
  }
}

private fun applyAutoIndentIfNewline(
  previous: TextFieldValue,
  incoming: TextFieldValue,
  tabSize: Int,
): TextFieldValue {
  if (incoming.text.length != previous.text.length + 1) return incoming
  val cursor = incoming.selection.start
  if (cursor <= 0 || cursor > incoming.text.length) return incoming
  if (incoming.text[cursor - 1] != '\n') return incoming

  val beforeNewline = incoming.text.substring(0, cursor - 1)
  val prevLine = beforeNewline.substringAfterLast('\n')
  val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }
  val trimmed = prevLine.trimEnd()
  val extraIndent =
    if (trimmed.endsWith("{") || trimmed.endsWith(":") || trimmed.endsWith("(")) {
      " ".repeat(tabSize)
    } else {
      ""
    }
  val inserted = baseIndent + extraIndent
  if (inserted.isEmpty()) return incoming

  val nextText = incoming.text.substring(0, cursor) + inserted + incoming.text.substring(cursor)
  return incoming.copy(text = nextText, selection = TextRange(cursor + inserted.length))
}
