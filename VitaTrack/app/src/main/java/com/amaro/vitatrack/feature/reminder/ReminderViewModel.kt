package com.amaro.vitatrack.feature.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.core.notification.ReminderAlarmGateway
import com.amaro.vitatrack.core.notification.ReminderScheduler
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.repository.ReminderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

class ReminderViewModel(

    private val repository:
    ReminderRepository,

    private val alarmGateway:
    ReminderAlarmGateway

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            ReminderUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    init {

        loadSettings()
    }

    private fun loadSettings() {

        _uiState.update {

            it.copy(
                isLoading = true,
                loadError = null,
                actionError = null
            )
        }

        refreshNotificationStatus()

        viewModelScope.launch {

            try {

                ReminderScheduler.operationMutex
                    .withLock {

                        val settings =
                            repository
                                .observeSettings()
                                .first()

                        updateSavedSettings(
                            settings
                        )

                        synchronizeAlarm(
                            settings
                        )
                    }

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(

                        loadError =
                            "No se pudieron cargar los recordatorios."
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun updateSavedSettings(
        settings: ReminderSettings
    ) {

        _uiState.update {

            it.copy(

                settings = settings,

                draftEnabled =
                    settings.enabled,

                draftHour =
                    settings.hour,

                draftMinute =
                    settings.minute,

                draftWeightReminderEnabled =
                    settings.weightReminderEnabled
            )
        }
    }

    private fun synchronizeAlarm(
        settings: ReminderSettings
    ): Boolean {

        return try {

            val nextTrigger =
                alarmGateway.applySettings(
                    settings
                )

            _uiState.update {

                it.copy(

                    nextTriggerMillis =
                        nextTrigger,

                    scheduleError = null
                )
            }

            true

        } catch (
            exception: CancellationException
        ) {

            throw exception

        } catch (_: Exception) {

            _uiState.update {

                it.copy(

                    nextTriggerMillis = null,

                    scheduleError =
                        "No se pudo actualizar la programación del recordatorio."
                )
            }

            false
        }
    }

    fun refreshNotificationStatus() {

        try {

            val status =
                alarmGateway.getStatus()

            _uiState.update {

                it.copy(
                    notificationStatus = status
                )
            }

        } catch (_: Exception) {

            _uiState.update {

                it.copy(

                    notificationStatus = null,

                    actionError =
                        "No se pudo comprobar el permiso de notificaciones."
                )
            }
        }
    }

    fun onEnabledChange(
        enabled: Boolean
    ) {

        if (!_uiState.value.canEdit) {

            return
        }

        _uiState.update {

            it.copy(

                draftEnabled = enabled,

                actionError = null,

                successMessage = null
            )
        }
    }

    fun onWeightReminderChange(
        enabled: Boolean
    ) {

        if (!_uiState.value.canEdit) {

            return
        }

        _uiState.update {

            it.copy(
                draftWeightReminderEnabled = enabled,
                actionError = null,
                successMessage = null
            )
        }
    }

    fun onTimeChange(
        hour: Int,
        minute: Int
    ) {

        if (!_uiState.value.canEdit) {

            return
        }

        _uiState.update {

            it.copy(

                draftHour = hour,

                draftMinute = minute,

                actionError = null,

                successMessage = null
            )
        }
    }

    fun cancelChanges() {

        if (!_uiState.value.canCancelChanges) {

            return
        }

        _uiState.update { state ->

            state.copy(

                draftEnabled =
                    state.settings.enabled,

                draftHour =
                    state.settings.hour,

                draftMinute =
                    state.settings.minute,

                draftWeightReminderEnabled =
                    state.settings.weightReminderEnabled,

                actionError = null,

                successMessage = null
            )
        }
    }

    fun saveSettings() {

        val state =
            _uiState.value

        if (
            !state.canEdit ||
            !state.hasChanges ||
            state.timeError != null
        ) {

            return
        }

        refreshNotificationStatus()

        if (!_uiState.value.canSave) {

            _uiState.update {

                it.copy(

                    actionError =
                        "Permite las notificaciones antes de activar el recordatorio."
                )
            }

            return
        }

        val updatedSettings =
            ReminderSettings(

                enabled =
                    state.draftEnabled,

                hour =
                    state.draftHour,

                minute =
                    state.draftMinute,

                weightReminderEnabled =
                    state.draftWeightReminderEnabled
            )

        _uiState.update {

            it.copy(

                isSaving = true,

                actionError = null,

                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                ReminderScheduler.operationMutex
                    .withLock {

                        if (updatedSettings.enabled ||
                            updatedSettings
                                .weightReminderEnabled
                        ) {

                            refreshNotificationStatus()

                            if (
                                !_uiState.value
                                    .notificationsAvailable
                            ) {

                                _uiState.update {

                                    it.copy(

                                        actionError =
                                            "Las notificaciones no est\u00e1n disponibles."
                                    )
                                }

                                return@withLock
                            }
                        }

                        // Primero guardar las preferencias.

                        repository.saveSettings(
                            updatedSettings
                        )

                        updateSavedSettings(
                            updatedSettings
                        )

                        // Después programar o cancelar.

                        val synchronized =
                            synchronizeAlarm(
                                updatedSettings
                            )

                        if (synchronized) {

                            _uiState.update {

                                it.copy(

                                    successMessage =
                                        if (
                                            updatedSettings.enabled ||
                                            updatedSettings
                                                .weightReminderEnabled
                                        ) {

                                            "Recordatorio guardado y programado."

                                        } else {

                                            "Recordatorio desactivado."
                                        }
                                )
                            }
                        }
                    }

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(

                        actionError =
                            "No se pudieron guardar las preferencias."
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        isSaving = false
                    )
                }
            }
        }
    }

    fun retryLoading() {

        if (
            !_uiState.value.canRetryLoading
        ) {

            return
        }

        loadSettings()
    }

    fun retryScheduling() {

        val state =
            _uiState.value

        if (!state.canRetryScheduling) {

            return
        }

        _uiState.update {

            it.copy(

                isSynchronizing = true,

                actionError = null,

                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                ReminderScheduler.operationMutex
                    .withLock {

                        val synchronized =
                            synchronizeAlarm(
                                state.settings
                            )

                        if (synchronized) {

                            _uiState.update {

                                it.copy(

                                    successMessage =
                                        "Programación actualizada correctamente."
                                )
                            }
                        }
                    }

            } finally {

                _uiState.update {

                    it.copy(
                        isSynchronizing = false
                    )
                }
            }
        }
    }

    fun clearSuccessMessage() {

        _uiState.update {

            it.copy(
                successMessage = null
            )
        }
    }

    fun clearActionError() {

        _uiState.update {

            it.copy(
                actionError = null
            )
        }
    }

    companion object {

        fun factory(

            repository: ReminderRepository,

            alarmGateway: ReminderAlarmGateway

        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    ReminderViewModel(

                        repository = repository,

                        alarmGateway = alarmGateway
                    )
                }
            }
    }
}