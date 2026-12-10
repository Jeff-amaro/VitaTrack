package com.amaro.vitatrack.feature.records

import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType

data class RecordsUiState(

    val activities: List<ActivityRecord> = emptyList(),

    val title: String = "",

    val type: ActivityType = ActivityType.OTHER,

    val notes: String = "",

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
        get() = title.isNotBlank() ||
                notes.isNotBlank() ||
                type != ActivityType.OTHER

    val isBusy: Boolean
        get() = isSaving || isDeleting
}