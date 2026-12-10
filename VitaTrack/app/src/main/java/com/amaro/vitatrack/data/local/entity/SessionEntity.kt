package com.amaro.vitatrack.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercise_sessions",
    indices = [
        Index(value = ["recorded_at"])
    ]
)
data class SessionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    @ColumnInfo(name = "source_routine_id")
    val sourceRoutineId: Long? = null,

    @ColumnInfo(name = "recorded_at")
    val recordedAtMillis: Long,

    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int? = null,

    val notes: String = ""
)