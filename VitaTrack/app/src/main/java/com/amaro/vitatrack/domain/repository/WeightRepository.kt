package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.WeightRecord
import kotlinx.coroutines.flow.Flow

interface WeightRepository {

    fun observeAll(): Flow<List<WeightRecord>>

    fun observeById(
        id: Long
    ): Flow<WeightRecord?>

    suspend fun insert(
        record: WeightRecord
    ): Long

    suspend fun update(
        record: WeightRecord
    )

    suspend fun deleteById(
        id: Long
    )
}
