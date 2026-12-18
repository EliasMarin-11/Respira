
package com.example.soberflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "relapses",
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
data class RelapseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val counterId: Long,
    val timestamp: Long,
    val trigger: String, // Ej. "Estrés", "Evento Social", "Ansiedad"
    val note: String
)
