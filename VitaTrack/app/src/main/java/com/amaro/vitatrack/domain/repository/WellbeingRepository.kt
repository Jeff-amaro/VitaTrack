package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.WellbeingRecord
import kotlinx.coroutines.flow.Flow

interface WellbeingRepository {

    fun observeAll():
            Flow<List<WellbeingRecord>>

    fun observeById(
        id: Long
    ): Flow<WellbeingRecord?>

    suspend fun insert(
        record: WellbeingRecord
    ): Long

    suspend fun update(
        record: WellbeingRecord
    )

    suspend fun deleteById(
        id: Long
    )
}