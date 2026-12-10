package com.amaro.vitatrack.feature.training

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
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
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.preferences.FavoriteExercisePreferences
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.RoutineRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.feature.library.ExerciseDetailScreen
import com.amaro.vitatrack.feature.library.LibraryScreen
import com.amaro.vitatrack.feature.library.LibraryViewModel
import com.amaro.vitatrack.feature.routines.RoutineFormScreen
import com.amaro.vitatrack.feature.routines.RoutineScreen
import com.amaro.vitatrack.feature.routines.RoutineViewModel
import com.amaro.vitatrack.feature.sessions.SessionScreen
import com.amaro.vitatrack.feature.sessions.SessionViewModel

@Composable
fun TrainingScreen(
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current.applicationContext

    val database = remember(context) {

        VitaTrackDatabase.getInstance(context)
    }

    val exerciseRepository = remember {

        ExerciseRepositoryImpl()
    }

    val routineRepository = remember(database) {

        RoutineRepositoryImpl(
            routineDao = database.routineDao(),
            exerciseRepository = exerciseRepository
        )
    }

    val sessionRepository = remember(database) {

        SessionRepositoryImpl(
            sessionDao = database.sessionDao(),
            exerciseRepository = exerciseRepository
        )
    }

    val libraryFactory = remember(context) {

        LibraryViewModel.factory(
            repository = exerciseRepository,
            favoritesRepository =
                FavoriteExercisePreferences(context)
        )
    }

    val routineFactory = remember(routineRepository) {

        RoutineViewModel.factory(
            routineRepository = routineRepository,
            exerciseRepository = exerciseRepository
        )
    }

    val sessionFactory = remember(sessionRepository) {

        SessionViewModel.factory(
            sessionRepository = sessionRepository,
            routineRepository = routineRepository,
            exerciseRepository = exerciseRepository
        )
    }

    val libraryViewModel: LibraryViewModel =
        viewModel(factory = libraryFactory)

    val routineViewModel: RoutineViewModel =
        viewModel(factory = routineFactory)

    val sessionViewModel: SessionViewModel =
        viewModel(factory = sessionFactory)

    val libraryState by libraryViewModel.uiState
        .collectAsStateWithLifecycle()

    val routineState by routineViewModel.uiState
        .collectAsStateWithLifecycle()

    val sessionState by sessionViewModel.uiState
        .collectAsStateWithLifecycle()

    val libraryListState =
        rememberLazyListState()

    val routineListState =
        rememberLazyListState()

    var selectedSection by rememberSaveable {

        mutableStateOf("library")
    }

    var selectedExerciseId by rememberSaveable {

        mutableStateOf<String?>(null)
    }

    val selectedExercise =
        libraryState.exercises.firstOrNull {

            it.id == selectedExerciseId
        }

    val navigationEnabled =
        !routineState.isBusy &&
                routineState.routineToDelete == null &&
                !sessionState.isSaving

    BackHandler(
        enabled =
            !routineState.isFormOpen &&
                    !sessionState.isFormOpen &&
                    (
                            selectedExercise != null ||
                                    selectedSection == "routines"
                            )
    ) {

        when {

            routineState.isDeleting -> Unit

            routineState.routineToDelete != null -> {

                routineViewModel.cancelDelete()
            }

            selectedExercise != null -> {

                selectedExerciseId = null
            }

            else -> {

                selectedSection = "library"
            }
        }
    }

    when {

        routineState.isFormOpen -> {

            RoutineFormScreen(
                uiState = routineState,
                onNameChange =
                    routineViewModel::onNameChange,
                onDescriptionChange =
                    routineViewModel::onDescriptionChange,
                onExerciseToggle =
                    routineViewModel::toggleExercise,
                onMoveExerciseUp =
                    routineViewModel::moveExerciseUp,
                onMoveExerciseDown =
                    routineViewModel::moveExerciseDown,
                onClearExercises =
                    routineViewModel::clearSelectedExercises,
                onRetryCatalog =
                    routineViewModel::retryCatalog,
                onRetryLoading =
                    routineViewModel::retryLoading,
                onSave =
                    routineViewModel::saveRoutine,
                onCancel =
                    routineViewModel::cancelForm,
                modifier = modifier
            )
        }

        sessionState.isFormOpen -> {

            SessionScreen(
                viewModel = sessionViewModel,
                onBackToLibrary = {
                    selectedSection = "library"
                },
                modifier = modifier
            )
        }

        selectedExercise != null -> {

            ExerciseDetailScreen(
                exercise = selectedExercise,
                uiState = libraryState,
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
        }

        else -> {

            Column(
                modifier = modifier.fillMaxSize()
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(
                            rememberScrollState()
                        )
                        .padding(
                            horizontal =
                                VitaDimensions.screenPadding,
                            vertical =
                                VitaDimensions.spaceSmall
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    FilterChip(
                        selected =
                            selectedSection == "library",
                        enabled = navigationEnabled,
                        onClick = {
                            selectedSection = "library"
                        },
                        label = {
                            Text("Biblioteca")
                        }
                    )

                    FilterChip(
                        selected =
                            selectedSection == "routines",
                        enabled = navigationEnabled,
                        onClick = {
                            selectedSection = "routines"
                        },
                        label = {
                            Text("Mis rutinas")
                        }
                    )

                    FilterChip(
                        selected =
                            selectedSection == "sessions",
                        enabled = navigationEnabled,
                        onClick = {
                            selectedSection = "sessions"
                        },
                        label = {
                            Text("Sesiones")
                        }
                    )
                }

                when (selectedSection) {

                    "routines" -> {

                        RoutineScreen(
                            uiState = routineState,
                            onRetry =
                                routineViewModel::retryLoading,
                            onRetryCatalog =
                                routineViewModel::retryCatalog,
                            onClearSuccessMessage =
                                routineViewModel::clearSuccessMessage,
                            onCreate =
                                routineViewModel::startCreating,
                            onEdit =
                                routineViewModel::startEditing,
                            onDeleteRequest =
                                routineViewModel::requestDelete,
                            onDeleteConfirm =
                                routineViewModel::confirmDelete,
                            onDeleteCancel =
                                routineViewModel::cancelDelete,
                            listState = routineListState,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    "sessions" -> {

                        SessionScreen(
                            viewModel = sessionViewModel,
                            onBackToLibrary = {
                                selectedSection = "library"
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    else -> {

                        LibraryScreen(
                            uiState = libraryState,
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

                                selectedExerciseId =
                                    exercise.id
                            },
                            listState = libraryListState,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}