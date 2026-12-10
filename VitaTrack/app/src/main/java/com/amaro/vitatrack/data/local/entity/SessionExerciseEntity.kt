package com.amaro.vitatrack.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "session_exercises",

    primaryKeys = [
        "session_id",
        "exercise_id"
    ],

    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(
            value = [
                "session_id",
                "position"
            ],
            unique = true
        )
    ]
)
data class SessionExerciseEntity(

    @ColumnInfo(name = "session_id")
    val sessionId: Long,

    @ColumnInfo(name = "exercise_id")
    val exerciseId: String,

    val position: Int
)