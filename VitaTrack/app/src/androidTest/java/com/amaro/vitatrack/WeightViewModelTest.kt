package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.repository.WeightRepository
import com.amaro.vitatrack.feature.weight.WeightUiState
import com.amaro.vitatrack.feature.weight.WeightViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeightViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore: ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeWeightRepository

    private lateinit var viewModel:
            WeightViewModel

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
        initialRecords: List<WeightRecord> =
            emptyList()
    ) {

        onMainThread {

            repository =
                FakeWeightRepository(initialRecords)

            viewModel =
                ViewModelProvider(
                    owner,
                    WeightViewModel.factory(
                        repository
                    )
                )[WeightViewModel::class.java]
        }

        awaitState {
            !it.isLoading
        }
    }

    private fun awaitState(
        predicate: (WeightUiState) -> Boolean
    ): WeightUiState {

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
    fun viewModel_validatesAndSavesNewRecord() {

        createViewModel()

        onMainThread {

            viewModel.startCreating()
            viewModel.updateWeightInput("19.9")
        }

        assertNotNull(
            viewModel.uiState.value.weightError
        )

        assertFalse(viewModel.uiState.value.canSave)

        onMainThread {

            viewModel.updateWeightInput("70.25")
        }

        assertNotNull(
            viewModel.uiState.value.weightError
        )

        onMainThread {

            viewModel.updateWeightInput("70,4")
            viewModel.updateNotes(
                "x".repeat(
                    WeightRecord.MAX_NOTES_LENGTH + 1
                )
            )
        }

        assertNotNull(
            viewModel.uiState.value.notesError
        )

        assertFalse(viewModel.uiState.value.canSave)

        onMainThread {

            viewModel.updateNotes("En ayunas")
            viewModel.save()
        }

        val saved = awaitState {
            !it.isSaving &&
                    it.successMessage != null
        }

        assertEquals(
            "Peso registrado correctamente.",
            saved.successMessage
        )

        assertEquals(
            1,
            repository.currentRecords.size
        )

        val record =
            repository.currentRecords.single()

        assertEquals(70.4, record.weightKg, 0.0)
        assertEquals("En ayunas", record.notes)
        assertTrue(record.recordedAtMillis > 0L)
        assertFalse(saved.isFormOpen)
    }

    @Test
    fun viewModel_updatesAndDeletesExistingRecord() {

        val initial = WeightRecord(
            id = 7L,
            weightKg = 70.0,
            recordedAtMillis =
                System.currentTimeMillis()
        )

        createViewModel(
            initialRecords = listOf(initial)
        )

        onMainThread {

            viewModel.startEditing(initial)
            viewModel.updateWeightInput("69.8")
            viewModel.save()
        }

        val updatedState = awaitState {
            !it.isSaving &&
                    it.successMessage ==
                    "Peso actualizado correctamente."
        }

        assertEquals(
            "Peso actualizado correctamente.",
            updatedState.successMessage
        )

        val updated =
            repository.currentRecords.single()

        assertEquals(69.8, updated.weightKg, 0.0)

        onMainThread {

            viewModel.startEditing(updated)
            viewModel.requestDeleteEditing()
        }

        onMainThread {

            assertNotNull(
                viewModel.uiState.value
                    .recordToDelete
            )

            viewModel.confirmDelete()
        }

        val deletedState = awaitState {
            !it.isDeleting &&
                    it.successMessage ==
                    "Registro eliminado correctamente."
        }

        assertEquals(
            "Registro eliminado correctamente.",
            deletedState.successMessage
        )

        assertTrue(repository.currentRecords.isEmpty())
    }

    private class FakeWeightRepository(
        initialRecords: List<WeightRecord> =
            emptyList()
    ) : WeightRepository {

        private val records =
            MutableStateFlow(
                initialRecords.sortedWith(
                    compareByDescending<WeightRecord> {
                        it.recordedAtMillis
                    }
                )
            )

        private var nextId =
            (initialRecords.maxOfOrNull { it.id }
                ?: 0L) + 1L

        val currentRecords: List<WeightRecord>
            get() = records.value

        override fun observeAll():
                Flow<List<WeightRecord>> = records

        override fun observeById(
            id: Long
        ): Flow<WeightRecord?> {

            return records.map { list ->

                list.firstOrNull { it.id == id }
            }
        }

        override suspend fun insert(
            record: WeightRecord
        ): Long {

            require(record.id == 0L)

            val stored = record.copy(
                id = nextId
            )

            nextId += 1L

            records.value =
                (records.value + stored).sortedWith(
                    compareByDescending<WeightRecord> {
                        it.recordedAtMillis
                    }.thenByDescending {
                        it.id
                    }
                )

            return stored.id
        }

        override suspend fun update(
            record: WeightRecord
        ) {

            require(record.id > 0L)

            val index = records.value
                .indexOfFirst { it.id == record.id }

            require(index >= 0)

            records.value =
                records.value.toMutableList().apply {

                    this[index] = record
                }
        }

        override suspend fun deleteById(
            id: Long
        ) {

            require(id > 0L)

            records.value =
                records.value.filterNot { it.id == id }
        }
    }
}
