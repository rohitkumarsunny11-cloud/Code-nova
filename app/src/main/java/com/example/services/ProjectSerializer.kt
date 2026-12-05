package com.example.services

import com.example.database.ProjectFileEntity
import com.example.model.MAX_IMPORT_BYTES
import com.example.model.ProjectExportBundle
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ProjectSerializer {

  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val bundleAdapter = moshi.adapter(ProjectExportBundle::class.java).indent("  ")

  fun serializeBundle(bundle: ProjectExportBundle): String = bundleAdapter.toJson(bundle)

  fun parseBundle(jsonText: String): Result<ProjectExportBundle> {
    if (jsonText.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
      return Result.failure(IllegalArgumentException("Project JSON exceeds 2 MB limit."))
    }
    return runCatching {
      bundleAdapter.fromJson(jsonText)
        ?: throw IllegalArgumentException("Invalid CodeNova project JSON format.")
    }
  }

  fun buildZipArchive(projectName: String, files: List<ProjectFileEntity>): ByteArray {
    val bos = ByteArrayOutputStream()
    val safeRoot = projectName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "codenova_project" }
    ZipOutputStream(bos).use { zos ->
      for (file in files) {
        if (file.isFolder) {
          val dirEntry = ZipEntry("$safeRoot/${file.path.trim('/')}/")
          zos.putNextEntry(dirEntry)
          zos.closeEntry()
        } else {
          val entry = ZipEntry("$safeRoot/${file.path.trimStart('/')}")
          zos.putNextEntry(entry)
          zos.write(file.content.toByteArray(Charsets.UTF_8))
          zos.closeEntry()
        }
      }
    }
    return bos.toByteArray()
  }
}
