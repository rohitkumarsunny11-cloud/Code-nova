package com.example.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

data class SyntaxPalette(
  val keyword: Color,
  val string: Color,
  val comment: Color,
  val number: Color,
  val type: Color,
  val tag: Color,
  val operator: Color,
  val searchMatchBg: Color,
)

object CodeSyntaxHighlighter {

  private val commonKeywords =
    setOf(
      "function", "const", "let", "var", "return", "if", "else", "for", "while", "switch",
      "case", "break", "continue", "import", "export", "from", "default", "class", "extends",
      "new", "try", "catch", "finally", "throw", "async", "await", "def", "elif", "lambda",
      "with", "as", "pass", "yield", "in", "is", "not", "and", "or", "true", "false", "null",
      "None", "True", "False", "public", "private", "protected", "static", "void", "int",
      "float", "double", "char", "bool", "boolean", "string", "interface", "struct", "package",
      "func", "go", "defer", "select", "from", "where", "insert", "into", "values", "create",
      "table", "primary", "key", "order", "by", "group", "having", "join", "left", "on", "as",
      "echo", "foreach", "require", "include", "puts", "end", "do", "module", "using",
      "namespace", "std", "cout", "printf", "SELECT", "FROM", "WHERE", "CREATE", "TABLE",
      "INSERT", "INTO", "VALUES", "ORDER", "BY", "GROUP", "HAVING", "JOIN", "LEFT", "ON",
      "PRIMARY", "KEY", "NOT", "NULL", "INTEGER", "TEXT", "DESC", "ASC", "AND", "OR", "AS",
      "COUNT", "SUM", "PRAGMA", "WITH",
    )

  private val typeTokens =
    setOf(
      "String", "Int", "Integer", "Boolean", "Console", "console", "Math", "JSON", "Array",
      "Map", "Set", "Promise", "List", "vector", "fmt", "System", "document", "window",
      "INTEGER", "TEXT", "REAL", "BLOB", "WorkspaceStats",
    )

  fun highlight(
    text: String,
    languageId: String,
    palette: SyntaxPalette,
    searchQuery: String = "",
  ): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
      append(text)
      var i = 0
      val n = text.length

      while (i < n) {
        val c = text[i]
        val next = text.getOrNull(i + 1)

        // Line comments: //, #, --
        if (
          (c == '/' && next == '/') ||
            (c == '-' && next == '-') ||
            (c == '#' && languageId in setOf("python", "ruby", "php"))
        ) {
          val end = text.indexOf('\n', i).let { if (it == -1) n else it }
          addStyle(
            SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic),
            i,
            end,
          )
          i = end
          continue
        }

        // Block comments /* ... */ or <!-- ... -->
        if (c == '/' && next == '*') {
          val end = text.indexOf("*/", i + 2).let { if (it == -1) n else it + 2 }
          addStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic), i, end)
          i = end
          continue
        }
        if (c == '<' && text.startsWith("<!--", i)) {
          val end = text.indexOf("-->", i + 4).let { if (it == -1) n else it + 3 }
          addStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic), i, end)
          i = end
          continue
        }

        // Strings: ', ", `
        if (c == '\'' || c == '"' || c == '`') {
          var j = i + 1
          while (j < n) {
            if (text[j] == '\\') {
              j += 2
              continue
            }
            if (text[j] == c) {
              j++
              break
            }
            j++
          }
          addStyle(SpanStyle(color = palette.string), i, j.coerceAtMost(n))
          i = j
          continue
        }

        // HTML/XML tags
        if (languageId == "html" && c == '<') {
          val end = text.indexOf('>', i).let { if (it == -1) n else it + 1 }
          addStyle(SpanStyle(color = palette.tag, fontWeight = FontWeight.Medium), i, end)
          i = end
          continue
        }

        // Numbers
        if (c.isDigit() && (i == 0 || !text[i - 1].isLetterOrDigit())) {
          var j = i + 1
          while (j < n && (text[j].isDigit() || text[j] == '.' || text[j] == 'x')) j++
          addStyle(SpanStyle(color = palette.number), i, j)
          i = j
          continue
        }

        // Identifiers / Keywords
        if (c.isLetter() || c == '_') {
          var j = i + 1
          while (j < n && (text[j].isLetterOrDigit() || text[j] == '_')) j++
          val word = text.substring(i, j)
          when {
            word in commonKeywords ->
              addStyle(SpanStyle(color = palette.keyword, fontWeight = FontWeight.SemiBold), i, j)
            word in typeTokens ->
              addStyle(SpanStyle(color = palette.type, fontWeight = FontWeight.Medium), i, j)
          }
          i = j
          continue
        }

        if (c in "{}()[]") {
          addStyle(SpanStyle(color = palette.operator, fontWeight = FontWeight.SemiBold), i, i + 1)
        }
        i++
      }

      if (searchQuery.isNotBlank()) {
        var idx = text.indexOf(searchQuery, ignoreCase = true)
        while (idx >= 0) {
          addStyle(
            SpanStyle(background = palette.searchMatchBg, fontWeight = FontWeight.Bold),
            idx,
            (idx + searchQuery.length).coerceAtMost(n),
          )
          idx = text.indexOf(searchQuery, idx + searchQuery.length, ignoreCase = true)
        }
      }
    }
  }

  fun visualTransformation(
    languageId: String,
    palette: SyntaxPalette,
    searchQuery: String = "",
  ): VisualTransformation = VisualTransformation { text ->
    TransformedText(
      highlight(text.text, languageId, palette, searchQuery),
      OffsetMapping.Identity,
    )
  }
}
