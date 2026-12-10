package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.repository.ActivityRepository
import com.amaro.vitatrack.feature.records.RecordsUiState
import com.amaro.vitatrack.feature.records.RecordsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordsViewModelTest {

    private val store = ViewModelStore()

    private val owner = object : ViewModelStoreOwner {

        override val viewModelStore: ViewModelStore
            get() = store
    }

    private lateinit var viewModel: RecordsViewModel

    private lateinit var repository: FakeActivityRepository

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
        initialActivities: List<ActivityRecord> = emptyList(),
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository = FakeActivityRepository(
                initialActivities
            )

            repository.failNextLoad = failLoading

            viewModel = ViewModelProvider(
                owner,
                RecordsViewModel.factory(repository)
            )[RecordsViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (RecordsUiState) -> Boolean
    ): RecordsUiState {

        return runBlocking {

            withTimeout(5000L) {

                viewModel.uiState.first {
                    predicate(it)
                }
            }
        }
    }

    private fun sampleActivity(): ActivityRecord {

        return ActivityRecord(
            id = 1L,
            title = "Actividad original",
            type = ActivityType.WALKING,
            recordedAtMillis = 1000L,
            durationMinutes = 15,
            notes = "Observacion original"
        )
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_validatesAndCreatesActivity() {

        createViewModel()

        awaitState {
            !it.isLoading
        }

        onMainThread {

            viewModel.onTitleChange("   ")
            viewModel.saveActivity()
        }

        val invalidState = viewModel.uiState.value

        assertNotNull(invalidState.saveError)

        assertTrue(
            invalidState.activities.isEmpty()
        )

        onMainThread {

            viewModel.onTitleChange(
                "  Caminata de prueba  "
            )

            viewModel.onTypeChange(
                ActivityType.WALKING
            )

            viewModel.onNotesChange(
                "Registro ficticio"
            )

            viewModel.saveActivity()
        }

        val state = awaitState {

            !it.isSaving &&
                    it.activities.size == 1 &&
                    it.successMessage != null
        }

        val activity = state.activities.first()

        assertEquals(
            "Caminata de prueba",
            activity.title
        )

        assertEquals(
            ActivityType.WALKING,
            activity.type
        )

        assertEquals("", state.title)

        assertEquals("", state.notes)

        assertNull(state.saveError)
    }

    @Test
    fun viewModel_editsWithoutDuplicatingActivity() {

        val original = sampleActivity()

        createViewModel(
            initialActivities = listOf(original)
        )

        awaitState {
            !it.isLoading &&
                    it.activities.size == 1
        }

        onMainThread {

            viewModel.startEditing(original)
        }

        assertTrue(
            viewModel.uiState.value.isEditing
        )

        onMainThread {

            viewModel.onTitleChange(
                "Actividad actualizada"
            )

            viewModel.onNotesChange(
                "Observacion actualizada"
            )

            viewModel.saveActivity()
        }

        val state = awaitState {

            !it.isSaving &&
                    it.successMessage != null &&
                    it.activities.size == 1 &&
                    it.activities.first().title ==
                    "Actividad actualizada"
        }

        val updated = state.activities.first()

        assertEquals(original.id, updated.id)

        assertEquals(
            original.recordedAtMillis,
            updated.recordedAtMillis
        )

        assertEquals(
            original.durationMinutes,
            updated.durationMinutes
        )

        assertEquals(
            "Observacion actualizada",
            updated.notes
        )

        assertFalse(state.isEditing)
    }

    @Test
    fun viewModel_deletesOnlyAfterConfirmation() {

        val activity = sampleActivity()

        createViewModel(
            initialActivities = listOf(activity)
        )

        awaitState {
            !it.isLoading &&
                    it.activities.size == 1
        }

        onMainThread {

            viewModel.requestDelete(activity)
        }

        assertEquals(
            activity,
            viewModel.uiState.value.activityToDelete
        )

        onMainThread {

            viewModel.cancelDelete()
        }

        assertNull(
            viewModel.uiState.value.activityToDelete
        )

        assertEquals(
            1,
            viewModel.uiState.value.activities.size
        )

        onMainThread {

            viewModel.requestDelete(activity)

            viewModel.confirmDelete()
        }

        val state = awaitState {

            !it.isDeleting &&
                    it.activities.isEmpty() &&
                    it.successMessage != null
        }

        assertNull(state.activityToDelete)

        assertNull(state.deleteError)

        assertEquals(
            "Actividad eliminada correctamente",
            state.successMessage
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        val activity = sampleActivity()

        createViewModel(
            initialActivities = listOf(activity),
            failLoading = true
        )

        val errorState = awaitState {

            !it.isLoading &&
                    it.loadError != null
        }

        assertNotNull(errorState.loadError)

        onMainThread {

            viewModel.retryLoading()
        }

        val recoveredState = awaitState {

            !it.isLoading &&
                    it.loadError == null &&
                    it.activities.size == 1
        }

        assertEquals(
            activity,
            recoveredState.activities.first()
        )
    }

    @Test
    fun viewModel_preservesDraftAfterSavingError() {

        createViewModel()

        awaitState {
            !it.isLoading
        }

        onMainThread {

            repository.failNextInsert = true

            viewModel.onTitleChange(
                "Actividad de prueba"
            )

            viewModel.onNotesChange(
                "Observacion de prueba"
            )

            viewModel.saveActivity()
        }

        val errorState = awaitState {

            !it.isSaving &&
                    it.saveError != null
        }

        assertEquals(
            "Actividad de prueba",
            errorState.title
        )

        assertEquals(
            "Observacion de prueba",
            errorState.notes
        )

        assertTrue(
            errorState.activities.isEmpty()
        )

        assertTrue(errorState.canSave)

        onMainThread {

            viewModel.saveActivity()
        }

        val recoveredState = awaitState {

            !it.isSaving &&
                    it.saveError == null &&
                    it.activities.size == 1 &&
                    it.successMessage != null
        }

        assertEquals("", recoveredState.title)

        assertEquals("", recoveredState.notes)
    }

    private class FakeActivityRepository(
        initialActivities: List<ActivityRecord>
    ) : ActivityRepository {

        private val records = MutableStateFlow(
            initialActivities.sortedByDescending {
                it.recordedAtMillis
            }
        )

        private var nextId =
            (initialActivities.maxOfOrNull {
                it.id
            } ?: 0L) + 1L

        var failNextLoad = false

        var failNextInsert = false

        override fun observeAll():
                Flow<List<ActivityRecord>> = flow {

            if (failNextLoad) {

                failNextLoad = false

                throw IllegalStateException(
                    "Error de lectura simulado"
                )
            }

            emitAll(records)
        }

        override fun observeById(
            id: Long
        ): Flow<ActivityRecord?> {

            return records.map { activities ->

                activities.firstOrNull {
                    it.id == id
                }
            }
        }

        override suspend fun insert(
            activity: ActivityRecord
        ): Long {

            if (failNextInsert) {

                failNextInsert = false

                throw IllegalStateException(
                    "Error de guardado simulado"
                )
            }

            val id = nextId++

            records.value = (
                    records.value + activity.copy(id = id)
                    ).sortedWith(
                    compareByDescending<ActivityRecord> {
                        it.recordedAtMillis
                    }.thenByDescending {
                        it.id
                    }
                )

            return id
        }

        override suspend fun update(
            activity: ActivityRecord
        ) {

            records.value = records.value.map {

                if (it.id == activity.id) {
                    activity
                } else {
                    it
                }
            }
        }

        override suspend fun deleteById(
            id: Long
        ) {

            records.value = records.value.filter {
                it.id != id
            }
        }
    }
}