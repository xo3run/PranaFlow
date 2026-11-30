package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BreathingPresetEntity::class, PracticeSessionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class PranaDatabase : RoomDatabase() {
    abstract fun pranayamaDao(): PranayamaDao

    companion object {
        @Volatile
        private var INSTANCE: PranaDatabase? = null

        fun getInstance(context: Context): PranaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PranaDatabase::class.java,
                    "pranaflow_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
