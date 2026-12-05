package com.example.data

import android.content.Context
import com.example.database.CodeNovaDatabase
import com.example.services.ProjectRepository
import com.example.services.SettingsRepository

object CodeNovaDataModule {
  fun provideProjectRepository(context: Context): ProjectRepository {
    val db = CodeNovaDatabase.getInstance(context)
    return ProjectRepository(db.projectDao())
  }

  fun provideSettingsRepository(context: Context): SettingsRepository {
    val db = CodeNovaDatabase.getInstance(context)
    return SettingsRepository(context, db.userSettingsDao())
  }
}
