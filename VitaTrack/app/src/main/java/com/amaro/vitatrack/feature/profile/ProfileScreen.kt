package com.amaro.vitatrack.feature.profile

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.data.local.preferences.ProfilePreferences
import com.amaro.vitatrack.data.repository.ProfileRepositoryImpl
import com.amaro.vitatrack.feature.datamanagement.DataManagementRoute
import com.amaro.vitatrack.feature.reminder.ReminderRoute
import com.amaro.vitatrack.feature.reminder.ReminderViewModel

@Composable
fun ProfileScreen(
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    reminderViewModel: ReminderViewModel,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {

    val context =
        LocalContext.current.applicationContext

    val preferences = remember(context) {

        ProfilePreferences(
            context = context
        )
    }

    val repository = remember(preferences) {

        ProfileRepositoryImpl(
            preferences = preferences
        )
    }

    val factory = remember(repository) {

        ProfileViewModel.factory(
            repository = repository
        )
    }

    val profileViewModel: ProfileViewModel =
        viewModel(
            factory = factory
        )

    val uiState by profileViewModel.uiState
        .collectAsStateWithLifecycle()

    var showReminders by rememberSaveable {

        mutableStateOf(false)
    }

    var showDataManagement by rememberSaveable {

        mutableStateOf(false)
    }

    when {

        showReminders -> {

            ReminderRoute(
                reminderViewModel = reminderViewModel,
                onBack = {
                    showReminders = false
                },
                modifier = modifier
            )
        }

        showDataManagement -> {

            DataManagementRoute(
                onBack = {
                    showDataManagement = false
                },
                modifier = modifier
            )
        }

        else -> {

            Column(
                modifier = modifier.fillMaxSize()
            ) {

                ProfileContentScreen(
                    uiState = uiState,

                    darkMode = darkMode,

                    onThemeChange = onThemeChange,

                    onStartEditing =
                        profileViewModel::startEditing,

                    onAliasChange =
                        profileViewModel::onAliasChange,

                    onSave =
                        profileViewModel::saveProfile,

                    onCancelEditing =
                        profileViewModel::cancelEditing,

                    onRequestClear =
                        profileViewModel::requestClearProfile,

                    onConfirmClear =
                        profileViewModel::confirmClearProfile,

                    onCancelClear =
                        profileViewModel::cancelClearProfile,

                    onRetry =
                        profileViewModel::retryLoading,

                    onDismissSuccess =
                        profileViewModel::clearSuccessMessage,

                    onDismissError =
                        profileViewModel::clearActionError,

                    modifier = Modifier.weight(1f),

                    themeError = themeError
                )

                val canOpenSettings =
                    !uiState.isEditing &&
                            !uiState.isBusy &&
                            !uiState.isClearConfirmationOpen

                Column(
                    modifier = Modifier.padding(
                        horizontal = VitaDimensions.screenPadding,
                        vertical = VitaDimensions.spaceSmall
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
                ) {

                    VitaOutlinedButton(
                        text = "Recordatorios",
                        onClick = {
                            showReminders = true
                        },
                        enabled = canOpenSettings
                    )

                    VitaOutlinedButton(
                        text = "Gestionar datos",
                        onClick = {
                            showDataManagement = true
                        },
                        enabled = canOpenSettings
                    )
                }
            }
        }
    }
}