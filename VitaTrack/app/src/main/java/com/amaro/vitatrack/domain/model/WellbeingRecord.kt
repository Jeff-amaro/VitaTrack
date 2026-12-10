package com.amaro.vitatrack.domain.validation

import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality

object WellbeingValidator {

    const val MAX_NOTES_LENGTH = 500

    fun validateNotes(
        notes: String
    ): String? {

        return when {

            notes.length > MAX_NOTES_LENGTH ->

                "Las observaciones no pueden superar los 500 caracteres"

            else -> null
        }
    }

    fun validateContent(
        mood: MoodType?,
        restQuality: RestQuality?,
        notes: String
    ): String? {

        return if (
            mood == null &&
            restQuality == null &&
            notes.isBlank()
        ) {

            "Agrega al menos un dato al registro"

        } else {

            null
        }
    }

    fun validateDate(
        recordedAtMillis: Long
    ): String? {

        return if (
            recordedAtMillis <= 0L
        ) {

            "La fecha del registro no es válida"

        } else {

            null
        }
    }

    fun isValid(
        mood: MoodType?,
        restQuality: RestQuality?,
        notes: String,
        recordedAtMillis: Long
    ): Boolean {

        return validateNotes(notes) == null &&
                validateContent(
                    mood,
                    restQuality,
                    notes
                ) == null &&
                validateDate(
                    recordedAtMillis
                ) == null
    }
}