package com.amaro.vitatrack.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.data.local.preferences.ProfilePreferences
import com.amaro.vitatrack.data.repository.ProfileRepositoryImpl

@Composable
fun ProfileScreen(
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {

    val context =
        LocalContext.current.applicationContext

    // PERSISTENCIA LOCAL

    val preferences = remember(context) {

        ProfilePreferences(
            context = context
        )
    }

    // REPOSITORIO

    val repository = remember(preferences) {

        ProfileRepositoryImpl(
            preferences = preferences
        )
    }

    // FACTORY DEL VIEWMODEL

    val factory = remember(repository) {

        ProfileViewModel.factory(
            repository = repository
        )
    }

    // VIEWMODEL

    val profileViewModel: ProfileViewModel =
        viewModel(
            factory = factory
        )

    // ESTADO REACTIVO

    val uiState by profileViewModel.uiState
        .collectAsStateWithLifecycle()

    // INTERFAZ DEL PERFIL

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

        modifier = modifier,

        themeError = themeError
    )
}