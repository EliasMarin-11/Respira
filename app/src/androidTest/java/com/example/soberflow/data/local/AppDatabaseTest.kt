package com.example.soberflow.data.local

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.RelapseEntity
import com.example.soberflow.data.local.entity.TrackingType
import com.example.soberflow.data.repository.CounterRepositoryImpl
import com.example.soberflow.data.repository.OnboardingRepositoryImpl
import com.example.soberflow.data.repository.RelapseRepositoryImpl
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.toEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun onboardingSetupIsIdempotentWithinRoomTransaction() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val repository = OnboardingRepositoryImpl(database)
            val counter = Counter(
                id = 100_000L,
                name = "Test",
                startDate = 1_700_000_000_000L,
                trackingType = TrackingType.BOTH
            )
            val habits = listOf(Habit(title = "Caminar"))

            repository.saveInitialSetup(counter, habits)
            repository.saveInitialSetup(counter, habits)

            assertEquals(1, database.counterDao().getAllCounters().first().size)
            assertEquals(1, database.habitDao().getHabitsByCounter(counter.id).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun failedCounterDeletionRollsBackDependentRecordDeletion() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val counterId = database.counterDao().insertCounter(
                Counter(
                    name = "Test",
                    startDate = 1_000L,
                    trackingType = TrackingType.BOTH
                ).toEntity()
            )
            database.habitDao().insertHabit(
                HabitEntity(counterId = counterId, title = "Caminar", description = "", frequencyDays = "1")
            )
            database.relapseDao().insertRelapse(
                RelapseEntity(counterId = counterId, timestamp = 2_000L, trigger = "Stress", note = "")
            )
            database.openHelper.writableDatabase.execSQL(
                """
                CREATE TRIGGER fail_counter_delete
                BEFORE DELETE ON counters
                BEGIN
                    SELECT RAISE(ABORT, 'forced delete failure');
                END
                """.trimIndent()
            )

            try {
                CounterRepositoryImpl(database.counterDao()).deleteCounter(
                    Counter(id = counterId, name = "Test", startDate = 1_000L)
                )
                throw AssertionError("Expected SQLiteException from the trigger")
            } catch (_: SQLiteException) {
                // Expected: the Room transaction should restore the dependent rows.
            }

            assertEquals(1, database.counterDao().getAllCounters().first().size)
            assertEquals(1, database.habitDao().getHabitsByCounter(counterId).first().size)
            assertEquals(1, database.relapseDao().getRelapsesByCounter(counterId).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun failedRelapseInsertRollsBackCounterDateReset() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val counterId = database.counterDao().insertCounter(
                Counter(
                    name = "Test",
                    startDate = 1_000L,
                    trackingType = TrackingType.BOTH
                ).toEntity()
            )
            database.openHelper.writableDatabase.execSQL(
                """
                CREATE TRIGGER fail_relapse_insert
                BEFORE INSERT ON relapses
                BEGIN
                    SELECT RAISE(ABORT, 'forced relapse failure');
                END
                """.trimIndent()
            )

            try {
                RelapseRepositoryImpl(database.relapseDao()).insertRelapse(
                    Relapse(
                        counterId = counterId,
                        timestamp = 3_000L,
                        trigger = "Stress",
                        note = ""
                    )
                )
                throw AssertionError("Expected SQLiteException from the trigger")
            } catch (_: SQLiteException) {
                // Expected: the Room transaction should restore the original counter date.
            }

            assertEquals(1_000L, database.counterDao().getCounterById(counterId)?.startDate)
            assertEquals(0, database.relapseDao().getRelapsesByCounter(counterId).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationFromVersionOneAddsCompletionDateAndRemovesOrphans() = runBlocking {
        val databaseName = "soberflow_migration_test.db"
        context.deleteDatabase(databaseName)
        val legacyDatabase = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        legacyDatabase.execSQL(
            """
            CREATE TABLE counters (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                startDate INTEGER NOT NULL,
                trackingType TEXT NOT NULL,
                monthlyCost REAL,
                dailyMinutes INTEGER
            )
            """.trimIndent()
        )
        legacyDatabase.execSQL(
            """
            CREATE TABLE habits (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                counterId INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                frequencyDays TEXT NOT NULL,
                isCompletedToday INTEGER NOT NULL,
                streakDays INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDatabase.execSQL(
            """
            CREATE TABLE relapses (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                counterId INTEGER NOT NULL,
                timestamp INTEGER NOT NULL,
                'trigger' TEXT NOT NULL,
                note TEXT NOT NULL
            )
            """.trimIndent()
        )
        legacyDatabase.execSQL(
            "INSERT INTO counters (id, name, startDate, trackingType) VALUES (1, 'Valid', 1000, 'BOTH')"
        )
        legacyDatabase.execSQL(
            "INSERT INTO habits (id, counterId, title, description, frequencyDays, isCompletedToday, streakDays) " +
                "VALUES (1, 1, 'Valid habit', '', '1,2,3,4,5,6,7', 0, 0), " +
                "(2, 99, 'Orphan habit', '', '1,2,3,4,5,6,7', 0, 0)"
        )
        legacyDatabase.execSQL(
            "INSERT INTO relapses (id, counterId, timestamp, 'trigger', note) " +
                "VALUES (1, 1, 1000, 'Valid relapse', ''), (2, 99, 1000, 'Orphan relapse', '')"
        )
        legacyDatabase.version = 1
        legacyDatabase.close()

        val database = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()
        try {
            val habits = database.habitDao().getAllHabits().first()
            val relapses = database.relapseDao().getAllRelapses().first()

            assertEquals(listOf(1L), habits.map { it.id })
            assertEquals(false, habits.single().isCompletedToday)
            assertEquals(listOf(1L), relapses.map { it.id })
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
