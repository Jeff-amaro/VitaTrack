package com.amaro.vitatrack.feature.records

import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType

data class RecordsUiState(

    val activities: List<ActivityRecord> = emptyList(),

    val title: String = "",

    val type: ActivityType = ActivityType.OTHER,

    val notes: String = "",

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val loadError: String? = null,

    val saveError: String? = null
)