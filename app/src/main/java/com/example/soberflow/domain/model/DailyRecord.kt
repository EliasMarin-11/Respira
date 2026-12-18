package com.example.soberflow.domain.model

import com.example.soberflow.data.local.entity.DailyRecordEntity

enum class DailyRecordStatus {
    IS_SOBER,
    HAS_RELAPSE
}

data class DailyRecord(
    val counterId: Long,
    val dateEpochDay: Long,
    val status: DailyRecordStatus
)

fun DailyRecordEntity.toDomain(): DailyRecord = DailyRecord(
    counterId = counterId,
    dateEpochDay = dateEpochDay,
    status = DailyRecordStatus.valueOf(status)
)

fun DailyRecord.toEntity(): DailyRecordEntity = DailyRecordEntity(
    counterId = counterId,
    dateEpochDay = dateEpochDay,
    status = status.name
)
