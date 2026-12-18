package com.example.soberflow.domain.repository

import com.example.soberflow.domain.model.DailyRecord
import kotlinx.coroutines.flow.Flow

interface DailyRecordRepository {
    fun getRecordsByCounter(counterId: Long): Flow<List<DailyRecord>>
    suspend fun saveRecords(records: List<DailyRecord>)
}
