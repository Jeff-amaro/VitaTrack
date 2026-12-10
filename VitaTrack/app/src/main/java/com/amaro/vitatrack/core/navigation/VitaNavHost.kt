package com.amaro.vitatrack.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.amaro.vitatrack.feature.analytics.AnalyticsScreen
import com.amaro.vitatrack.feature.home.HomeScreen
import com.amaro.vitatrack.feature.profile.ProfileScreen
import com.amaro.vitatrack.feature.records.RecordsScreen
import com.amaro.vitatrack.feature.records.RecordsViewModel
import com.amaro.vitatrack.feature.training.TrainingScreen

@Composable
fun VitaNavHost(
    navController: NavHostController,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    recordsViewModel: RecordsViewModel,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {

    val recordsState by recordsViewModel.uiState
        .collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = VitaDestination.HOME.route,
        modifier = modifier
    ) {

        composable(VitaDestination.HOME.route) {

            HomeScreen(
                activities = recordsState.activities,
                activitiesLoading = recordsState.isLoading,
                activitiesError = recordsState.loadError
            )
        }

        composable(VitaDestination.TRAINING.route) {

            TrainingScreen()
        }

        composable(VitaDestination.RECORDS.route) {

            RecordsScreen(
                uiState = recordsState,
                onTitleChange =
                    recordsViewModel::onTitleChange,
                onTypeChange =
                    recordsViewModel::onTypeChange,
                onNotesChange =
                    recordsViewModel::onNotesChange,
                onSave =
                    recordsViewModel::saveActivity,
                onEdit =
                    recordsViewModel::startEditing,
                onCancelForm =
                    recordsViewModel::cancelForm,
                onDeleteRequest =
                    recordsViewModel::requestDelete,
                onDeleteConfirm =
                    recordsViewModel::confirmDelete,
                onDeleteCancel =
                    recordsViewModel::cancelDelete,
                onSearchChange =
                    recordsViewModel::onSearchQueryChange,
                onFilterChange =
                    recordsViewModel::onFilterChange,
                onClearFilters =
                    recordsViewModel::clearFilters,
                onRetry =
                    recordsViewModel::retryLoading
            )
        }

        composable(VitaDestination.ANALYTICS.route) {

            AnalyticsScreen()
        }

        composable(VitaDestination.PROFILE.route) {

            ProfileScreen(
                darkMode = darkMode,
                onThemeChange = onThemeChange,
                themeError = themeError
            )
        }
    }
}