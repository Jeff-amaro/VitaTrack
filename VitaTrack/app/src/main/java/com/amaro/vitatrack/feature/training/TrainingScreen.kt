package com.amaro.vitatrack.feature.training

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.feature.library.LibraryScreen
import com.amaro.vitatrack.feature.library.LibraryViewModel

@Composable
fun TrainingScreen(
    modifier: Modifier = Modifier
) {

    val factory = remember {

        LibraryViewModel.factory(
            repository = ExerciseRepositoryImpl()
        )
    }

    val libraryViewModel: LibraryViewModel =
        viewModel(
            factory = factory
        )

    val uiState by libraryViewModel.uiState
        .collectAsStateWithLifecycle()

    LibraryScreen(
        uiState = uiState,

        onRetry =
            libraryViewModel::retryLoading,

        onSearchChange =
            libraryViewModel::onSearchChange,

        onCategoryChange =
            libraryViewModel::onCategoryChange,

        onEquipmentChange =
            libraryViewModel::onEquipmentChange,

        onClearFilters =
            libraryViewModel::clearFilters,

        modifier = modifier
    )
}