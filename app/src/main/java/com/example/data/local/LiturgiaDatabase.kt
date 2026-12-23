package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LiturgiaDiaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LiturgiaDatabase : RoomDatabase() {

    abstract fun liturgiaDao(): LiturgiaDao

    companion object {
        @Volatile
        private var INSTANCE: LiturgiaDatabase? = null

        fun getInstance(context: Context): LiturgiaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LiturgiaDatabase::class.java,
                    "liturgia_catolica.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
