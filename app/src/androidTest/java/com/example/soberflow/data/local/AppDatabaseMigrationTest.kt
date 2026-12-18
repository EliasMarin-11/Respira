package com.example.soberflow.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.soberflow.data.local.AppDatabase.Companion.MIGRATION_3_4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    @Test
    fun migrationRemovesOrphansAndCounterDeletionCascades() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        createVersionThreeSchema(db)
                    }

                    override fun onUpgrade(
                        db: SupportSQLiteDatabase,
                        oldVersion: Int,
                        newVersion: Int
                    ) = Unit
                })
                .build()
        )

        try {
            val db = helper.writableDatabase
            db.execSQL("PRAGMA foreign_keys = ON")
            insertVersionThreeData(db)

            MIGRATION_3_4.migrate(db)

            assertEquals(1, countRows(db, "habits"))
            assertEquals(1, countRows(db, "habit_logs"))
            assertEquals(1, countRows(db, "relapses"))
            assertEquals(1, countRows(db, "daily_records"))

            db.execSQL("DELETE FROM counters WHERE id = 1")

            assertEquals(0, countRows(db, "habits"))
            assertEquals(0, countRows(db, "habit_logs"))
            assertEquals(0, countRows(db, "relapses"))
            assertEquals(0, countRows(db, "daily_records"))
        } finally {
            helper.close()
        }
    }

    private fun createVersionThreeSchema(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE counters (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                startDate INTEGER NOT NULL,
                trackingType TEXT NOT NULL,
                monthlyCost REAL,
                dailyMinutes INTEGER
            )"""
        )
        db.execSQL(
            """CREATE TABLE habits (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                counterId INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                frequencyDays TEXT NOT NULL,
                isCompletedToday INTEGER NOT NULL,
                streakDays INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE habit_logs (
                habitId INTEGER NOT NULL,
                dateEpochDay INTEGER NOT NULL,
                PRIMARY KEY(habitId, dateEpochDay),
                FOREIGN KEY(habitId) REFERENCES habits(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )"""
        )
        db.execSQL("CREATE INDEX index_habit_logs_habitId ON habit_logs(habitId)")
        db.execSQL(
            """CREATE TABLE relapses (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                counterId INTEGER NOT NULL,
                timestamp INTEGER NOT NULL,
                `trigger` TEXT NOT NULL,
                note TEXT NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE daily_records (
                counterId INTEGER NOT NULL,
                dateEpochDay INTEGER NOT NULL,
                status TEXT NOT NULL,
                PRIMARY KEY(counterId, dateEpochDay)
            )"""
        )
    }

    private fun insertVersionThreeData(db: SupportSQLiteDatabase) {
        db.execSQL("INSERT INTO counters (id, name, startDate, trackingType) VALUES (1, 'one', 0, 'BOTH')")
        db.execSQL(
            """INSERT INTO habits (
                id, counterId, title, description, frequencyDays, isCompletedToday, streakDays
            ) VALUES (11, 1, 'valid', '', '', 0, 0), (12, 999, 'orphan', '', '', 0, 0)"""
        )
        db.execSQL("INSERT INTO habit_logs (habitId, dateEpochDay) VALUES (11, 1), (12, 1)")
        db.execSQL(
            "INSERT INTO relapses (id, counterId, timestamp, `trigger`, note) " +
                "VALUES (21, 1, 0, '', ''), (22, 999, 0, '', '')"
        )
        db.execSQL(
            "INSERT INTO daily_records (counterId, dateEpochDay, status) " +
                "VALUES (1, 1, ''), (999, 1, '')"
        )
    }

    private fun countRows(db: SupportSQLiteDatabase, table: String): Int =
        db.query("SELECT COUNT(*) FROM $table").use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }
}
