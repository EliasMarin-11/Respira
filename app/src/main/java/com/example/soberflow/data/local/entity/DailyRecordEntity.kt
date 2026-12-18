package com.example.soberflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "daily_records",
    primaryKeys = ["counterId", "dateEpochDay"],
    foreignKeys = [
        ForeignKey(
            entity = CounterEntity::class,
            parentColumns = ["id"],
            childColumns = ["counterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["counterId"])]
)
data class DailyRecordEntity(
    val counterId: Long,
    val dateEpochDay: Long,
    val status: String
)
