package com.example.soberflow.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "daily_records",
    primaryKeys = ["counterId", "dateEpochDay"]
)
data class DailyRecordEntity(
    val counterId: Long,
    val dateEpochDay: Long,
    val status: String
)
