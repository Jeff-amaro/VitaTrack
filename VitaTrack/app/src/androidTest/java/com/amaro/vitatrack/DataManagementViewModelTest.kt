package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.DataInventoryChangedException
import com.amaro.vitatrack.domain.repository.DataManagementRepository
import com.amaro.vitatrack.domain.repository.ExportRepository
import com.amaro.vitatrack.feature.datamanagement.DataManagementUiState
import com.amaro.vitatrack.feature.datamanagement.DataManagementViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class DataManagementViewModelTest {

    private val store = ViewModelStore()

    private val owner = object : ViewModelStoreOwner {

        override val viewModelStore: ViewModelStore
            get() = store
    }

    private lateinit var repository: FakeDataRepository

    private lateinit var viewModel: DataManagementViewModel

    private fun onMainThread(action: () -> Unit) {

        InstrumentationRegistry
            .getInstrumentation()
            .runOnMainSync {
                action()
            }
    }

    private fun createViewModel() {

        onMainThread {

            repository = FakeDataRepository()

            viewModel = ViewModelProvider(
                owner,
                DataManagementViewModel.factory(
                    exportRepository = repository,
                    managementRepository = repository
                )
            )[DataManagementViewModel::class.java]
        }

        awaitState {
            it.isReady && !it.isBusy
        }
    }

    private fun awaitState(
        predicate: (DataManagementUiState) -> Boolean
    ): DataManagementUiState {

        return runBlocking {
            withTimeout(10000L) {
                viewModel.uiState.first {
                    predicate(it)
                }
            }
        }
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_loadsInventoryWithPrivateDefaults() {

        createViewModel()

        val state = viewModel.uiState.value

        assertEquals(3, state.totalRecords)
        assertEquals(2, state.countFor(ExportCategory.ACTIVITIES))
        assertFalse(state.exportRequest.includeNotes)
        assertTrue(state.exportRequest.categories.isEmpty())
        assertTrue(state.deletionCategories.isEmpty())
        assertFalse(state.canPrepareExport)
        assertFalse(state.canRequestDeletion)
    }

    @Test
    fun viewModel_preparesAndCancelsExport() {

        createViewModel()

        onMainThread {

            viewModel.onExportCategoryToggle(
                ExportCategory.ACTIVITIES
            )

            viewModel.prepareExport()
        }

        val prepared = awaitState {
            it.canSaveDocument
        }

        assertNotNull(prepared.pendingDocument)

        assertEquals(
            2,
            prepared.pendingDocument?.totalRecords
        )

        assertFalse(prepared.canEdit)

        onMainThread {
            viewModel.cancelExport()
        }

        val canceled = viewModel.uiState.value

        assertNull(canceled.pendingDocument)
        assertTrue(canceled.canEdit)
        assertEquals(3, canceled.totalRecords)
    }

    @Test
    fun viewModel_handlesWriteErrorAndSuccessfulExport() {

        createViewModel()

        onMainThread {

            viewModel.onExportCategoryToggle(
                ExportCategory.ACTIVITIES
            )

            viewModel.prepareExport()
        }

        awaitState {
            it.canSaveDocument
        }

        onMainThread {

            viewModel.saveExport {

                throw IOException(
                    "Error de escritura simulado"
                )
            }
        }

        val failed = awaitState {
            !it.isBusy &&
                    it.actionError != null
        }

        assertNull(failed.pendingDocument)
        assertTrue(failed.canPrepareExport)

        onMainThread {

            viewModel.prepareExport()
        }

        awaitState {
            it.canSaveDocument
        }

        val writtenDocument =
            AtomicReference<ExportDocument?>(null)

        onMainThread {

            viewModel.saveExport { document ->

                writtenDocument.set(document)
            }
        }

        val saved = awaitState {
            !it.isBusy &&
                    it.successMessage != null
        }

        assertNotNull(writtenDocument.get())

        assertEquals(
            2,
            writtenDocument.get()?.totalRecords
        )

        assertNull(saved.pendingDocument)
        assertNull(saved.actionError)
        assertEquals(3, saved.totalRecords)
    }

    @Test
    fun viewModel_requiresConfirmationBeforeDeletion() {

        createViewModel()

        onMainThread {

            viewModel.onDeletionCategoryToggle(
                ExportCategory.ACTIVITIES
            )

            viewModel.confirmDeletion()
        }

        assertEquals(3, viewModel.uiState.value.totalRecords)

        onMainThread {

            viewModel.requestDeletion()
        }

        val pending = viewModel.uiState.value

        assertTrue(pending.isDeleteConfirmationOpen)
        assertFalse(pending.canEdit)

        assertEquals(
            2,
            pending.pendingDeletion?.totalToDelete
        )

        onMainThread {

            viewModel.cancelDeletion()
        }

        assertFalse(
            viewModel.uiState.value
                .isDeleteConfirmationOpen
        )

        assertEquals(3, repository.currentInventory.totalRecords)

        onMainThread {

            viewModel.requestDeletion()

            viewModel.confirmDeletion()
        }

        val deleted = awaitState {
            !it.isBusy &&
                    it.successMessage != null
        }

        assertEquals(1, deleted.totalRecords)
        assertTrue(deleted.deletionCategories.isEmpty())

        assertEquals(
            1,
            repository.currentInventory.wellbeingCount
        )

        assertEquals(
            "Se eliminaron 2 registros.",
            deleted.successMessage
        )
    }

    @Test
    fun viewModel_refreshesWhenDeletionInventoryChanges() {

        createViewModel()

        onMainThread {

            viewModel.onDeletionCategoryToggle(
                ExportCategory.ACTIVITIES
            )

            viewModel.requestDeletion()

            repository.currentInventory =
                DataInventory(
                    activityCount = 3,
                    wellbeingCount = 1
                )

            viewModel.confirmDeletion()
        }

        val updated = awaitState {
            !it.isBusy &&
                    it.actionError != null
        }

        assertEquals(4, updated.totalRecords)
        assertFalse(updated.isDeleteConfirmationOpen)
        assertTrue(updated.canRequestDeletion)

        assertEquals(
            3,
            updated.selectedDeletionCount
        )

        assertEquals(
            3,
            repository.currentInventory.activityCount
        )

        onMainThread {

            viewModel.requestDeletion()
        }

        assertEquals(
            3,
            viewModel.uiState.value
                .pendingDeletion?.totalToDelete
        )
    }

    private class FakeDataRepository :
        ExportRepository,
        DataManagementRepository {

        @Volatile
        var currentInventory = DataInventory(
            activityCount = 2,
            wellbeingCount = 1
        )

        override suspend fun getInventory():
                DataInventory {

            return currentInventory
        }

        override suspend fun collectRecords(
            request: ExportRequest
        ): ExportSnapshot {

            val activities =
                if (request.isSelected(ExportCategory.ACTIVITIES)) {

                    List(currentInventory.activityCount) { index ->

                        ExportActivity(
                            id = index.toLong() + 1L,
                            title = "Registro ficticio $index",
                            type = "OTHER",
                            recordedAtMillis = 1797156000000L,
                            durationMinutes = null,
                            notes = if (request.includeNotes) {
                                "Nota ficticia"
                            } else {
                                null
                            }
                        )
                    }

                } else {

                    emptyList()
                }

            val wellbeing =
                if (request.isSelected(ExportCategory.WELLBEING)) {

                    List(currentInventory.wellbeingCount) { index ->

                        ExportWellbeing(
                            id = index.toLong() + 1L,
                            mood = "CALM",
                            restQuality = null,
                            recordedAtMillis = 1797156000000L,
                            notes = null
                        )
                    }

                } else {

                    emptyList()
                }

            return ExportSnapshot(
                request = request,
                activities = activities,
                wellbeing = wellbeing
            )
        }

        override suspend fun deleteRecords(
            request: DataDeletionRequest
        ): DataDeletionResult {

            require(request.isValid)

            val selected =
                currentInventory.selectedCounts(
                    request.categories
                )

            if (selected != request.selectedCounts) {
                throw DataInventoryChangedException()
            }

            currentInventory = DataInventory(
                activityCount =
                    currentInventory.activityCount -
                            selected.activityCount,
                sessionCount =
                    currentInventory.sessionCount -
                            selected.sessionCount,
                wellbeingCount =
                    currentInventory.wellbeingCount -
                            selected.wellbeingCount,
                routineCount =
                    currentInventory.routineCount -
                            selected.routineCount
            )

            return DataDeletionResult(
                categories = request.categories,
                deletedCounts = selected
            )
        }
    }
}