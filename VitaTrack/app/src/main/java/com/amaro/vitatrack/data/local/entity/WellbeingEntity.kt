package com.amaro.vitatrack.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wellbeing_records",
    indices = [
        Index(value = ["recorded_at"])
    ]
)
data class WellbeingEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val mood: String? = null,

    @ColumnInfo(name = "rest_quality")
    val restQuality: String? = null,

    val notes: String = "",

    @ColumnInfo(name = "recorded_at")
    val recordedAtMillis: Long
)