package com.example.soberflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.soberflow.data.local.dao.CounterDao
import com.example.soberflow.data.local.dao.HabitDao
import com.example.soberflow.data.local.entity.CounterEntity
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity

@Database(entities = [CounterEntity::class, HabitEntity::class, HabitLogEntity::class], version = 2, exportSchema = false)
abstract class SoberFlowDatabase : RoomDatabase() {

    abstract fun counterDao(): CounterDao
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: SoberFlowDatabase? = null

        fun getDatabase(context: Context): SoberFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SoberFlowDatabase::class.java,
                    "soberflow_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
