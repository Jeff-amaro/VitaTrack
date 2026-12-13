package com.amaro.vitatrack.feature.datamanagement

import com.amaro.vitatrack.domain.model.DataDeletionRequest
import com.amaro.vitatrack.domain.model.DataInventory
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportRequest

data class DataManagementUiState(

    val inventory: DataInventory? = null,

    val exportRequest: ExportRequest =
        ExportRequest.default(),

    val deletionCategories: Set<ExportCategory> =
        emptySet(),

    val pendingDocument: ExportDocument? = null,

    val pendingDeletion: DataDeletionRequest? = null,

    val isLoading: Boolean = true,

    val isPreparingExport: Boolean = false,

    val isWritingExport: Boolean = false,

    val isDeleting: Boolean = false,

    val loadError: String? = null,

    val actionError: String? = null,

    val successMessage: String? = null

) {

    val isBusy: Boolean
        get() = isLoading ||
                isPreparingExport ||
                isWritingExport ||
                isDeleting

    val isReady: Boolean
        get() = inventory != null &&
                loadError == null &&
                !isLoading

    val isAwaitingDestination: Boolean
        get() = pendingDocument != null &&
                !isWritingExport

    val isDeleteConfirmationOpen: Boolean
        get() = pendingDeletion != null

    val canEdit: Boolean
        get() = isReady &&
                !isBusy &&
                pendingDocument == null &&
                pendingDeletion == null

    val totalRecords: Int
        get() = inventory?.totalRecords ?: 0

    val selectedExportCount: Int
        get() = inventory
            ?.selectedCounts(exportRequest.categories)
            ?.totalRecords ?: 0

    val selectedDeletionCount: Int
        get() = inventory
            ?.selectedCounts(deletionCategories)
            ?.totalRecords ?: 0

    val hasRecords: Boolean
        get() = totalRecords > 0

    val canPrepareExport: Boolean
        get() = canEdit &&
                exportRequest.isValid &&
                selectedExportCount > 0

    val canSaveDocument: Boolean
        get() = !isBusy &&
                pendingDocument != null

    val canRequestDeletion: Boolean
        get() = canEdit &&
                deletionCategories.isNotEmpty() &&
                selectedDeletionCount > 0

    val canConfirmDeletion: Boolean
        get() = !isBusy &&
                pendingDeletion?.totalToDelete?.let {
                    it > 0
                } == true

    val canRefresh: Boolean
        get() = !isBusy &&
                pendingDocument == null &&
                pendingDeletion == null

    val canRetryLoading: Boolean
        get() = canRefresh &&
                loadError != null

    val canNavigateBack: Boolean
        get() = !isBusy

    fun countFor(
        category: ExportCategory
    ): Int {
        return inventory?.countFor(category) ?: 0
    }

    fun isExportSelected(
        category: ExportCategory
    ): Boolean {
        return exportRequest.isSelected(category)
    }

    fun isDeletionSelected(
        category: ExportCategory
    ): Boolean {
        return category in deletionCategories
    }
}