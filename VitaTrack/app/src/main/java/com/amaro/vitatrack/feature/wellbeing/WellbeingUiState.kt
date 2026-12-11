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

    val editingRecord: WellbeingRecord? = null,
    val recordToDelete: WellbeingRecord? = null,
    val lastSavedRecordId: Long? = null,

    val isHistoryOpen: Boolean = false,
    val isFormOpen: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,

    val loadError: String? = null,
    val saveError: String? = null,
    val deleteError: String? = null,
    val successMessage: String? = null
) {

    val isEditing: Boolean
        get() = editingRecord != null

    val isBusy: Boolean
        get() = isSaving || isDeleting

    val isEmpty: Boolean
        get() = !isLoading &&
                loadError == null &&
                records.isEmpty()

    val canManageRecords: Boolean
        get() = !isLoading &&
                loadError == null &&
                !isFormOpen &&
                !isBusy &&
                recordToDelete == null

    val canStartRecord: Boolean
        get() = canManageRecords

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isBusy &&
                recordToDelete == null

    val hasContent: Boolean
        get() = mood != null ||
                restQuality != null ||
                notes.isNotEmpty()

    val hasDraft: Boolean
        get() {

            val original = editingRecord

            return if (original != null) {

                mood != original.mood ||
                        restQuality != original.restQuality ||
                        notes != original.notes

            } else {

                hasContent
            }
        }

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
                validationError == null &&
                (!isEditing || hasDraft)

    val notesCharacterCount: Int
        get() = notes.length

    fun isMoodSelected(value: MoodType): Boolean {
        return mood == value
    }

    fun isRestSelected(value: RestQuality): Boolean {
        return restQuality == value
    }
}