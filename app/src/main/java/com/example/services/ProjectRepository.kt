package com.example.services

import com.example.config.LanguageRegistry
import com.example.database.ExecutionHistoryEntity
import com.example.database.ProjectDao
import com.example.database.ProjectEntity
import com.example.database.ProjectFileEntity
import com.example.model.CODENOVA_SCHEMA_VERSION
import com.example.model.CodeFileSchema
import com.example.model.CodeProjectSchema
import com.example.model.MAX_IMPORT_BYTES
import com.example.model.ProjectExportBundle
import java.util.UUID
import kotlinx.coroutines.flow.Flow

sealed class RepoResult<out T> {
  data class Success<T>(val data: T) : RepoResult<T>()

  data class Error(val message: String) : RepoResult<Nothing>()
}

class ProjectRepository(private val dao: ProjectDao) {

  val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
  val executionHistory: Flow<List<ExecutionHistoryEntity>> = dao.observeExecutionHistory()

  fun observeProject(projectId: String): Flow<ProjectEntity?> = dao.observeProjectById(projectId)

  fun observeFiles(projectId: String): Flow<List<ProjectFileEntity>> =
    dao.observeFilesForProject(projectId)

  suspend fun ensureSeededWorkspace(): ProjectEntity {
    val existing = dao.getAllProjectsOnce()
    if (existing.isNotEmpty()) {
      return existing.first()
    }
    val now = System.currentTimeMillis()
    val jsProjectId = "proj_starter_web"
    val jsProject =
      ProjectEntity(
        id = jsProjectId,
        name = "Nova Web & JS Starter",
        description = "Offline HTML, CSS, and JavaScript workspace with live preview.",
        primaryLanguageId = "html",
        createdAt = now,
        updatedAt = now,
        schemaVersion = CODENOVA_SCHEMA_VERSION,
      )
    val jsFiles =
      listOf(
        ProjectFileEntity(
          id = "file_src_folder",
          projectId = jsProjectId,
          parentPath = "",
          name = "src",
          path = "src",
          isFolder = true,
          languageId = "plaintext",
          content = "",
          updatedAt = now,
        ),
        ProjectFileEntity(
          id = "file_index_html",
          projectId = jsProjectId,
          parentPath = "",
          name = "index.html",
          path = "index.html",
          isFolder = false,
          languageId = "html",
          content = LanguageRegistry.getById("html").starterCode,
          updatedAt = now,
        ),
        ProjectFileEntity(
          id = "file_styles_css",
          projectId = jsProjectId,
          parentPath = "src",
          name = "styles.css",
          path = "src/styles.css",
          isFolder = false,
          languageId = "css",
          content = LanguageRegistry.getById("css").starterCode,
          updatedAt = now,
        ),
        ProjectFileEntity(
          id = "file_app_js",
          projectId = jsProjectId,
          parentPath = "src",
          name = "main.js",
          path = "src/main.js",
          isFolder = false,
          languageId = "javascript",
          content = LanguageRegistry.getById("javascript").starterCode,
          updatedAt = now,
        ),
      )

    val sqlProjectId = "proj_starter_sql"
    val sqlProject =
      ProjectEntity(
        id = sqlProjectId,
        name = "SQLite Analytics Lab",
        description = "Offline relational database queries powered by on-device SQLite.",
        primaryLanguageId = "sql",
        createdAt = now - 10_000L,
        updatedAt = now - 10_000L,
        schemaVersion = CODENOVA_SCHEMA_VERSION,
      )
    val sqlFiles =
      listOf(
        ProjectFileEntity(
          id = "file_queries_sql",
          projectId = sqlProjectId,
          parentPath = "",
          name = "queries.sql",
          path = "queries.sql",
          isFolder = false,
          languageId = "sql",
          content = LanguageRegistry.getById("sql").starterCode,
          updatedAt = now - 10_000L,
        )
      )

    dao.insertProjectWithFiles(jsProject, jsFiles)
    dao.insertProjectWithFiles(sqlProject, sqlFiles)
    return jsProject
  }

  suspend fun createProject(
    name: String,
    description: String,
    primaryLanguageId: String,
  ): RepoResult<ProjectEntity> {
    val cleanName = name.trim()
    if (cleanName.isBlank()) {
      return RepoResult.Error("Project name cannot be empty.")
    }
    val now = System.currentTimeMillis()
    val lang = LanguageRegistry.getById(primaryLanguageId)
    val project =
      ProjectEntity(
        id = "proj_${UUID.randomUUID().toString().take(8)}",
        name = cleanName,
        description = description.trim().ifBlank { "${lang.displayName} project" },
        primaryLanguageId = lang.id,
        createdAt = now,
        updatedAt = now,
        schemaVersion = CODENOVA_SCHEMA_VERSION,
      )
    val entryFile =
      ProjectFileEntity(
        id = "file_${UUID.randomUUID().toString().take(8)}",
        projectId = project.id,
        parentPath = "",
        name = lang.defaultFilename,
        path = lang.defaultFilename,
        isFolder = false,
        languageId = lang.id,
        content = lang.starterCode,
        updatedAt = now,
      )
    dao.insertProjectWithFiles(project, listOf(entryFile))
    return RepoResult.Success(project)
  }

  suspend fun renameProject(projectId: String, newName: String): RepoResult<Unit> {
    val clean = newName.trim()
    if (clean.isBlank()) return RepoResult.Error("Project name cannot be blank.")
    val existing = dao.getProjectById(projectId) ?: return RepoResult.Error("Project not found.")
    dao.updateProject(existing.copy(name = clean, updatedAt = System.currentTimeMillis()))
    return RepoResult.Success(Unit)
  }

  suspend fun duplicateProject(projectId: String): RepoResult<ProjectEntity> {
    val source = dao.getProjectById(projectId) ?: return RepoResult.Error("Project not found.")
    val sourceFiles = dao.getFilesForProjectOnce(projectId)
    val now = System.currentTimeMillis()
    val newId = "proj_${UUID.randomUUID().toString().take(8)}"
    val cloned =
      source.copy(
        id = newId,
        name = "${source.name} Copy",
        createdAt = now,
        updatedAt = now,
      )
    val clonedFiles =
      sourceFiles.map { file ->
        file.copy(
          id = "file_${UUID.randomUUID().toString().take(8)}",
          projectId = newId,
          updatedAt = now,
        )
      }
    dao.insertProjectWithFiles(cloned, clonedFiles)
    return RepoResult.Success(cloned)
  }

  suspend fun deleteProject(projectId: String) {
    dao.deleteProjectById(projectId)
  }

  suspend fun createFileOrFolder(
    projectId: String,
    parentPath: String,
    name: String,
    isFolder: Boolean,
    initialContent: String? = null,
    explicitLanguageId: String? = null,
  ): RepoResult<ProjectFileEntity> {
    val sanitizedName = sanitizeSegment(name)
      ?: return RepoResult.Error("Invalid name. Avoid '/', '..', and control characters.")
    val normalizedParent = parentPath.trim().trim('/')
    val fullPath = if (normalizedParent.isEmpty()) sanitizedName else "$normalizedParent/$sanitizedName"

    // Never silently overwrite an existing file or folder
    if (dao.getFileByPath(projectId, fullPath) != null) {
      return RepoResult.Error("An item already exists at '$fullPath'.")
    }

    if (normalizedParent.isNotEmpty() && dao.getFileByPath(projectId, normalizedParent) == null) {
      val now = System.currentTimeMillis()
      dao.insertFile(
        ProjectFileEntity(
          id = "file_${UUID.randomUUID().toString().take(8)}",
          projectId = projectId,
          parentPath = normalizedParent.substringBeforeLast('/', ""),
          name = normalizedParent.substringAfterLast('/'),
          path = normalizedParent,
          isFolder = true,
          languageId = "plaintext",
          content = "",
          updatedAt = now,
        )
      )
    }

    val lang =
      if (isFolder) null
      else if (!explicitLanguageId.isNullOrBlank()) LanguageRegistry.getById(explicitLanguageId)
      else LanguageRegistry.findByExtension(sanitizedName)

    val now = System.currentTimeMillis()
    val entity =
      ProjectFileEntity(
        id = "file_${UUID.randomUUID().toString().take(8)}",
        projectId = projectId,
        parentPath = normalizedParent,
        name = sanitizedName,
        path = fullPath,
        isFolder = isFolder,
        languageId = lang?.id ?: "plaintext",
        content = if (isFolder) "" else (initialContent ?: lang?.starterCode ?: ""),
        updatedAt = now,
      )
    dao.insertFile(entity)
    touchProject(projectId, now)
    return RepoResult.Success(entity)
  }

  suspend fun renameFileOrFolder(fileId: String, newName: String): RepoResult<ProjectFileEntity> {
    val cleanName = sanitizeSegment(newName)
      ?: return RepoResult.Error("Invalid name. Avoid '/', '..', and empty names.")
    val existing = dao.getFileById(fileId) ?: return RepoResult.Error("File not found.")
    val newPath =
      if (existing.parentPath.isEmpty()) cleanName else "${existing.parentPath}/$cleanName"

    if (newPath != existing.path && dao.getFileByPath(existing.projectId, newPath) != null) {
      return RepoResult.Error("Cannot overwrite existing item at '$newPath'.")
    }

    val now = System.currentTimeMillis()
    if (existing.isFolder) {
      val allFiles = dao.getFilesForProjectOnce(existing.projectId)
      val oldPrefix = "${existing.path}/"
      val newPrefix = "$newPath/"
      val updatedList =
        allFiles.mapNotNull { item ->
          when {
            item.id == existing.id ->
              item.copy(name = cleanName, path = newPath, updatedAt = now)
            item.path.startsWith(oldPrefix) -> {
              val suffix = item.path.removePrefix(oldPrefix)
              val nextPath = "$newPrefix$suffix"
              item.copy(
                path = nextPath,
                parentPath = nextPath.substringBeforeLast('/', ""),
                updatedAt = now,
              )
            }
            else -> null
          }
        }
      dao.upsertFiles(updatedList)
      touchProject(existing.projectId, now)
      return RepoResult.Success(updatedList.first { it.id == existing.id })
    } else {
      val detectedLang = LanguageRegistry.findByExtension(cleanName)
      val updated =
        existing.copy(
          name = cleanName,
          path = newPath,
          languageId = detectedLang.id,
          updatedAt = now,
        )
      dao.updateFile(updated)
      touchProject(existing.projectId, now)
      return RepoResult.Success(updated)
    }
  }

  suspend fun deleteFileOrFolder(file: ProjectFileEntity) {
    if (file.isFolder) {
      dao.deleteFolderTree(file.projectId, file.path, "${file.path}/%")
    } else {
      dao.deleteFileById(file.id)
    }
    touchProject(file.projectId, System.currentTimeMillis())
  }

  suspend fun saveFileContent(fileId: String, content: String, projectId: String) {
    val now = System.currentTimeMillis()
    dao.updateFileContent(fileId, content, now)
    touchProject(projectId, now)
  }

  suspend fun updateFileLanguage(fileId: String, languageId: String) {
    val existing = dao.getFileById(fileId) ?: return
    val now = System.currentTimeMillis()
    dao.updateFile(existing.copy(languageId = languageId, updatedAt = now))
    touchProject(existing.projectId, now)
  }

  suspend fun getFilesForProjectOnce(projectId: String): List<ProjectFileEntity> =
    dao.getFilesForProjectOnce(projectId)

  suspend fun exportProjectBundle(projectId: String): RepoResult<ProjectExportBundle> {
    val project = dao.getProjectById(projectId) ?: return RepoResult.Error("Project not found.")
    val files = dao.getFilesForProjectOnce(projectId)
    return RepoResult.Success(
      ProjectExportBundle(
        schemaVersion = CODENOVA_SCHEMA_VERSION,
        exportedAt = System.currentTimeMillis(),
        platform = "android",
        project =
          CodeProjectSchema(
            id = project.id,
            name = project.name,
            description = project.description,
            primaryLanguageId = project.primaryLanguageId,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt,
            schemaVersion = project.schemaVersion,
          ),
        files =
          files.map { f ->
            CodeFileSchema(
              id = f.id,
              projectId = f.projectId,
              parentPath = f.parentPath,
              name = f.name,
              path = f.path,
              isFolder = f.isFolder,
              languageId = f.languageId,
              content = f.content,
              updatedAt = f.updatedAt,
            )
          },
      )
    )
  }

  suspend fun importProjectBundle(bundle: ProjectExportBundle, rawByteCount: Int): RepoResult<ProjectEntity> {
    if (rawByteCount > MAX_IMPORT_BYTES) {
      return RepoResult.Error("Import exceeds 2 MB safety limit.")
    }
    val safeName = bundle.project.name.trim().ifBlank { "Imported Project" }
    val now = System.currentTimeMillis()
    val newProjectId = "proj_${UUID.randomUUID().toString().take(8)}"
    val validatedFiles = mutableListOf<ProjectFileEntity>()
    val seenPaths = mutableSetOf<String>()

    for (item in bundle.files) {
      val cleanPath = sanitizeRelativePath(item.path)
        ?: return RepoResult.Error("Rejected unsafe path '${item.path}' in imported project.")
      if (!seenPaths.add(cleanPath)) continue
      val cleanParent = cleanPath.substringBeforeLast('/', "")
      val cleanName = cleanPath.substringAfterLast('/')
      validatedFiles +=
        ProjectFileEntity(
          id = "file_${UUID.randomUUID().toString().take(8)}",
          projectId = newProjectId,
          parentPath = cleanParent,
          name = cleanName,
          path = cleanPath,
          isFolder = item.isFolder,
          languageId =
            if (item.isFolder) "plaintext"
            else LanguageRegistry.getById(item.languageId).id,
          content = if (item.isFolder) "" else item.content,
          updatedAt = now,
        )
    }

    val project =
      ProjectEntity(
        id = newProjectId,
        name = safeName,
        description = bundle.project.description.ifBlank { "Imported CodeNova project" },
        primaryLanguageId = LanguageRegistry.getById(bundle.project.primaryLanguageId).id,
        createdAt = now,
        updatedAt = now,
        schemaVersion = CODENOVA_SCHEMA_VERSION,
      )
    dao.insertProjectWithFiles(project, validatedFiles)
    return RepoResult.Success(project)
  }

  suspend fun importSingleFileIntoProject(
    projectId: String,
    fileName: String,
    content: String,
    byteLength: Int,
  ): RepoResult<ProjectFileEntity> {
    if (byteLength > MAX_IMPORT_BYTES) {
      return RepoResult.Error("File exceeds 2 MB import limit.")
    }
    return createFileOrFolder(
      projectId = projectId,
      parentPath = "",
      name = fileName,
      isFolder = false,
      initialContent = content,
    )
  }

  suspend fun recordExecution(
    projectId: String?,
    fileName: String,
    languageId: String,
    runtimeLabel: String,
    status: String,
    durationMs: Long,
    outputPreview: String,
  ) {
    dao.insertExecutionHistory(
      ExecutionHistoryEntity(
        projectId = projectId,
        fileName = fileName,
        languageId = languageId,
        runtimeLabel = runtimeLabel,
        status = status,
        durationMs = durationMs,
        outputPreview = outputPreview.take(400),
        executedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun clearExecutionHistory() {
    dao.clearExecutionHistory()
  }

  private suspend fun touchProject(projectId: String, timestamp: Long) {
    val proj = dao.getProjectById(projectId) ?: return
    dao.updateProject(proj.copy(updatedAt = timestamp))
  }

  companion object {
    fun sanitizeSegment(name: String): String? {
      val trimmed = name.trim()
      if (trimmed.isEmpty() || trimmed == "." || trimmed == "..") return null
      if (trimmed.contains('/') || trimmed.contains('\\') || trimmed.contains('\u0000')) return null
      return trimmed
    }

    fun sanitizeRelativePath(path: String): String? {
      val trimmed = path.trim().trim('/')
      if (trimmed.isEmpty()) return null
      val segments = trimmed.split('/')
      if (segments.any { it.isBlank() || it == "." || it == ".." || it.contains('\\') }) {
        return null
      }
      return segments.joinToString("/")
    }
  }
}
