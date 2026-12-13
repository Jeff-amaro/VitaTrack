package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.DataDeletionRequest
import com.amaro.vitatrack.domain.model.DataDeletionResult
import com.amaro.vitatrack.domain.model.DataInventory

interface DataManagementRepository {

    suspend fun getInventory(): DataInventory

    suspend fun deleteRecords(
        request: DataDeletionRequest
    ): DataDeletionResult
}

class DataInventoryChangedException :
    IllegalStateException(
        "La cantidad de registros ha cambiado. Revisa la selección y confirma nuevamente."
    )