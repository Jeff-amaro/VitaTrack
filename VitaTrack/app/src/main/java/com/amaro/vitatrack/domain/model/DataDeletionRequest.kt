package com.amaro.vitatrack.domain.model

data class DataInventory(
    val activityCount: Int = 0,
    val sessionCount: Int = 0,
    val wellbeingCount: Int = 0,
    val weightCount: Int = 0,
    val routineCount: Int = 0
) {

    init {
        require(activityCount >= 0)
        require(sessionCount >= 0)
        require(wellbeingCount >= 0)
        require(weightCount >= 0)
        require(routineCount >= 0)
    }

    val totalRecords: Int
        get() = activityCount +
                sessionCount +
                wellbeingCount +
                weightCount +
                routineCount

    val isEmpty: Boolean
        get() = totalRecords == 0

    val hasRecords: Boolean
        get() = !isEmpty

    fun countFor(
        category: ExportCategory
    ): Int {

        return when (category) {

            ExportCategory.ACTIVITIES ->
                activityCount

            ExportCategory.SESSIONS ->
                sessionCount

            ExportCategory.WELLBEING ->
                wellbeingCount

            ExportCategory.WEIGHT ->
                weightCount

            ExportCategory.ROUTINES ->
                routineCount
        }
    }

    fun selectedCounts(
        categories: Set<ExportCategory>
    ): DataInventory {

        return DataInventory(

            activityCount =
                if (ExportCategory.ACTIVITIES in categories) {
                    activityCount
                } else {
                    0
                },

            sessionCount =
                if (ExportCategory.SESSIONS in categories) {
                    sessionCount
                } else {
                    0
                },

            wellbeingCount =
                if (ExportCategory.WELLBEING in categories) {
                    wellbeingCount
                } else {
                    0
                },

            weightCount =
                if (ExportCategory.WEIGHT in categories) {
                    weightCount
                } else {
                    0
                },

            routineCount =
                if (ExportCategory.ROUTINES in categories) {
                    routineCount
                } else {
                    0
                }
        )
    }
}

data class DataDeletionRequest(
    val categories: Set<ExportCategory>,
    val expectedCounts: DataInventory,
    val confirmed: Boolean = false
) {

    val selectedCounts: DataInventory
        get() = expectedCounts.selectedCounts(
            categories
        )

    val totalToDelete: Int
        get() = selectedCounts.totalRecords

    val validationError: String?
        get() = when {

            categories.isEmpty() ->
                "Selecciona al menos una categoría"

            totalToDelete == 0 ->
                "No hay registros seleccionados para eliminar"

            !confirmed ->
                "Debes confirmar la eliminación"

            else -> null
        }

    val isValid: Boolean
        get() = validationError == null
}

data class DataDeletionResult(
    val categories: Set<ExportCategory>,
    val deletedCounts: DataInventory
) {

    val totalDeleted: Int
        get() = deletedCounts.totalRecords

    val hasDeletedRecords: Boolean
        get() = totalDeleted > 0
}