package com.amaro.vitatrack.feature.library

import com.amaro.vitatrack.domain.model.Exercise

data class LibraryUiState(

    val exercises: List<Exercise> = emptyList(),

    val isLoading: Boolean = true,

    val error: String? = null

) {

    val totalExercises: Int
        get() = exercises.size

    val isEmpty: Boolean
        get() = !isLoading &&
                error == null &&
                exercises.isEmpty()
}