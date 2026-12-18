package com.example.soberflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        DailyRecordEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun counterDao(): CounterDao
    abstract fun dailyRecordDao(): DailyRecordDao
    abstract fun habitDao(): HabitDao
    abstract fun relapseDao(): RelapseDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habit_logs (
                        habitId INTEGER NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        PRIMARY KEY(habitId, dateEpochDay),
                        FOREIGN KEY(habitId) REFERENCES habits(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_habit_logs_habitId ON habit_logs(habitId)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS relapses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        counterId INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        `trigger` TEXT NOT NULL,
                        note TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_records (
                        counterId INTEGER NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        PRIMARY KEY(counterId, dateEpochDay)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE habits_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        counterId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        frequencyDays TEXT NOT NULL,
                        isCompletedToday INTEGER NOT NULL,
                        streakDays INTEGER NOT NULL,
                        FOREIGN KEY(counterId) REFERENCES counters(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO habits_new (
                        id, counterId, title, description, frequencyDays,
                        isCompletedToday, streakDays
                    )
                    SELECT id, counterId, title, description, frequencyDays,
                           isCompletedToday, streakDays
                    FROM habits
                    WHERE counterId IN (SELECT id FROM counters)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE habit_logs_new (
                        habitId INTEGER NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        PRIMARY KEY(habitId, dateEpochDay)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO habit_logs_new (habitId, dateEpochDay)
                    SELECT habitId, dateEpochDay
                    FROM habit_logs
                    WHERE habitId IN (SELECT id FROM habits_new)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE relapses_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        counterId INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        `trigger` TEXT NOT NULL,
                        note TEXT NOT NULL,
                        FOREIGN KEY(counterId) REFERENCES counters(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO relapses_new (id, counterId, timestamp, `trigger`, note)
                    SELECT id, counterId, timestamp, `trigger`, note
                    FROM relapses
                    WHERE counterId IN (SELECT id FROM counters)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE daily_records_new (
                        counterId INTEGER NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        PRIMARY KEY(counterId, dateEpochDay),
                        FOREIGN KEY(counterId) REFERENCES counters(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO daily_records_new (counterId, dateEpochDay, status)
                    SELECT counterId, dateEpochDay, status
                    FROM daily_records
                    WHERE counterId IN (SELECT id FROM counters)
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE habit_logs")
                db.execSQL("DROP TABLE habits")
                db.execSQL("ALTER TABLE habits_new RENAME TO habits")
                db.execSQL(
                    """
                    CREATE TABLE habit_logs (
                        habitId INTEGER NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        PRIMARY KEY(habitId, dateEpochDay),
                        FOREIGN KEY(habitId) REFERENCES habits(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO habit_logs (habitId, dateEpochDay) " +
                        "SELECT habitId, dateEpochDay FROM habit_logs_new"
                )
                db.execSQL("DROP TABLE habit_logs_new")
                db.execSQL("DROP TABLE relapses")
                db.execSQL("ALTER TABLE relapses_new RENAME TO relapses")
                db.execSQL("DROP TABLE daily_records")
                db.execSQL("ALTER TABLE daily_records_new RENAME TO daily_records")

                db.execSQL("CREATE INDEX index_habits_counterId ON habits(counterId)")
                db.execSQL("CREATE INDEX index_habit_logs_habitId ON habit_logs(habitId)")
                db.execSQL("CREATE INDEX index_relapses_counterId ON relapses(counterId)")
                db.execSQL("CREATE INDEX index_daily_records_counterId ON daily_records(counterId)")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "soberflow_database",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
