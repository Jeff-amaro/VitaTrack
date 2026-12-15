package com.amaro.vitatrack.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.amaro.vitatrack.feature.analytics.AnalyticsRoute
import com.amaro.vitatrack.feature.home.HomeScreen
import com.amaro.vitatrack.feature.home.HomeViewModel
import com.amaro.vitatrack.feature.profile.ProfileScreen
import com.amaro.vitatrack.feature.records.RecordsHubScreen
import com.amaro.vitatrack.feature.records.RecordsViewModel
import com.amaro.vitatrack.feature.reminder.ReminderViewModel
import com.amaro.vitatrack.feature.training.TrainingScreen

@Composable
fun VitaNavHost(
    navController: NavHostController,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    recordsViewModel: RecordsViewModel,
    reminderViewModel: ReminderViewModel,
    modifier: Modifier = Modifier,
    themeError: String? = null,
    homeViewModel: HomeViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {

    val recordsState by recordsViewModel.uiState
        .collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination =
            VitaDestination.HOME.route,
        modifier = modifier
    ) {

        composable(
            VitaDestination.HOME.route
        ) {

            HomeScreen(
                activities =
                    recordsState.activities,
                activitiesLoading =
                    recordsState.isLoading,
                activitiesError =
                    recordsState.loadError,
                viewModel = homeViewModel,
                onOpenTraining = {
                    if (navController.currentDestination?.route != VitaDestination.TRAINING.route) {
                        navController.navigate(
                            VitaDestination.TRAINING.route
                        ) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onOpenRecords = {
                    if (navController.currentDestination?.route != VitaDestination.RECORDS.route) {
                        navController.navigate(
                            VitaDestination.RECORDS.route
                        ) {
                            popUpTo(
                                navController.graph.findStartDestination().id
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

        composable(
            VitaDestination.TRAINING.route
        ) {

            TrainingScreen()
        }

        composable(
            VitaDestination.RECORDS.route
        ) {

            RecordsHubScreen(
                recordsViewModel =
                    recordsViewModel
            )
        }

        composable(
            VitaDestination.ANALYTICS.route
        ) {

            AnalyticsRoute()
        }

        composable(
            VitaDestination.PROFILE.route
        ) {

            ProfileScreen(
                darkMode = darkMode,
                onThemeChange = onThemeChange,
                reminderViewModel =
                    reminderViewModel,
                themeError = themeError
            )
        }
    }
}