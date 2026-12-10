package com.amaro.vitatrack.domain.model

data class ActivityRecord(

    val id: Long = 0,

    val title: String,

    val type: ActivityType,

    val recordedAtMillis: Long =
        System.currentTimeMillis(),

    val durationMinutes: Int? = null,

    val notes: String = ""

) {

    init {
        require(title.isNotBlank()) {
            "El nombre de la actividad es obligatorio"
        }

        require(
            durationMinutes == null ||
                    durationMinutes > 0
        ) {
            "La duración debe ser mayor a cero"
        }
    }
}