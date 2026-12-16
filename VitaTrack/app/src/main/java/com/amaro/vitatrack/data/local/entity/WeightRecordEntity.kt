package com.amaro.vitatrack.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weight_records",
    indices = [
        Index(value = ["recorded_at"])
    ]
)
data class WeightRecordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "weight_kg")
    val weightKg: Double,

    @ColumnInfo(name = "recorded_at")
    val recordedAtMillis: Long,

    @ColumnInfo(name = "notes")
    val notes: String = ""
)
