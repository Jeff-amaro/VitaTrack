package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.WellbeingValidator

data class WellbeingRecord(

    val id: Long = 0L,

    val mood: MoodType? = null,

    val restQuality: RestQuality? = null,

    val notes: String = "",

    val recordedAtMillis: Long =
        System.currentTimeMillis()

) {

    init {

        require(id >= 0L) {

            "El identificador del registro no es válido"
        }

        require(
            WellbeingValidator.isValid(

                mood = mood,

                restQuality = restQuality,

                notes = notes,

                recordedAtMillis =
                    recordedAtMillis
            )
        ) {

            "La información del registro no es válida"
        }
    }

    val hasMood: Boolean
        get() = mood != null

    val hasRestQuality: Boolean
        get() = restQuality != null

    val hasNotes: Boolean
        get() = notes.isNotBlank()
}