package com.amaro.vitatrack.feature.training

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.data.local.preferences.FavoriteExercisePreferences
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.feature.library.ExerciseDetailScreen
import com.amaro.vitatrack.feature.library.LibraryScreen
import com.amaro.vitatrack.feature.library.LibraryViewModel

@Composable
fun TrainingScreen(
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current.applicationContext

    val factory = remember(context) {

        LibraryViewModel.factory(
            repository = ExerciseRepositoryImpl(),
            favoritesRepository =
                FavoriteExercisePreferences(context)
        )
    }

    val libraryViewModel: LibraryViewModel =
        viewModel(
            factory = factory
        )

    val uiState by libraryViewModel.uiState
        .collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    var selectedExerciseId by rememberSaveable {

        mutableStateOf<String?>(null)
    }

    val selectedExercise = uiState.exercises
        .firstOrNull { exercise ->

            exercise.id == selectedExerciseId
        }

    BackHandler(
        enabled = selectedExercise != null
    ) {

        selectedExerciseId = null
    }

    if (selectedExercise != null) {

        ExerciseDetailScreen(
            exercise = selectedExercise,

            uiState = uiState,

            onFavoriteClick = {

                libraryViewModel.toggleFavorite(
                    selectedExercise.id
                )
            },

            onRetryFavorites =
                libraryViewModel::retryFavorites,

            onBack = {

                selectedExerciseId = null
            },

            modifier = modifier
        )

    } else {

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

            onFavoriteClick =
                libraryViewModel::toggleFavorite,

            onFavoritesFilterChange =
                libraryViewModel::onFavoritesFilterChange,

            onRetryFavorites =
                libraryViewModel::retryFavorites,

            onExerciseClick = { exercise ->

                selectedExerciseId = exercise.id
            },

            listState = listState,

            modifier = modifier
        )
    }
}