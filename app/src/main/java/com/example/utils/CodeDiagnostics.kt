package com.example.utils

import com.example.model.DiagnosticSeverity
import com.example.model.ProblemDiagnostic

object CodeDiagnostics {

  fun analyze(filePath: String, content: String, languageId: String): List<ProblemDiagnostic> {
    val diagnostics = mutableListOf<ProblemDiagnostic>()
    val stack = ArrayDeque<Triple<Char, Int, Int>>()
    var line = 1
    var col = 1
    var inSingleQuote = false
    var inDoubleQuote = false
    var i = 0

    while (i < content.length) {
      val c = content[i]
      val next = content.getOrNull(i + 1)

      if (c == '\n') {
        if (inSingleQuote || inDoubleQuote) {
          if (languageId != "html" && languageId != "sql" && languageId != "css") {
            diagnostics +=
              ProblemDiagnostic(
                filePath = filePath,
                line = line,
                column = col,
                severity = DiagnosticSeverity.WARNING,
                message = "Unterminated string literal on line $line",
              )
            inSingleQuote = false
            inDoubleQuote = false
          }
        }
        line++
        col = 1
        i++
        continue
      }

      if (!inSingleQuote && !inDoubleQuote) {
        if ((c == '/' && next == '/') || (c == '-' && next == '-' && languageId == "sql")) {
          val eol = content.indexOf('\n', i)
          if (eol == -1) break
          i = eol
          continue
        }
      }

      if (c == '\\' && (inSingleQuote || inDoubleQuote)) {
        i += 2
        col += 2
        continue
      }

      when {
        c == '\'' && !inDoubleQuote -> inSingleQuote = !inSingleQuote
        c == '"' && !inSingleQuote -> inDoubleQuote = !inDoubleQuote
        !inSingleQuote && !inDoubleQuote && c in listOf('(', '[', '{') ->
          stack.addLast(Triple(c, line, col))
        !inSingleQuote && !inDoubleQuote && c in listOf(')', ']', '}') -> {
          val expected =
            when (c) {
              ')' -> '('
              ']' -> '['
              else -> '{'
            }
          if (stack.isEmpty() || stack.last().first != expected) {
            diagnostics +=
              ProblemDiagnostic(
                filePath = filePath,
                line = line,
                column = col,
                severity = DiagnosticSeverity.ERROR,
                message = "Unexpected closing '$c'",
              )
          } else {
            stack.removeLast()
          }
        }
      }
      col++
      i++
    }

    while (stack.isNotEmpty()) {
      val (openChar, openLine, openCol) = stack.removeLast()
      diagnostics +=
        ProblemDiagnostic(
          filePath = filePath,
          line = openLine,
          column = openCol,
          severity = DiagnosticSeverity.ERROR,
          message = "Unclosed '$openChar' opened at line $openLine:$openCol",
        )
    }

    if (languageId == "sql" && content.isNotBlank() && !content.trimEnd().endsWith(";")) {
      diagnostics +=
        ProblemDiagnostic(
          filePath = filePath,
          line = line,
          column = col,
          severity = DiagnosticSeverity.INFO,
          message = "Tip: End SQL statements with a semicolon ';' for multi-query batches.",
        )
    }

    return diagnostics
  }

  fun computeCursorPosition(text: String, cursorIndex: Int): Pair<Int, Int> {
    val safeIndex = cursorIndex.coerceIn(0, text.length)
    var line = 1
    var col = 1
    for (i in 0 until safeIndex) {
      if (text[i] == '\n') {
        line++
        col = 1
      } else {
        col++
      }
    }
    return line to col
  }
}
