package com.amaro.vitatrack.domain.validation

object SessionValidator {

    const val MAX_TITLE_LENGTH = 80

    const val MAX_NOTES_LENGTH = 500

    fun validateTitle(
        title: String
    ): String? {

        return when {

            title.isBlank() ->
                "Ingresa el nombre de la sesión"

            title.length > MAX_TITLE_LENGTH ->
                "El nombre no puede superar los 80 caracteres"

            else -> null
        }
    }

    fun validateNotes(
        notes: String
    ): String? {

        return when {

            notes.length > MAX_NOTES_LENGTH ->
                "Las observaciones no pueden superar los 500 caracteres"

            else -> null
        }
    }

    fun validateDuration(
        durationMinutes: Int?
    ): String? {

        return when {

            durationMinutes != null &&
                    durationMinutes <= 0 ->
                "La duración debe ser mayor que cero"

            else -> null
        }
    }

    fun validateExercises(
        exerciseIds: List<String>
    ): String? {

        return when {

            exerciseIds.isEmpty() ->
                "Selecciona al menos una actividad realizada"

            exerciseIds.any { it.isBlank() } ->
                "Existe un identificador inválido"

            exerciseIds.size !=
                    exerciseIds.toSet().size ->
                "No se permiten ejercicios duplicados"

            else -> null
        }
    }

    fun isValid(
        title: String,
        notes: String,
        durationMinutes: Int?,
        exerciseIds: List<String>
    ): Boolean {

        return validateTitle(title) == null &&
                validateNotes(notes) == null &&
                validateDuration(durationMinutes) == null &&
                validateExercises(exerciseIds) == null
    }
}