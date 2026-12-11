package com.amaro.vitatrack.feature.analytics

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
import com.amaro.vitatrack.data.repository.AnalyticsRepositoryImpl
import com.amaro.vitatrack.data.repository.CalendarRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl

@Composable
fun AnalyticsRoute(
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current.applicationContext

    val database = remember(context) {

        VitaTrackDatabase.getInstance(
            context
        )
    }

    val analyticsRepository = remember(database) {

        val exerciseRepository =
            ExerciseRepositoryImpl()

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

        val calendarRepository =
            CalendarRepositoryImpl(
                activityRepository =
                    activityRepository,
                sessionRepository =
                    sessionRepository,
                wellbeingRepository =
                    wellbeingRepository
            )

        AnalyticsRepositoryImpl(
            calendarRepository =
                calendarRepository
        )
    }

    val analyticsFactory = remember(
        analyticsRepository
    ) {

        AnalyticsViewModel.factory(
            repository = analyticsRepository
        )
    }

    val analyticsViewModel:
            AnalyticsViewModel = viewModel(
        factory = analyticsFactory
    )

    val uiState by analyticsViewModel.uiState
        .collectAsStateWithLifecycle()

    LaunchedEffect(analyticsViewModel) {

        analyticsViewModel.refreshToday()
    }

    LifecycleEventEffect(
        Lifecycle.Event.ON_RESUME
    ) {

        analyticsViewModel.refreshToday()
    }

    AnalyticsScreen(

        uiState = uiState,

        onPeriodChange =
            analyticsViewModel::onPeriodChange,

        onRetry =
            analyticsViewModel::retryLoading,

        modifier = modifier
    )
}