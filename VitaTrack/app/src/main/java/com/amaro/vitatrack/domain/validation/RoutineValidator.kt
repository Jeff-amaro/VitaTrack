package com.amaro.vitatrack.domain.validation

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