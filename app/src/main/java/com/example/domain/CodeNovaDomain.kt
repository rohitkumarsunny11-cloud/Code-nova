package com.example.domain

import com.example.config.LanguageRegistry
import com.example.model.LanguageConfig

object CodeNovaDomain {
  fun resolveLanguage(languageId: String): LanguageConfig = LanguageRegistry.getById(languageId)

  fun detectLanguageForFile(filename: String): LanguageConfig =
    LanguageRegistry.findByExtension(filename)

  fun offlineLanguageCount(): Int = LanguageRegistry.offlineLanguages().size

  fun remoteLanguageCount(): Int = LanguageRegistry.remoteLanguages().size
}
