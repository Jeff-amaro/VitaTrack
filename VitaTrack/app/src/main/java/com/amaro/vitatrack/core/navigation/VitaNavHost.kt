package com.amaro.vitatrack.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.amaro.vitatrack.feature.analytics.AnalyticsScreen
import com.amaro.vitatrack.feature.home.HomeScreen
import com.amaro.vitatrack.feature.profile.ProfileScreen
import com.amaro.vitatrack.feature.records.RecordsScreen
import com.amaro.vitatrack.feature.training.TrainingScreen

@Composable
fun VitaNavHost(
    navController: NavHostController,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {
    NavHost(
        navController = navController,
        startDestination = VitaDestination.HOME.route,
        modifier = modifier
    ) {

        composable(
            route = VitaDestination.HOME.route
        ) {
            HomeScreen(
                onTrainingClick = {
                    navController.navigate(
                        VitaDestination.TRAINING.route
                    )
                },
                onRecordsClick = {
                    navController.navigate(
                        VitaDestination.RECORDS.route
                    )
                },
                onAnalyticsClick = {
                    navController.navigate(
                        VitaDestination.ANALYTICS.route
                    )
                },
                onProfileClick = {
                    navController.navigate(
                        VitaDestination.PROFILE.route
                    )
                }
            )
        }

        composable(
            route = VitaDestination.TRAINING.route
        ) {
            TrainingScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = VitaDestination.RECORDS.route
        ) {
            RecordsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = VitaDestination.ANALYTICS.route
        ) {
            AnalyticsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = VitaDestination.PROFILE.route
        ) {
            ProfileScreen(
                darkMode = darkMode,
                onThemeChange = onThemeChange,
                themeError = themeError,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}