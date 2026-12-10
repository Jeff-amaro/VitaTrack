package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.SessionValidator

data class ExerciseSession(

    val id: Long = 0,

    val title: String,

    val sourceRoutineId: Long? = null,

    val exerciseIds: List<String>,

    val recordedAtMillis: Long =
        System.currentTimeMillis(),

    val durationMinutes: Int? = null,

    val notes: String = ""

) {

    init {

        require(id >= 0) {
            "El identificador de la sesión no es válido"
        }

        require(
            sourceRoutineId == null ||
                    sourceRoutineId > 0
        ) {
            "El identificador de la rutina no es válido"
        }

        require(
            recordedAtMillis > 0
        ) {
            "La fecha del registro no es válida"
        }

        require(
            SessionValidator.isValid(
                title = title,
                notes = notes,
                durationMinutes = durationMinutes,
                exerciseIds = exerciseIds
            )
        ) {
            "La información de la sesión no es válida"
        }
    }

    val exerciseCount: Int
        get() = exerciseIds.size

    val hasRoutine: Boolean
        get() = sourceRoutineId != null

    fun containsExercise(
        exerciseId: String
    ): Boolean {

        return exerciseId in exerciseIds
    }
}