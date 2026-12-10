package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.RoutineValidator

data class ExerciseRoutine(

    val id: Long = 0,

    val name: String,

    val description: String = "",

    val exerciseIds: List<String>,

    val createdAtMillis: Long =
        System.currentTimeMillis(),

    val updatedAtMillis: Long =
        createdAtMillis

) {

    init {

        require(id >= 0) {
            "El identificador de la rutina no es válido"
        }

        require(
            RoutineValidator.isValid(
                name = name,
                description = description,
                exerciseIds = exerciseIds
            )
        ) {
            "La información de la rutina no es válida"
        }

        require(
            updatedAtMillis >= createdAtMillis
        ) {
            "La fecha de actualización no es válida"
        }
    }

    val exerciseCount: Int
        get() = exerciseIds.size

    fun containsExercise(
        exerciseId: String
    ): Boolean {

        return exerciseId in exerciseIds
    }
}