package com.amaro.vitatrack.feature.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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

            Box(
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
                    themeError = themeError,
                    onOpenReminders = {

                        showReminders = true
                    },
                    onOpenDataManagement = {

                        showDataManagement = true
                    }
                )
            }
        }
    }
}
