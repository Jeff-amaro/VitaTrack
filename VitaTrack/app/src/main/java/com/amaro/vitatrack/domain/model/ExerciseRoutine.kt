package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.RoutineValidator

data class ExerciseRoutine(

    val id: Long = 0,

    val name: String,

    val description: String = "",

    val exercises: List<RoutineExercise>,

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
            RoutineValidator.validateName(name) == null &&
                    RoutineValidator.validateDescription(
                        description
                    ) == null &&
                    RoutineValidator.validateExerciseEntries(
                        exercises
                    ) == null
        ) {
            "La información de la rutina no es válida"
        }

        require(
            updatedAtMillis >= createdAtMillis
        ) {
            "La fecha de actualización no es válida"
        }
    }

    val exerciseIds: List<String>
        get() = exercises.map { exercise ->
            exercise.exerciseId
        }

    val exerciseCount: Int
        get() = exercises.size

    fun containsExercise(
        exerciseId: String
    ): Boolean {

        return exerciseId in exerciseIds
    }
}
