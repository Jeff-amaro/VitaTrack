package com.amaro.vitatrack.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(

    tableName = "routine_exercises",

    primaryKeys = [
        "routine_id",
        "exercise_id"
    ],

    foreignKeys = [

        ForeignKey(
            entity = RoutineEntity::class,

            parentColumns = ["id"],

            childColumns = ["routine_id"],

            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [

        Index(
            value = [
                "routine_id",
                "position"
            ],
            unique = true
        )
    ]
)
data class RoutineExerciseEntity(

    @ColumnInfo(name = "routine_id")
    val routineId: Long,

    @ColumnInfo(name = "exercise_id")
    val exerciseId: String,

    val position: Int,

    @ColumnInfo(defaultValue = "3")
    val sets: Int = 3,

    @ColumnInfo(defaultValue = "10")
    val reps: Int = 10
)
