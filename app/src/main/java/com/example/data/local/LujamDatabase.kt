package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HymnEntity::class], version = 2, exportSchema = false)
abstract class LujamDatabase : RoomDatabase() {
    abstract fun hymnDao(): HymnDao

    companion object {
        @Volatile
        private var INSTANCE: LujamDatabase? = null

        fun getInstance(context: Context): LujamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LujamDatabase::class.java,
                    "khristian_ngai_lujam.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
