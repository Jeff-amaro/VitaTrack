package com.amaro.vitatrack.feature.records

import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.validation.ActivityValidator

data class RecordsUiState(

    val activities: List<ActivityRecord> = emptyList(),

    val title: String = "",

    val type: ActivityType = ActivityType.OTHER,

    val notes: String = "",

    val searchQuery: String = "",

    val selectedFilter: ActivityType? = null,

    val editingActivity: ActivityRecord? = null,

    val activityToDelete: ActivityRecord? = null,

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val isDeleting: Boolean = false,

    val loadError: String? = null,

    val saveError: String? = null,

    val deleteError: String? = null,

    val successMessage: String? = null

) {

    val isEditing: Boolean
        get() = editingActivity != null

    val hasDraft: Boolean
        get() = title.isNotEmpty() ||
                notes.isNotEmpty() ||
                type != ActivityType.OTHER

    val isBusy: Boolean
        get() = isSaving || isDeleting

    val formEnabled: Boolean
        get() = !isBusy &&
                activityToDelete == null

    val titleError: String?
        get() = ActivityValidator.validateTitle(title)

    val notesError: String?
        get() = ActivityValidator.validateNotes(notes)

    val canSave: Boolean
        get() = formEnabled &&
                ActivityValidator.isValid(
                    title = title,
                    notes = notes
                )

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotEmpty() ||
                selectedFilter != null

    val filteredActivities: List<ActivityRecord>
        get() {

            val query = searchQuery.trim()

            return activities.filter { activity ->

                val matchesSearch =
                    query.isEmpty() ||
                            activity.title.contains(
                                query,
                                ignoreCase = true
                            )

                val matchesType =
                    selectedFilter == null ||
                            activity.type == selectedFilter

                matchesSearch && matchesType
            }
        }
}