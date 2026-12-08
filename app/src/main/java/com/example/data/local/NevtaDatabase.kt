package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NevtaEntity::class], version = 1, exportSchema = false)
abstract class NevtaDatabase : RoomDatabase() {
    abstract fun nevtaDao(): NevtaDao

    companion object {
        @Volatile
        private var INSTANCE: NevtaDatabase? = null

        fun getInstance(context: Context): NevtaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NevtaDatabase::class.java,
                    "nevta_diary_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
