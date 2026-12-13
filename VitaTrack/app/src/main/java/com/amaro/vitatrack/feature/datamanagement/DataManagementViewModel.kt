package com.amaro.vitatrack.feature.datamanagement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.data.export.ExportFileGenerator
import com.amaro.vitatrack.domain.model.DataDeletionRequest
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportFormat
import com.amaro.vitatrack.domain.model.ExportRequest
import com.amaro.vitatrack.domain.repository.DataInventoryChangedException
import com.amaro.vitatrack.domain.repository.DataManagementRepository
import com.amaro.vitatrack.domain.repository.ExportRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DataManagementViewModel(
    private val exportRepository: ExportRepository,
    private val managementRepository: DataManagementRepository,
    private val fileGenerator: ExportFileGenerator =
        ExportFileGenerator()
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(DataManagementUiState())

    val uiState = _uiState.asStateFlow()

    init {
        loadInventory()
    }

    // INVENTARIO DE REGISTROS

    private fun loadInventory() {

        _uiState.update {
            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        viewModelScope.launch {

            try {
                readInventory()
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    private suspend fun readInventory() {

        try {

            val inventory =
                withContext(Dispatchers.IO) {
                    managementRepository.getInventory()
                }

            _uiState.update { state ->

                state.copy(
                    inventory = inventory,
                    loadError = null,
                    deletionCategories =
                        state.deletionCategories.filter {
                            inventory.countFor(it) > 0
                        }.toSet()
                )
            }

        } catch (exception: CancellationException) {
            throw exception

        } catch (_: Exception) {

            _uiState.update {
                it.copy(
                    inventory = null,
                    loadError =
                        "No se pudo consultar la información almacenada."
                )
            }
        }
    }

    fun refreshInventory() {

        if (!_uiState.value.canRefresh) return

        loadInventory()
    }

    fun retryLoading() {

        if (!_uiState.value.canRetryLoading) return

        loadInventory()
    }

    // CONFIGURACIÓN DE EXPORTACIÓN

    private fun updateExportRequest(
        transform: (ExportRequest) -> ExportRequest
    ) {

        if (!_uiState.value.canEdit) return

        _uiState.update { state ->

            state.copy(
                exportRequest =
                    transform(state.exportRequest),
                actionError = null,
                successMessage = null
            )
        }
    }

    fun onFormatChange(
        format: ExportFormat
    ) {

        updateExportRequest {
            it.withFormat(format)
        }
    }

    fun onExportCategoryToggle(
        category: ExportCategory
    ) {

        updateExportRequest {
            it.toggleCategory(category)
        }
    }

    fun onIncludeNotesChange(
        includeNotes: Boolean
    ) {

        updateExportRequest {
            it.withNotes(includeNotes)
        }
    }

    fun selectAllExportCategories() {

        updateExportRequest {
            it.selectAll()
        }
    }

    fun clearExportCategories() {

        updateExportRequest {
            it.clearCategories()
        }
    }

    // GENERACIÓN DEL ARCHIVO

    fun prepareExport() {

        val state = _uiState.value

        if (!state.canPrepareExport) return

        val request = state.exportRequest.copy(
            categories =
                state.exportRequest.categories.toSet()
        )

        _uiState.update {
            it.copy(
                isPreparingExport = true,
                actionError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val snapshot =
                    withContext(Dispatchers.IO) {
                        exportRepository.collectRecords(
                            request
                        )
                    }

                if (snapshot.isEmpty) {

                    _uiState.update {
                        it.copy(
                            actionError =
                                "No hay registros disponibles para exportar."
                        )
                    }

                    readInventory()

                    return@launch
                }

                val document =
                    withContext(Dispatchers.Default) {
                        fileGenerator.generate(snapshot)
                    }

                _uiState.update {
                    it.copy(
                        pendingDocument = document
                    )
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        actionError =
                            "No se pudo generar el archivo de exportación."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(
                        isPreparingExport = false
                    )
                }
            }
        }
    }

    // GUARDADO EN LA UBICACIÓN ELEGIDA

    fun saveExport(
        writeDocument: suspend (ExportDocument) -> Unit
    ) {

        val state = _uiState.value

        if (!state.canSaveDocument) return

        val document =
            state.pendingDocument ?: return

        _uiState.update {
            it.copy(
                isWritingExport = true,
                actionError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                withContext(Dispatchers.IO) {
                    writeDocument(document)
                }

                _uiState.update {
                    it.copy(
                        successMessage =
                            "Archivo exportado correctamente. " +
                                    "${document.totalRecords} registros incluidos."
                    )
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        actionError =
                            "No se pudo guardar el archivo. " +
                                    "Comprueba la ubicación seleccionada " +
                                    "y vuelve a exportar."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(
                        isWritingExport = false,
                        pendingDocument = null
                    )
                }
            }
        }
    }

    fun cancelExport() {

        if (!_uiState.value.canSaveDocument) return

        _uiState.update {
            it.copy(
                pendingDocument = null,
                actionError = null
            )
        }
    }

    // SELECCIÓN DE DATOS PARA ELIMINAR

    fun onDeletionCategoryToggle(
        category: ExportCategory
    ) {

        val state = _uiState.value

        if (!state.canEdit) return

        if (state.countFor(category) == 0) return

        val categories =
            if (category in state.deletionCategories) {

                state.deletionCategories - category

            } else {

                state.deletionCategories + category
            }

        _uiState.update {
            it.copy(
                deletionCategories = categories,
                actionError = null,
                successMessage = null
            )
        }
    }

    fun clearDeletionCategories() {

        if (!_uiState.value.canEdit) return

        _uiState.update {
            it.copy(
                deletionCategories = emptySet()
            )
        }
    }

    // CONFIRMACIÓN DE ELIMINACIÓN

    fun requestDeletion() {

        val state = _uiState.value

        if (!state.canRequestDeletion) return

        val inventory =
            state.inventory ?: return

        val request = DataDeletionRequest(
            categories =
                state.deletionCategories.toSet(),
            expectedCounts = inventory,
            confirmed = false
        )

        _uiState.update {
            it.copy(
                pendingDeletion = request,
                actionError = null,
                successMessage = null
            )
        }
    }

    fun cancelDeletion() {

        if (_uiState.value.isBusy) return

        _uiState.update {
            it.copy(
                pendingDeletion = null
            )
        }
    }

    fun confirmDeletion() {

        val state = _uiState.value

        if (!state.canConfirmDeletion) return

        val request =
            state.pendingDeletion
                ?.copy(confirmed = true)
                ?: return

        if (!request.isValid) return

        _uiState.update {
            it.copy(
                pendingDeletion = null,
                isDeleting = true,
                actionError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val result =
                    withContext(Dispatchers.IO) {
                        managementRepository.deleteRecords(
                            request
                        )
                    }

                _uiState.update {
                    it.copy(
                        deletionCategories = emptySet(),
                        successMessage =
                            "Se eliminaron ${result.totalDeleted} registros."
                    )
                }

                readInventory()

            } catch (exception: CancellationException) {
                throw exception

            } catch (_: DataInventoryChangedException) {

                _uiState.update {
                    it.copy(
                        actionError =
                            "Los registros han cambiado. " +
                                    "Revisa la selección y confirma nuevamente."
                    )
                }

                readInventory()

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        actionError =
                            "No se pudieron eliminar los registros."
                    )
                }

                readInventory()

            } finally {

                _uiState.update {
                    it.copy(
                        isDeleting = false
                    )
                }
            }
        }
    }

    // MENSAJES

    fun clearSuccessMessage() {

        _uiState.update {
            it.copy(successMessage = null)
        }
    }

    fun clearActionError() {

        _uiState.update {
            it.copy(actionError = null)
        }
    }

    // FACTORY

    companion object {

        fun factory(
            exportRepository: ExportRepository,
            managementRepository: DataManagementRepository,
            fileGenerator: ExportFileGenerator =
                ExportFileGenerator()
        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    DataManagementViewModel(
                        exportRepository = exportRepository,
                        managementRepository =
                            managementRepository,
                        fileGenerator = fileGenerator
                    )
                }
            }
    }
}