package com.example.soberflow.data.repository

import com.example.soberflow.data.local.dao.DailyRecordDao
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.toDomain
import com.example.soberflow.domain.model.toEntity
import com.example.soberflow.domain.repository.DailyRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DailyRecordRepositoryImpl(
    private val dailyRecordDao: DailyRecordDao
) : DailyRecordRepository {

    override fun getRecordsByCounter(counterId: Long): Flow<List<DailyRecord>> =
        dailyRecordDao.getRecordsByCounter(counterId).map { records ->
            records.map { it.toDomain() }
        }

    override suspend fun saveRecords(records: List<DailyRecord>) {
        if (records.isNotEmpty()) {
            dailyRecordDao.upsertRecords(records.map { it.toEntity() })
        }
    }
}
