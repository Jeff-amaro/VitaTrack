package com.amaro.vitatrack.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            ProfileUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {

        observeProfile()
    }

    private fun observeProfile() {

        observationJob?.cancel()

        _uiState.update {

            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        observationJob = viewModelScope.launch {

            try {

                repository.observeProfile()
                    .collect { profile ->

                        _uiState.update { state ->

                            state.copy(

                                profile = profile,

                                draftAlias =
                                    if (state.isEditing) {

                                        state.draftAlias

                                    } else {

                                        profile.alias
                                    },

                                isLoading = false,

                                loadError = null
                            )
                        }
                    }

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(

                        isLoading = false,

                        loadError =
                            "No se pudo cargar el perfil local."
                    )
                }
            }
        }
    }

    fun retryLoading() {

        if (!_uiState.value.canRetry) {

            return
        }

        observeProfile()
    }

    fun startEditing() {

        val state =
            _uiState.value

        if (!state.canEdit) {

            return
        }

        _uiState.update {

            it.copy(

                draftAlias =
                    it.profile.alias,

                isEditing = true,

                actionError = null,

                successMessage = null
            )
        }
    }

    fun onAliasChange(
        alias: String
    ) {

        if (!_uiState.value.formEnabled) {

            return
        }

        _uiState.update {

            it.copy(

                draftAlias = alias,

                actionError = null
            )
        }
    }

    fun cancelEditing() {

        if (!_uiState.value.canCancel) {

            return
        }

        _uiState.update {

            it.copy(

                draftAlias =
                    it.profile.alias,

                isEditing = false,

                actionError = null
            )
        }
    }

    fun saveProfile() {

        val state =
            _uiState.value

        if (!state.canSave) {

            return
        }

        val updatedProfile =
            LocalProfile.fromAlias(
                state.draftAlias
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

                repository.saveProfile(
                    updatedProfile
                )

                _uiState.update {

                    it.copy(

                        profile =
                            updatedProfile,

                        draftAlias =
                            updatedProfile.alias,

                        isEditing = false,

                        isSaving = false,

                        actionError = null,

                        successMessage =
                            "Perfil actualizado correctamente."
                    )
                }

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(

                        isSaving = false,

                        actionError =
                            "No se pudo guardar el perfil. Inténtalo nuevamente."
                    )
                }
            }
        }
    }

    fun requestClearProfile() {

        if (!_uiState.value.canClear) {

            return
        }

        _uiState.update {

            it.copy(

                isClearConfirmationOpen = true,

                actionError = null,

                successMessage = null
            )
        }
    }

    fun cancelClearProfile() {

        if (_uiState.value.isBusy) {

            return
        }

        _uiState.update {

            it.copy(

                isClearConfirmationOpen = false,

                actionError = null
            )
        }
    }

    fun confirmClearProfile() {

        if (!_uiState.value.canConfirmClear) {

            return
        }

        _uiState.update {

            it.copy(

                isClearing = true,

                isClearConfirmationOpen = false,

                actionError = null,

                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                repository.clearProfile()

                _uiState.update {

                    it.copy(

                        profile =
                            LocalProfile.empty(),

                        draftAlias = "",

                        isEditing = false,

                        isClearing = false,

                        actionError = null,

                        successMessage =
                            "El alias del perfil fue eliminado."
                    )
                }

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(

                        isClearing = false,

                        actionError =
                            "No se pudo eliminar el alias. Inténtalo nuevamente."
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
            repository: ProfileRepository
        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    ProfileViewModel(
                        repository = repository
                    )
                }
            }
    }
}