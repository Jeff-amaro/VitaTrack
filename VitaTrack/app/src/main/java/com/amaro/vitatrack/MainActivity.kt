package com.amaro.vitatrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amaro.vitatrack.core.designsystem.ThemeViewModel
import com.amaro.vitatrack.core.navigation.VitaNavigationBar
import com.amaro.vitatrack.core.navigation.VitaNavHost
import com.amaro.vitatrack.core.notification.AndroidReminderAlarmGateway
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.preferences.ProfilePreferences
import com.amaro.vitatrack.data.local.preferences.ReminderPreferences
import com.amaro.vitatrack.data.repository.ActivityRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.ProfileRepositoryImpl
import com.amaro.vitatrack.data.repository.ReminderRepositoryImpl
import com.amaro.vitatrack.data.repository.RoutineRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import com.amaro.vitatrack.feature.home.HomeViewModel
import com.amaro.vitatrack.feature.records.RecordsViewModel
import com.amaro.vitatrack.feature.reminder.ReminderViewModel
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

class MainActivity : ComponentActivity() {

    private val recordsViewModelFactory by lazy {

        val database =
            VitaTrackDatabase.getInstance(
                applicationContext
            )

        val repository =
            ActivityRepositoryImpl(
                database.activityDao()
            )

        RecordsViewModel.factory(repository)
    }

    private val reminderViewModelFactory by lazy {

        val preferences =
            ReminderPreferences(
                applicationContext
            )

        val repository =
            ReminderRepositoryImpl(
                preferences
            )

        val gateway =
            AndroidReminderAlarmGateway(
                applicationContext
            )

        ReminderViewModel.factory(
            repository = repository,
            alarmGateway = gateway
        )
    }

    private val homeViewModelFactory by lazy {

        val database =
            VitaTrackDatabase.getInstance(
                applicationContext
            )

        val exerciseRepository =
            ExerciseRepositoryImpl()

        HomeViewModel.factory(
            activityRepository =
                ActivityRepositoryImpl(
                    database.activityDao()
                ),
            sessionRepository =
                SessionRepositoryImpl(
                    sessionDao = database.sessionDao(),
                    exerciseRepository = exerciseRepository
                ),
            wellbeingRepository =
                WellbeingRepositoryImpl(
                    database.wellbeingDao()
                ),
            routineRepository =
                RoutineRepositoryImpl(
                    routineDao = database.routineDao(),
                    exerciseRepository = exerciseRepository
                ),
            profileRepository =
                ProfileRepositoryImpl(
                    ProfilePreferences(applicationContext)
                )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val themeViewModel: ThemeViewModel =
                viewModel()

            val recordsViewModel: RecordsViewModel =
                viewModel(
                    factory = recordsViewModelFactory
                )

            val reminderViewModel: ReminderViewModel =
                viewModel(
                    factory = reminderViewModelFactory
                )

            val homeViewModel: HomeViewModel =
                viewModel(
                    factory = homeViewModelFactory
                )

            val darkMode by themeViewModel.darkMode
                .collectAsStateWithLifecycle()

            val themeError by themeViewModel.error
                .collectAsStateWithLifecycle()

            SideEffect {

                val controller =
                    WindowCompat.getInsetsController(
                        window,
                        window.decorView
                    )

                controller.isAppearanceLightStatusBars =
                    !darkMode

                controller.isAppearanceLightNavigationBars =
                    !darkMode
            }

            VitaTrackTheme(
                darkTheme = darkMode
            ) {

                val navController =
                    rememberNavController()

                val navBackStackEntry by navController
                    .currentBackStackEntryAsState()

                val currentRoute =
                    navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor =
                        MaterialTheme.colorScheme.background,
                    bottomBar = {

                        VitaNavigationBar(
                            currentRoute = currentRoute,
                            onDestinationClick = { destination ->

                                if (currentRoute != destination.route) {

                                    navController.navigate(
                                        destination.route
                                    ) {

                                        popUpTo(
                                            navController.graph
                                                .findStartDestination().id
                                        ) {
                                            saveState = true
                                        }

                                        launchSingleTop = true

                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                ) { innerPadding ->

                    VitaNavHost(
                        navController = navController,
                        darkMode = darkMode,
                        onThemeChange =
                            themeViewModel::setDarkMode,
                        recordsViewModel =
                            recordsViewModel,
                        reminderViewModel =
                            reminderViewModel,
                        homeViewModel =
                            homeViewModel,
                        themeError = themeError,
                        modifier =
                            Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}