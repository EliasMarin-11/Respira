package com.example.soberflow.data.local.dao

import androidx.room.*
import com.example.soberflow.data.local.entity.CounterEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CounterDao {

    @Query("SELECT * FROM counters ORDER BY startDate DESC")
    abstract fun getAllCounters(): Flow<List<CounterEntity>>

    @Query("SELECT * FROM counters WHERE id = :id")
    abstract suspend fun getCounterById(id: Long): CounterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertCounter(counter: CounterEntity): Long

    @Update
    abstract suspend fun updateCounter(counter: CounterEntity): Int

    @Delete
    abstract suspend fun deleteCounter(counter: CounterEntity): Int

    @Query("DELETE FROM habits WHERE counterId = :counterId")
    abstract suspend fun deleteHabitsOf(counterId: Long)

    @Query("DELETE FROM relapses WHERE counterId = :counterId")
    abstract suspend fun deleteRelapsesOf(counterId: Long)

    @Query("DELETE FROM daily_records WHERE counterId = :counterId")
    abstract suspend fun deleteDailyRecordsOf(counterId: Long)

    /** Borra el contador y todo lo asociado en una única transacción. */
    @Transaction
    open suspend fun deleteCounterWithData(counter: CounterEntity) {
        deleteHabitsOf(counter.id)       // habit_logs cae por la cascada existente
        deleteRelapsesOf(counter.id)
        deleteDailyRecordsOf(counter.id)
        deleteCounter(counter)
    }
}