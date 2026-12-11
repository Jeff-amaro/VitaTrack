package com.amaro.vitatrack.feature.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.ActivityRepositoryImpl
import com.amaro.vitatrack.data.repository.CalendarRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl

@Composable
fun CalendarRoute(
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current.applicationContext

    val database = remember(context) {

        VitaTrackDatabase.getInstance(
            context
        )
    }

    val exerciseRepository = remember {

        ExerciseRepositoryImpl()
    }

    val exerciseNames = remember(
        exerciseRepository
    ) {

        exerciseRepository.getAll()
            .associate { exercise ->

                exercise.id to exercise.name
            }
    }

    val calendarRepository = remember(
        database,
        exerciseRepository
    ) {

        val activityRepository =
            ActivityRepositoryImpl(
                activityDao =
                    database.activityDao()
            )

        val sessionRepository =
            SessionRepositoryImpl(
                sessionDao =
                    database.sessionDao(),
                exerciseRepository =
                    exerciseRepository
            )

        val wellbeingRepository =
            WellbeingRepositoryImpl(
                wellbeingDao =
                    database.wellbeingDao()
            )

        CalendarRepositoryImpl(
            activityRepository =
                activityRepository,
            sessionRepository =
                sessionRepository,
            wellbeingRepository =
                wellbeingRepository
        )
    }

    val calendarFactory = remember(
        calendarRepository
    ) {

        CalendarViewModel.factory(
            repository = calendarRepository
        )
    }

    val calendarViewModel:
            CalendarViewModel = viewModel(
        factory = calendarFactory
    )

    val uiState by calendarViewModel.uiState
        .collectAsStateWithLifecycle()

    LaunchedEffect(calendarViewModel) {

        calendarViewModel.refreshToday()
    }

    LifecycleEventEffect(
        Lifecycle.Event.ON_RESUME
    ) {

        calendarViewModel.refreshToday()
    }

    CalendarScreen(
        uiState = uiState,

        onPreviousMonth =
            calendarViewModel::previousMonth,

        onNextMonth =
            calendarViewModel::nextMonth,

        onDateSelected =
            calendarViewModel::selectDate,

        onGoToToday =
            calendarViewModel::goToToday,

        onRetry =
            calendarViewModel::retryLoading,

        onFilterChange =
            calendarViewModel::onFilterChange,

        onClearFilter =
            calendarViewModel::clearFilter,

        exerciseNames = exerciseNames,

        modifier = modifier
    )
}