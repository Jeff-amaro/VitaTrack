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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.preferences.FavoriteExercisePreferences
import com.amaro.vitatrack.data.repository.BodyMapRepositoryImpl
import com.amaro.vitatrack.data.repository.EquipmentRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.RoutineRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.feature.bodymap.BodyMapScreen
import com.amaro.vitatrack.feature.bodymap.BodyMapViewModel
import com.amaro.vitatrack.feature.equipment.EquipmentScreen
import com.amaro.vitatrack.feature.equipment.EquipmentViewModel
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

    // REPOSITORIOS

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

    val bodyMapRepository = remember(
        exerciseRepository
    ) {
        BodyMapRepositoryImpl(
            exerciseRepository = exerciseRepository
        )
    }

    val equipmentRepository = remember(
        exerciseRepository
    ) {
        EquipmentRepositoryImpl(
            exerciseRepository = exerciseRepository
        )
    }

    // FACTORIES

    val libraryFactory = remember(context) {
        LibraryViewModel.factory(
            repository = exerciseRepository,
            favoritesRepository =
                FavoriteExercisePreferences(context)
        )
    }

    val routineFactory = remember(
        routineRepository
    ) {
        RoutineViewModel.factory(
            routineRepository = routineRepository,
            exerciseRepository = exerciseRepository
        )
    }

    val sessionFactory = remember(
        sessionRepository
    ) {
        SessionViewModel.factory(
            sessionRepository = sessionRepository,
            routineRepository = routineRepository,
            exerciseRepository = exerciseRepository
        )
    }

    val bodyMapFactory = remember(
        bodyMapRepository
    ) {
        BodyMapViewModel.factory(
            repository = bodyMapRepository
        )
    }

    val equipmentFactory = remember(
        equipmentRepository
    ) {
        EquipmentViewModel.factory(
            repository = equipmentRepository
        )
    }

    // VIEWMODELS

    val libraryViewModel: LibraryViewModel =
        viewModel(factory = libraryFactory)

    val routineViewModel: RoutineViewModel =
        viewModel(factory = routineFactory)

    val sessionViewModel: SessionViewModel =
        viewModel(factory = sessionFactory)

    val bodyMapViewModel: BodyMapViewModel =
        viewModel(factory = bodyMapFactory)

    val equipmentViewModel: EquipmentViewModel =
        viewModel(factory = equipmentFactory)

    // ESTADOS

    val libraryState by libraryViewModel.uiState
        .collectAsStateWithLifecycle()

    val routineState by routineViewModel.uiState
        .collectAsStateWithLifecycle()

    val sessionState by sessionViewModel.uiState
        .collectAsStateWithLifecycle()

    val bodyMapState by bodyMapViewModel.uiState
        .collectAsStateWithLifecycle()

    val equipmentState by equipmentViewModel.uiState
        .collectAsStateWithLifecycle()

    val libraryListState =
        rememberLazyListState()

    val routineListState =
        rememberLazyListState()

    val sectionScrollState =
        rememberScrollState()

    val stateHolder =
        rememberSaveableStateHolder()

    var selectedSection by rememberSaveable {
        mutableStateOf("library")
    }

    var selectedExerciseId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // FICHA SELECCIONADA SEGÚN SU ORIGEN

    val selectedExercise =
        selectedExerciseId?.let { exerciseId ->

            when (selectedSection) {

                "bodymap" -> {
                    bodyMapState.findRelatedExercise(
                        exerciseId
                    )
                }

                "equipment" -> {
                    equipmentState.findRelatedExercise(
                        exerciseId
                    )
                }

                else -> {
                    libraryState.exercises
                        .firstOrNull {
                            it.id == exerciseId
                        }
                }
            }
        }

    val equipmentDetailOpen =
        equipmentState.isDetailOpen ||
                equipmentState.isWithoutEquipmentOpen

    val navigationEnabled =
        !routineState.isBusy &&
                routineState.routineToDelete == null &&
                !sessionState.isBusy &&
                sessionState.sessionToDelete == null

    val sections = remember {
        listOf(
            "library" to "Biblioteca",
            "routines" to "Mis rutinas",
            "sessions" to "Sesiones",
            "bodymap" to "Mapa muscular",
            "equipment" to "Materiales"
        )
    }

    // NAVEGACIÓN HACIA ATRÁS

    BackHandler(
        enabled =
            !routineState.isFormOpen &&
                    !sessionState.isFormOpen &&
                    (
                            selectedExercise != null ||
                                    selectedSection == "routines" ||
                                    selectedSection == "bodymap" ||
                                    selectedSection == "equipment"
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

            selectedSection == "equipment" &&
                    equipmentDetailOpen -> {

                equipmentViewModel.closeDetail()
            }

            navigationEnabled -> {
                selectedExerciseId = null
                selectedSection = "library"
            }
        }
    }

    when {

        // FORMULARIO DE RUTINAS

        routineState.isFormOpen -> {

            RoutineFormScreen(
                uiState = routineState,

                onNameChange =
                    routineViewModel::onNameChange,

                onDescriptionChange =
                    routineViewModel::onDescriptionChange,

                onExerciseToggle =
                    routineViewModel::toggleExercise,

                onExerciseConfigChange =
                    routineViewModel::updateExerciseConfig,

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

        // FORMULARIO DE SESIONES

        sessionState.isFormOpen -> {

            SessionScreen(
                viewModel = sessionViewModel,

                onBackToLibrary = {
                    selectedExerciseId = null
                    selectedSection = "library"
                },

                modifier = modifier
            )
        }

        // FICHA DE LA BIBLIOTECA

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

                backLabel = when (selectedSection) {

                    "bodymap" ->
                        "← Volver al mapa muscular"

                    "equipment" ->
                        "← Volver a materiales"

                    else ->
                        "← Volver a la biblioteca"
                },

                modifier = modifier
            )
        }

        // SECCIONES PRINCIPALES

        else -> {

            Column(
                modifier = modifier.fillMaxSize()
            ) {

                if (selectedSection != "library") {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(
                                sectionScrollState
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

                        sections.forEach { section ->

                            FilterChip(
                                selected =
                                    selectedSection ==
                                            section.first,

                                enabled =
                                    navigationEnabled,

                                onClick = {
                                    selectedExerciseId = null
                                    selectedSection =
                                        section.first
                                },

                                label = {
                                    Text(section.second)
                                }
                            )
                        }
                    }
                }

                when (selectedSection) {

                    // RUTINAS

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

                            listState =
                                routineListState,

                            modifier =
                                Modifier.weight(1f)
                        )
                    }

                    // SESIONES

                    "sessions" -> {

                        SessionScreen(
                            viewModel = sessionViewModel,

                            onBackToLibrary = {
                                selectedExerciseId = null
                                selectedSection = "library"
                            },

                            modifier =
                                Modifier.weight(1f)
                        )
                    }

                    // MAPA MUSCULAR

                    "bodymap" -> {

                        stateHolder.SaveableStateProvider(
                            key = "bodymap"
                        ) {

                            BodyMapScreen(
                                uiState = bodyMapState,

                                onViewChange =
                                    bodyMapViewModel::onViewChange,

                                onRegionSelected =
                                    bodyMapViewModel::onRegionSelected,

                                onReset =
                                    bodyMapViewModel::resetSelection,

                                onRetry =
                                    bodyMapViewModel::retryLoading,

                                onExerciseClick = { exerciseId ->

                                    val exercise =
                                        bodyMapState
                                            .findRelatedExercise(
                                                exerciseId
                                            )

                                    if (
                                        navigationEnabled &&
                                        exercise != null
                                    ) {
                                        selectedExerciseId =
                                            exercise.id
                                    }
                                },

                                modifier =
                                    Modifier.weight(1f)
                            )
                        }
                    }

                    // MATERIALES Y EQUIPAMIENTO

                    "equipment" -> {

                        stateHolder.SaveableStateProvider(
                            key = "equipment"
                        ) {

                            EquipmentScreen(
                                uiState = equipmentState,

                                onSearchChange =
                                    equipmentViewModel::onSearchChange,

                                onCategoryChange =
                                    equipmentViewModel::onCategoryChange,

                                onClearFilters =
                                    equipmentViewModel::clearFilters,

                                onEquipmentClick =
                                    equipmentViewModel::openEquipment,

                                onWithoutEquipmentClick =
                                    equipmentViewModel::openWithoutEquipment,

                                onCloseDetail =
                                    equipmentViewModel::closeDetail,

                                onRetry =
                                    equipmentViewModel::retryLoading,

                                onExerciseClick = { exerciseId ->

                                    val exercise =
                                        equipmentState
                                            .findRelatedExercise(
                                                exerciseId
                                            )

                                    if (
                                        navigationEnabled &&
                                        exercise != null
                                    ) {
                                        selectedExerciseId =
                                            exercise.id
                                    }
                                },

                                modifier =
                                    Modifier.weight(1f)
                            )
                        }
                    }

                    // BIBLIOTECA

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

                            listState =
                                libraryListState,

                            selectedSection =
                                selectedSection,

                            onOpenSection = { section ->
                                selectedExerciseId = null
                                selectedSection = section
                            },

                            modifier =
                                Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}