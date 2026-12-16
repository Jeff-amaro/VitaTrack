package com.amaro.vitatrack.domain.validation

import com.amaro.vitatrack.domain.model.RoutineExercise

object RoutineValidator {

    const val MAX_NAME_LENGTH = 80

    const val MAX_DESCRIPTION_LENGTH = 500

    fun validateName(
        name: String
    ): String? {

        return when {

            name.isBlank() ->

                "Ingresa el nombre de la rutina"

            name.length > MAX_NAME_LENGTH ->

                "El nombre no puede superar los 80 caracteres"

            else -> null
        }
    }

    fun validateDescription(
        description: String
    ): String? {

        return when {

            description.length >
                    MAX_DESCRIPTION_LENGTH ->

                "La descripción no puede superar los 500 caracteres"

            else -> null
        }
    }

    fun validateExercises(
        exerciseIds: List<String>
    ): String? {

        return when {

            exerciseIds.isEmpty() ->

                "Selecciona al menos un ejercicio"

            exerciseIds.any {
                it.isBlank()
            } ->

                "Existe un ejercicio con identificador inválido"

            exerciseIds.size !=
                    exerciseIds.toSet().size ->

                "No se permiten ejercicios duplicados"

            else -> null
        }
    }

    fun validateExerciseEntries(
        exercises: List<RoutineExercise>
    ): String? {

        val exerciseIds = exercises.map { exercise ->
            exercise.exerciseId
        }

        return when {

            exercises.isEmpty() ->

                "Selecciona al menos un ejercicio"

            exerciseIds.any {
                it.isBlank()
            } ->

                "Existe un ejercicio con identificador inválido"

            exerciseIds.size !=
                    exerciseIds.toSet().size ->

                "No se permiten ejercicios duplicados"

            exercises.any {
                it.sets !in RoutineExercise.MIN_SETS..
                        RoutineExercise.MAX_SETS
            } ->

                "El número de series no es válido"

            exercises.any {
                it.reps !in RoutineExercise.MIN_REPS..
                        RoutineExercise.MAX_REPS
            } ->

                "El número de repeticiones no es válido"

            else -> null
        }
    }

    fun isValid(
        name: String,
        description: String,
        exerciseIds: List<String>
    ): Boolean {

        return validateName(name) == null &&
                validateDescription(description) == null &&
                validateExercises(exerciseIds) == null
    }
}