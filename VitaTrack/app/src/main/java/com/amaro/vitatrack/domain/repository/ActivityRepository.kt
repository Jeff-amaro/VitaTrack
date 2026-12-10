package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.ActivityRecord
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {

    fun observeAll(): Flow<List<ActivityRecord>>

    fun observeById(
        id: Long
    ): Flow<ActivityRecord?>

    suspend fun insert(
        activity: ActivityRecord
    ): Long

    suspend fun update(
        activity: ActivityRecord
    )

    suspend fun deleteById(
        id: Long
    )
}