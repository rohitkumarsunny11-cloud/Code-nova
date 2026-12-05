package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

  @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
  fun observeProjects(): Flow<List<ProjectEntity>>

  @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
  suspend fun getAllProjectsOnce(): List<ProjectEntity>

  @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
  suspend fun getProjectById(projectId: String): ProjectEntity?

  @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
  fun observeProjectById(projectId: String): Flow<ProjectEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProject(project: ProjectEntity)

  @Update suspend fun updateProject(project: ProjectEntity)

  @Query("DELETE FROM projects WHERE id = :projectId")
  suspend fun deleteProjectById(projectId: String)

  @Query("SELECT * FROM project_files WHERE projectId = :projectId ORDER BY isFolder DESC, path ASC")
  fun observeFilesForProject(projectId: String): Flow<List<ProjectFileEntity>>

  @Query("SELECT * FROM project_files WHERE projectId = :projectId ORDER BY isFolder DESC, path ASC")
  suspend fun getFilesForProjectOnce(projectId: String): List<ProjectFileEntity>

  @Query("SELECT * FROM project_files WHERE id = :fileId LIMIT 1")
  suspend fun getFileById(fileId: String): ProjectFileEntity?

  @Query("SELECT * FROM project_files WHERE projectId = :projectId AND path = :path LIMIT 1")
  suspend fun getFileByPath(projectId: String, path: String): ProjectFileEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertFile(file: ProjectFileEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFiles(files: List<ProjectFileEntity>)

  @Update suspend fun updateFile(file: ProjectFileEntity)

  @Query("UPDATE project_files SET content = :content, updatedAt = :updatedAt WHERE id = :fileId")
  suspend fun updateFileContent(fileId: String, content: String, updatedAt: Long)

  @Query("DELETE FROM project_files WHERE id = :fileId")
  suspend fun deleteFileById(fileId: String)

  @Query("DELETE FROM project_files WHERE projectId = :projectId AND (path = :folderPath OR path LIKE :folderPrefix)")
  suspend fun deleteFolderTree(projectId: String, folderPath: String, folderPrefix: String)

  @Query("SELECT * FROM execution_history ORDER BY executedAt DESC LIMIT 40")
  fun observeExecutionHistory(): Flow<List<ExecutionHistoryEntity>>

  @Insert suspend fun insertExecutionHistory(entry: ExecutionHistoryEntity)

  @Query("DELETE FROM execution_history")
  suspend fun clearExecutionHistory()

  @Transaction
  suspend fun insertProjectWithFiles(project: ProjectEntity, files: List<ProjectFileEntity>) {
    upsertProject(project)
    upsertFiles(files)
  }
}
