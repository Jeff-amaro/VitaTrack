package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.ExerciseRoutine
import kotlinx.coroutines.flow.Flow

interface RoutineRepository {

    fun observeAll():
            Flow<List<ExerciseRoutine>>

    fun observeById(
        id: Long
    ): Flow<ExerciseRoutine?>

    suspend fun insert(
        routine: ExerciseRoutine
    ): Long

    suspend fun update(
        routine: ExerciseRoutine
    )

    suspend fun deleteById(
        id: Long
    )
}