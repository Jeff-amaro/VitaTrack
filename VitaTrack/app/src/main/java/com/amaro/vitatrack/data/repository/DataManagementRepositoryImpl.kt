package com.amaro.vitatrack.data.repository

import androidx.room.withTransaction
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.domain.model.DataDeletionRequest
import com.amaro.vitatrack.domain.model.DataDeletionResult
import com.amaro.vitatrack.domain.model.DataInventory
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.repository.DataInventoryChangedException
import com.amaro.vitatrack.domain.repository.DataManagementRepository

class DataManagementRepositoryImpl(
    private val database: VitaTrackDatabase
) : DataManagementRepository {

    private val dao =
        database.dataManagementDao()

    override suspend fun getInventory():
            DataInventory {

        return database.withTransaction {

            readInventory()
        }
    }

    private suspend fun readInventory():
            DataInventory {

        return DataInventory(

            activityCount =
                dao.countActivities(),

            sessionCount =
                dao.countSessions(),

            wellbeingCount =
                dao.countWellbeing(),

            weightCount =
                dao.countWeight(),

            routineCount =
                dao.countRoutines()
        )
    }

    override suspend fun deleteRecords(
        request: DataDeletionRequest
    ): DataDeletionResult {

        val deletionRequest = request.copy(
            categories = request.categories.toSet()
        )

        require(deletionRequest.isValid) {

            deletionRequest.validationError
                ?: "Solicitud de eliminación no válida"
        }

        val categories =
            deletionRequest.categories

        return database.withTransaction {

            val currentCounts =
                readInventory()
                    .selectedCounts(categories)

            if (
                currentCounts !=
                deletionRequest.selectedCounts
            ) {

                throw DataInventoryChangedException()
            }

            val deletedActivities =
                if (
                    ExportCategory.ACTIVITIES in categories
                ) {

                    dao.deleteActivities()

                } else {

                    0
                }

            val deletedSessions =
                if (
                    ExportCategory.SESSIONS in categories
                ) {

                    dao.deleteSessions()

                } else {

                    0
                }

            val deletedWellbeing =
                if (
                    ExportCategory.WELLBEING in categories
                ) {

                    dao.deleteWellbeing()

                } else {

                    0
                }

            val deletedWeight =
                if (
                    ExportCategory.WEIGHT in categories
                ) {

                    dao.deleteWeight()

                } else {

                    0
                }

            val deletedRoutines =
                if (
                    ExportCategory.ROUTINES in categories
                ) {

                    dao.deleteRoutines()

                } else {

                    0
                }

            val deletedCounts = DataInventory(

                activityCount =
                    deletedActivities,

                sessionCount =
                    deletedSessions,

                wellbeingCount =
                    deletedWellbeing,

                weightCount =
                    deletedWeight,

                routineCount =
                    deletedRoutines
            )

            check(deletedCounts == currentCounts) {

                "La cantidad de registros eliminados no coincide con la selección"
            }

            DataDeletionResult(

                categories = categories,

                deletedCounts = deletedCounts
            )
        }
    }
}