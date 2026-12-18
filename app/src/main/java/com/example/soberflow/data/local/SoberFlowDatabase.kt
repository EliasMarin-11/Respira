package com.example.soberflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.soberflow.data.local.dao.CounterDao
import com.example.soberflow.data.local.dao.DailyRecordDao
import com.example.soberflow.data.local.dao.HabitDao
import com.example.soberflow.data.local.dao.RelapseDao
import com.example.soberflow.data.local.entity.CounterEntity
import com.example.soberflow.data.local.entity.DailyRecordEntity
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.data.local.entity.RelapseEntity

@Database(
    entities = [
        CounterEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        RelapseEntity::class,
        DailyRecordEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SoberFlowDatabase : RoomDatabase() {

    abstract fun counterDao(): CounterDao
    abstract fun dailyRecordDao(): DailyRecordDao
    abstract fun habitDao(): HabitDao
    abstract fun relapseDao(): RelapseDao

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
                .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
