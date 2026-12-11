package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import com.amaro.vitatrack.feature.wellbeing.WellbeingUiState
import com.amaro.vitatrack.feature.wellbeing.WellbeingViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WellbeingViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeWellbeingRepository

    private lateinit var viewModel:
            WellbeingViewModel

    private fun onMainThread(
        action: () -> Unit
    ) {

        InstrumentationRegistry
            .getInstrumentation()
            .runOnMainSync {
                action()
            }
    }

    private fun createViewModel(
        initialRecords: List<WellbeingRecord> =
            emptyList(),
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository = FakeWellbeingRepository(
                initialRecords
            )

            repository.failNextLoad = failLoading

            viewModel = ViewModelProvider(
                owner,
                WellbeingViewModel.factory(
                    repository
                )
            )[WellbeingViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (WellbeingUiState) -> Boolean
    ): WellbeingUiState {

        return runBlocking {

            withTimeout(5000L) {

                viewModel.uiState.first {
                    predicate(it)
                }
            }
        }
    }

    private fun awaitReady() {

        awaitState {
            !it.isLoading &&
                    it.loadError == null
        }
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_validatesAndCreatesRecord() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.startCreating()

            viewModel.saveRecord()
        }

        val invalid = viewModel.uiState.value

        assertTrue(invalid.isFormOpen)

        assertNotNull(invalid.saveError)

        assertTrue(invalid.records.isEmpty())

        onMainThread {

            viewModel.onMoodChange(
                MoodType.CALM
            )

            viewModel.onNotesChange(
                "  Observación temporal  "
            )

            viewModel.saveRecord()
        }

        val saved = awaitState {

            !it.isBusy &&
                    !it.isFormOpen &&
                    it.records.size == 1
        }

        val record = saved.records.first()

        assertEquals(
            MoodType.CALM,
            record.mood
        )

        assertNull(record.restQuality)

        assertEquals(
            "Observación temporal",
            record.notes
        )

        assertEquals(
            record.id,
            saved.lastSavedRecordId
        )

        assertNotNull(saved.successMessage)

        assertTrue(record.recordedAtMillis > 0L)
    }

    @Test
    fun viewModel_clearsAndCancelsDraft() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.startCreating()

            viewModel.onMoodChange(
                MoodType.CALM
            )

            viewModel.onRestQualityChange(
                RestQuality.RESTED
            )

            viewModel.onNotesChange(
                "Registro temporal"
            )
        }

        assertTrue(
            viewModel.uiState.value.canSave
        )

        onMainThread {

            viewModel.onMoodChange(null)

            viewModel.onRestQualityChange(null)
        }

        val optional =
            viewModel.uiState.value

        assertNull(optional.mood)

        assertNull(optional.restQuality)

        assertTrue(optional.canSave)

        onMainThread {
            viewModel.clearForm()
        }

        val cleared =
            viewModel.uiState.value

        assertFalse(cleared.hasContent)

        assertFalse(cleared.canSave)

        assertTrue(cleared.isFormOpen)

        onMainThread {

            viewModel.onNotesChange(
                "Cambio descartado"
            )

            viewModel.cancelForm()
        }

        val cancelled =
            viewModel.uiState.value

        assertFalse(cancelled.isFormOpen)

        assertFalse(cancelled.hasDraft)

        assertTrue(cancelled.records.isEmpty())
    }

    @Test
    fun viewModel_editsAndPreservesOriginalDate() {

        val original = WellbeingRecord(
            id = 1L,
            mood = MoodType.CALM,
            restQuality = RestQuality.RESTED,
            notes = "Observación original",
            recordedAtMillis = 1000L
        )

        createViewModel(
            initialRecords = listOf(original)
        )

        awaitReady()

        onMainThread {

            viewModel.openHistory()

            viewModel.startEditing(original.id)
        }

        val editing = viewModel.uiState.value

        assertTrue(editing.isEditing)

        assertFalse(editing.hasDraft)

        assertFalse(editing.canSave)

        assertEquals(
            original.recordedAtMillis,
            editing.recordedAtMillis
        )

        onMainThread {

            viewModel.onNotesChange(
                "Cambio descartado"
            )

            viewModel.cancelForm()
        }

        assertEquals(
            original,
            viewModel.uiState.value.records.first()
        )

        onMainThread {

            viewModel.startEditing(original.id)

            viewModel.onNotesChange(
                "Observación actualizada"
            )

            viewModel.onRestQualityChange(null)

            viewModel.saveRecord()
        }

        val updated = awaitState {

            !it.isBusy &&
                    !it.isFormOpen &&
                    it.records.size == 1 &&
                    it.records.first().notes ==
                    "Observación actualizada"
        }

        assertTrue(updated.isHistoryOpen)

        assertEquals(
            original.copy(
                restQuality = null,
                notes = "Observación actualizada"
            ),
            updated.records.first()
        )

        assertEquals(
            "Registro actualizado correctamente",
            updated.successMessage
        )
    }

    @Test
    fun viewModel_deletesOnlyAfterConfirmation() {

        val first = WellbeingRecord(
            id = 1L,
            notes = "Registro uno",
            recordedAtMillis = 1000L
        )

        val second = WellbeingRecord(
            id = 2L,
            notes = "Registro dos",
            recordedAtMillis = 2000L
        )

        createViewModel(
            initialRecords = listOf(second, first)
        )

        awaitReady()

        onMainThread {

            viewModel.openHistory()

            viewModel.requestDelete(first.id)
        }

        assertEquals(
            first,
            viewModel.uiState.value.recordToDelete
        )

        assertEquals(
            2,
            viewModel.uiState.value.records.size
        )

        onMainThread {

            viewModel.cancelDelete()
        }

        assertNull(
            viewModel.uiState.value.recordToDelete
        )

        assertEquals(
            2,
            viewModel.uiState.value.records.size
        )

        onMainThread {

            viewModel.requestDelete(first.id)

            viewModel.confirmDelete()
        }

        val deleted = awaitState {

            !it.isBusy &&
                    it.recordToDelete == null &&
                    it.records.size == 1
        }

        assertEquals(
            second,
            deleted.records.first()
        )

        assertEquals(
            "Registro eliminado correctamente",
            deleted.successMessage
        )
    }

    @Test
    fun viewModel_recoversFromOperationErrors() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.startCreating()

            viewModel.onNotesChange(
                "Registro temporal"
            )

            repository.failNextInsert = true

            viewModel.saveRecord()
        }

        val insertError = awaitState {

            !it.isBusy &&
                    it.saveError != null
        }

        assertTrue(insertError.isFormOpen)

        assertEquals(
            "Registro temporal",
            insertError.notes
        )

        assertTrue(insertError.records.isEmpty())

        onMainThread {

            viewModel.saveRecord()
        }

        val saved = awaitState {

            !it.isBusy &&
                    !it.isFormOpen &&
                    it.records.size == 1
        }

        val recordId =
            saved.records.first().id

        onMainThread {

            viewModel.openHistory()

            viewModel.startEditing(recordId)

            viewModel.onNotesChange(
                "Registro actualizado"
            )

            repository.failNextUpdate = true

            viewModel.saveRecord()
        }

        val updateError = awaitState {

            !it.isBusy &&
                    it.saveError != null &&
                    it.isEditing
        }

        assertEquals(
            "Registro actualizado",
            updateError.notes
        )

        assertEquals(
            "Registro temporal",
            updateError.records.first().notes
        )

        onMainThread {

            viewModel.saveRecord()
        }

        awaitState {

            !it.isBusy &&
                    !it.isFormOpen &&
                    it.records.size == 1 &&
                    it.records.first().notes ==
                    "Registro actualizado"
        }

        onMainThread {

            repository.failNextDelete = true

            viewModel.requestDelete(recordId)

            viewModel.confirmDelete()
        }

        val deleteError = awaitState {

            !it.isBusy &&
                    it.deleteError != null
        }

        assertNotNull(
            deleteError.recordToDelete
        )

        assertEquals(
            1,
            deleteError.records.size
        )

        onMainThread {

            viewModel.confirmDelete()
        }

        val recovered = awaitState {

            !it.isBusy &&
                    it.recordToDelete == null &&
                    it.records.isEmpty()
        }

        assertNull(recovered.deleteError)
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        createViewModel(
            failLoading = true
        )

        val failed = awaitState {

            !it.isLoading &&
                    it.loadError != null
        }

        assertFalse(failed.canStartRecord)

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered = awaitState {

            !it.isLoading &&
                    it.loadError == null
        }

        assertTrue(recovered.canStartRecord)

        assertTrue(recovered.isEmpty)
    }

    private class FakeWellbeingRepository(
        initialRecords: List<WellbeingRecord>
    ) : WellbeingRepository {

        private val records =
            MutableStateFlow(initialRecords)

        private var nextId =
            (initialRecords.maxOfOrNull {
                it.id
            } ?: 0L) + 1L

        var failNextLoad = false
        var failNextInsert = false
        var failNextUpdate = false
        var failNextDelete = false

        override fun observeAll():
                Flow<List<WellbeingRecord>> = flow {

            if (failNextLoad) {

                failNextLoad = false

                error("Error de lectura simulado")
            }

            emitAll(records)
        }

        override fun observeById(
            id: Long
        ): Flow<WellbeingRecord?> {

            return records.map { list ->

                list.firstOrNull {
                    it.id == id
                }
            }
        }

        override suspend fun insert(
            record: WellbeingRecord
        ): Long {

            if (failNextInsert) {

                failNextInsert = false

                error("Error de guardado simulado")
            }

            val id = nextId++

            records.value =
                listOf(record.copy(id = id)) +
                        records.value

            return id
        }

        override suspend fun update(
            record: WellbeingRecord
        ) {

            if (failNextUpdate) {

                failNextUpdate = false

                error("Error de actualización simulado")
            }

            check(
                records.value.any {
                    it.id == record.id
                }
            )

            records.value =
                records.value.map {

                    if (it.id == record.id) {

                        record

                    } else {

                        it
                    }
                }
        }

        override suspend fun deleteById(
            id: Long
        ) {

            if (failNextDelete) {

                failNextDelete = false

                error("Error de eliminación simulado")
            }

            check(
                records.value.any {
                    it.id == id
                }
            )

            records.value =
                records.value.filterNot {
                    it.id == id
                }
        }
    }
}