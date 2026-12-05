package com.example.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val primaryLanguageId: String,
  val createdAt: Long,
  val updatedAt: Long,
  val schemaVersion: String,
)

@Entity(
  tableName = "project_files",
  foreignKeys =
    [
      ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("projectId"), Index(value = ["projectId", "path"], unique = true)],
)
data class ProjectFileEntity(
  @PrimaryKey val id: String,
  val projectId: String,
  val parentPath: String,
  val name: String,
  val path: String,
  val isFolder: Boolean,
  val languageId: String,
  val content: String,
  val updatedAt: Long,
)

@Entity(tableName = "execution_history", indices = [Index("executedAt")])
data class ExecutionHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val projectId: String?,
  val fileName: String,
  val languageId: String,
  val runtimeLabel: String,
  val status: String,
  val durationMs: Long,
  val outputPreview: String,
  val executedAt: Long,
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val themeMode: String,
  val editorTheme: String,
  val fontSizeSp: Int,
  val fontFamily: String,
  val tabSize: Int,
  val wordWrap: Boolean,
  val minimap: Boolean,
  val lineNumbers: Boolean,
  val autoSave: Boolean,
  val terminalVisible: Boolean,
  val compactExplorer: Boolean,
  val showSymbolToolbar: Boolean,
  val hardwareTabInsertsSpaces: Boolean,
  val autoCloseBrackets: Boolean,
  val judge0BaseUrl: String,
  val judge0ApiKey: String,
  val updatedAt: Long,
)
