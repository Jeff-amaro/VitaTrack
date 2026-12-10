package com.amaro.vitatrack.core.designsystem

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.amaro.vitatrack.data.local.preferences.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class ThemeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val preferences =
        ThemePreferences(application)

    val darkMode = preferences.darkMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _error = MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            try {
                preferences.setDarkMode(enabled)
                _error.value = null
            } catch (_: IOException) {
                _error.value =
                    "No se pudo guardar la preferencia"
            }
        }
    }
}