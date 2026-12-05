package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      ProjectEntity::class,
      ProjectFileEntity::class,
      ExecutionHistoryEntity::class,
      UserSettingsEntity::class,
    ],
  version = 2,
  exportSchema = false,
)
abstract class CodeNovaDatabase : RoomDatabase() {
  abstract fun projectDao(): ProjectDao

  abstract fun userSettingsDao(): UserSettingsDao

  companion object {
    @Volatile private var instance: CodeNovaDatabase? = null

    fun getInstance(context: Context): CodeNovaDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                CodeNovaDatabase::class.java,
                "codenova_local.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
    }
  }
}
