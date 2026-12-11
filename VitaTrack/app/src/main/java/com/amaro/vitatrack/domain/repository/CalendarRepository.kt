package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.CalendarEntry
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {

    fun observeAll(): Flow<List<CalendarEntry>>
}