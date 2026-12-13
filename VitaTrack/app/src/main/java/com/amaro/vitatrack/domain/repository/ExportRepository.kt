package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.ExportRequest
import com.amaro.vitatrack.domain.model.ExportSnapshot

interface ExportRepository {

    suspend fun collectRecords(
        request: ExportRequest
    ): ExportSnapshot
}