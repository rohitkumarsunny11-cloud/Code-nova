package com.example.runtime

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus

interface CodeExecutionRuntime {
  suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse
}

class SqlLocalRuntime : SqlRuntime {

  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    val start = System.currentTimeMillis()
    val statements = splitSqlStatements(request.sourceCode)
    if (statements.isEmpty()) {
      return ExecutionResponse(
        status = ExecutionStatus.ERROR,
        stderr = "No SQL statements found to execute.",
        exitCode = 1,
        durationMs = System.currentTimeMillis() - start,
        runtimeLabel = "On-Device SQLite",
        compilationStatus = "Empty Input",
      )
    }

    val outputLog = StringBuilder()
    var lastColumns: List<String> = emptyList()
    var lastRows: List<List<String>> = emptyList()

    var db: SQLiteDatabase? = null
    return try {
      db = SQLiteDatabase.create(null)
      for ((index, stmt) in statements.withIndex()) {
        val trimmed = stmt.trim()
        val upper = trimmed.uppercase()
        if (upper.startsWith("SELECT") || upper.startsWith("PRAGMA") || upper.startsWith("WITH")) {
          db.rawQuery(trimmed, null).use { cursor ->
            val cols = cursor.columnNames.toList()
            val rows = mutableListOf<List<String>>()
            while (cursor.moveToNext() && rows.size < 200) {
              val row =
                List(cols.size) { colIdx ->
                  when (cursor.getType(colIdx)) {
                    android.database.Cursor.FIELD_TYPE_NULL -> "NULL"
                    android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(colIdx).toString()
                    android.database.Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(colIdx).toString()
                    android.database.Cursor.FIELD_TYPE_BLOB -> "<BLOB>"
                    else -> cursor.getString(colIdx) ?: ""
                  }
                }
              rows += row
            }
            lastColumns = cols
            lastRows = rows
            outputLog.appendLine("Query #${index + 1}: ${rows.size} row(s) returned")
            if (cols.isNotEmpty()) {
              outputLog.appendLine(cols.joinToString(" | "))
              outputLog.appendLine(cols.joinToString("-+-") { "---" })
              rows.forEach { row -> outputLog.appendLine(row.joinToString(" | ")) }
            }
          }
        } else {
          db.execSQL(trimmed)
          outputLog.appendLine("Statement #${index + 1}: Executed successfully")
        }
      }

      ExecutionResponse(
        status = ExecutionStatus.SUCCESS,
        stdout = outputLog.toString().trimEnd(),
        exitCode = 0,
        durationMs = System.currentTimeMillis() - start,
        sqlColumns = lastColumns,
        sqlRows = lastRows,
        runtimeLabel = "On-Device SQLite",
        compilationStatus = "SQL Parsed & Executed",
      )
    } catch (ex: Exception) {
      ExecutionResponse(
        status = ExecutionStatus.ERROR,
        stdout = outputLog.toString().trimEnd(),
        stderr = ex.message ?: "SQLite execution failed",
        exitCode = 1,
        durationMs = System.currentTimeMillis() - start,
        runtimeLabel = "On-Device SQLite",
        compilationStatus = "SQL Error",
      )
    } finally {
      db?.close()
    }
  }

  companion object {
    fun splitSqlStatements(sql: String): List<String> {
      val results = mutableListOf<String>()
      val current = StringBuilder()
      var inSingleQuote = false
      var inDoubleQuote = false
      var inLineComment = false
      var i = 0
      while (i < sql.length) {
        val c = sql[i]
        val next = sql.getOrNull(i + 1)
        when {
          inLineComment -> {
            if (c == '\n') inLineComment = false
          }
          !inSingleQuote && !inDoubleQuote && c == '-' && next == '-' -> {
            inLineComment = true
            i++
          }
          !inDoubleQuote && c == '\'' -> {
            inSingleQuote = !inSingleQuote
            current.append(c)
          }
          !inSingleQuote && c == '"' -> {
            inDoubleQuote = !inDoubleQuote
            current.append(c)
          }
          !inSingleQuote && !inDoubleQuote && c == ';' -> {
            val stmt = current.toString().trim()
            if (stmt.isNotEmpty()) results += stmt
            current.clear()
          }
          else -> current.append(c)
        }
        i++
      }
      val tail = current.toString().trim()
      if (tail.isNotEmpty()) results += tail
      return results
    }
  }
}
