package com.amaro.vitatrack.domain.validation

object ActivityValidator {

    const val MAX_TITLE_LENGTH = 80

    const val MAX_NOTES_LENGTH = 500

    fun validateTitle(title: String): String? {

        return when {

            title.isBlank() ->
                "Ingresa el nombre de la actividad"

            title.length > MAX_TITLE_LENGTH ->
                "El nombre no puede superar los 80 caracteres"

            else -> null
        }
    }

    fun validateNotes(notes: String): String? {

        return when {

            notes.length > MAX_NOTES_LENGTH ->
                "Las observaciones no pueden superar los 500 caracteres"

            else -> null
        }
    }

    fun isValid(
        title: String,
        notes: String
    ): Boolean {

        return validateTitle(title) == null &&
                validateNotes(notes) == null
    }
}