package com.example.storage

import android.content.Context
import android.net.Uri
import com.example.model.MAX_IMPORT_BYTES

object SafProjectStorage {

  fun readBoundedText(context: Context, uri: Uri): Result<Pair<String, Int>> {
    return runCatching {
      val bytes =
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
          ?: throw IllegalStateException("Unable to open selected document.")
      if (bytes.size > MAX_IMPORT_BYTES) {
        throw IllegalArgumentException("File exceeds 2 MB safety limit.")
      }
      bytes.toString(Charsets.UTF_8) to bytes.size
    }
  }

  fun writeBytes(context: Context, uri: Uri, bytes: ByteArray): Result<Unit> {
    return runCatching {
      context.contentResolver.openOutputStream(uri)?.use { out -> out.write(bytes) }
        ?: throw IllegalStateException("Unable to write to selected destination.")
    }
  }

  fun extractDisplayName(uri: Uri): String {
    return uri.lastPathSegment
      ?.substringAfterLast('/')
      ?.substringAfterLast(':')
      ?.ifBlank { "imported_${System.currentTimeMillis()}.txt" }
      ?: "imported_${System.currentTimeMillis()}.txt"
  }
}
