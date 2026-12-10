package com.amaro.vitatrack.feature.wellbeing

import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.validation.WellbeingValidator

data class WellbeingUiState(

    val records: List<WellbeingRecord> = emptyList(),

    val mood: MoodType? = null,

    val restQuality: RestQuality? = null,

    val notes: String = "",

    val recordedAtMillis: Long = 0L,

    val lastSavedRecordId: Long? = null,

    val isFormOpen: Boolean = false,

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val loadError: String? = null,

    val saveError: String? = null,

    val successMessage: String? = null

) {

    val isEmpty: Boolean
        get() = !isLoading &&
                loadError == null &&
                records.isEmpty()

    val canStartRecord: Boolean
        get() = !isLoading &&
                loadError == null &&
                !isFormOpen &&
                !isSaving

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isSaving

    val hasDraft: Boolean
        get() = mood != null ||
                restQuality != null ||
                notes.isNotEmpty()

    val notesError: String?
        get() = WellbeingValidator.validateNotes(
            notes
        )

    val contentError: String?
        get() = WellbeingValidator.validateContent(
            mood = mood,
            restQuality = restQuality,
            notes = notes
        )

    val dateError: String?
        get() = WellbeingValidator.validateDate(
            recordedAtMillis
        )

    val validationError: String?
        get() = notesError ?:
        contentError ?:
        dateError

    val canSave: Boolean
        get() = formEnabled &&
                validationError == null

    val notesCharacterCount: Int
        get() = notes.length

    fun isMoodSelected(
        value: MoodType
    ): Boolean {

        return mood == value
    }

    fun isRestSelected(
        value: RestQuality
    ): Boolean {

        return restQuality == value
    }
}