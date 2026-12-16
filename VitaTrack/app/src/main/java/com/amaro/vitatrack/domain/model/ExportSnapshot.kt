package com.amaro.vitatrack.domain.model

data class ExportActivity(
    val id: Long,
    val title: String,
    val type: String,
    val recordedAtMillis: Long,
    val durationMinutes: Int?,
    val notes: String?
)

data class ExportSession(
    val id: Long,
    val title: String,
    val sourceRoutineId: Long?,
    val exerciseIds: List<String>,
    val recordedAtMillis: Long,
    val durationMinutes: Int?,
    val notes: String?
)

data class ExportWellbeing(
    val id: Long,
    val mood: String?,
    val restQuality: String?,
    val recordedAtMillis: Long,
    val notes: String?
)

data class ExportWeight(
    val id: Long,
    val weightKg: Double,
    val recordedAtMillis: Long,
    val notes: String?
)

data class ExportRoutine(
    val id: Long,
    val name: String,
    val description: String?,
    val exerciseIds: List<String>,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class ExportSnapshot(

    val request: ExportRequest,

    val exportedAtMillis: Long =
        System.currentTimeMillis(),

    val activities: List<ExportActivity> =
        emptyList(),

    val sessions: List<ExportSession> =
        emptyList(),

    val wellbeing: List<ExportWellbeing> =
        emptyList(),

    val weights: List<ExportWeight> =
        emptyList(),

    val routines: List<ExportRoutine> =
        emptyList()

) {

    init {

        require(request.isValid) {
            "La configuración de exportación no es válida"
        }

        require(exportedAtMillis > 0) {
            "La fecha de exportación no es válida"
        }

        require(
            request.isSelected(ExportCategory.ACTIVITIES) ||
                    activities.isEmpty()
        )

        require(
            request.isSelected(ExportCategory.SESSIONS) ||
                    sessions.isEmpty()
        )

        require(
            request.isSelected(ExportCategory.WELLBEING) ||
                    wellbeing.isEmpty()
        )

        require(
            request.isSelected(ExportCategory.WEIGHT) ||
                    weights.isEmpty()
        )

        require(
            request.isSelected(ExportCategory.ROUTINES) ||
                    routines.isEmpty()
        )

        require(
            request.includeNotes ||
                    (
                            activities.all { it.notes == null } &&
                                    sessions.all { it.notes == null } &&
                                    wellbeing.all { it.notes == null } &&
                                    weights.all { it.notes == null } &&
                                    routines.all { it.description == null }
                            )
        ) {
            "La exportación contiene notas no autorizadas"
        }
    }

    val activityCount: Int
        get() = activities.size

    val sessionCount: Int
        get() = sessions.size

    val wellbeingCount: Int
        get() = wellbeing.size

    val weightCount: Int
        get() = weights.size

    val routineCount: Int
        get() = routines.size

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

    val countsByCategory: Map<ExportCategory, Int>
        get() = ExportCategory.entries
            .filter { request.isSelected(it) }
            .associateWith { countFor(it) }
}