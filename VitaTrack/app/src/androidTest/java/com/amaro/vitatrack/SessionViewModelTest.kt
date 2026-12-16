package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.RoutineExercise
import com.amaro.vitatrack.domain.repository.RoutineRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import com.amaro.vitatrack.feature.sessions.SessionUiState
import com.amaro.vitatrack.feature.sessions.SessionViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeSessionRepository

    private lateinit var viewModel:
            SessionViewModel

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
        initialSessions: List<ExerciseSession> =
            emptyList(),
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository = FakeSessionRepository(
                initialSessions
            )

            repository.failNextLoad =
                failLoading

            viewModel = ViewModelProvider(
                owner,
                SessionViewModel.factory(
                    sessionRepository = repository,
                    routineRepository =
                        FakeRoutineRepository(),
                    exerciseRepository =
                        ExerciseRepositoryImpl()
                )
            )[SessionViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (SessionUiState) -> Boolean
    ): SessionUiState {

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
                    !it.isRoutinesLoading &&
                    !it.isCatalogLoading &&
                    it.loadError == null
        }
    }

    private fun prepareForm() {

        awaitReady()

        onMainThread {

            viewModel.startCreating()

            viewModel.onTitleChange(
                "Sesión de prueba"
            )

            viewModel.toggleExercise(
                "mobility_001"
            )

            viewModel.onNotesChange(
                "Registro temporal"
            )
        }
    }

    private fun savePreparedSession():
            ExerciseSession {

        prepareForm()

        onMainThread {

            viewModel.reviewSession()

            viewModel.saveSession()
        }

        return awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.sessions.size == 1

        }.sessions.first()
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_validatesAndSavesAfterReview() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.startCreating()

            viewModel.reviewSession()
        }

        assertFalse(
            viewModel.uiState.value.isSummaryOpen
        )

        assertNotNull(
            viewModel.uiState.value.saveError
        )

        onMainThread {

            viewModel.onTitleChange(
                "Sesión temporal"
            )

            viewModel.toggleExercise(
                "mobility_001"
            )

            viewModel.onNotesChange(
                "Observación de prueba"
            )

            viewModel.reviewSession()
        }

        val preview =
            viewModel.uiState.value

        assertTrue(preview.isSummaryOpen)

        assertTrue(preview.canSave)

        assertEquals(
            0,
            preview.totalSessions
        )

        onMainThread {

            viewModel.backToForm()
        }

        val form =
            viewModel.uiState.value

        assertFalse(form.isSummaryOpen)

        assertEquals(
            "Observación de prueba",
            form.notes
        )

        assertEquals(
            listOf("mobility_001"),
            form.selectedExerciseIds
        )

        onMainThread {

            viewModel.reviewSession()

            viewModel.saveSession()
        }

        val saved = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.sessions.size == 1
        }

        assertEquals(
            "Sesión temporal",
            saved.sessions.first().title
        )

        assertEquals(
            saved.sessions.first().id,
            saved.lastSavedSessionId
        )

        assertEquals(
            "Sesión registrada correctamente",
            saved.successMessage
        )
    }

    @Test
    fun viewModel_startsFromRoutineWithoutAutoSelection() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.startFromRoutine(1L)
        }

        val initial =
            viewModel.uiState.value

        assertTrue(initial.isFormOpen)

        assertEquals(
            "Rutina temporal",
            initial.title
        )

        assertEquals(
            1L,
            initial.sourceRoutineId
        )

        assertTrue(
            initial.selectedExerciseIds.isEmpty()
        )

        assertFalse(initial.canReview)

        assertEquals(
            listOf(
                "mobility_002",
                "mobility_001"
            ),
            initial.selectableExercises
                .take(2)
                .map { it.id }
        )

        onMainThread {

            viewModel.toggleExercise(
                "mobility_002"
            )

            viewModel.reviewSession()

            viewModel.saveSession()
        }

        val saved = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.sessions.size == 1
        }.sessions.first()

        assertEquals(
            1L,
            saved.sourceRoutineId
        )

        assertEquals(
            listOf("mobility_002"),
            saved.exerciseIds
        )
    }

    @Test
    fun viewModel_editsAndPreservesOriginalMetadata() {

        val original = ExerciseSession(
            id = 1L,
            title = "Registro anterior",
            sourceRoutineId = 99L,
            exerciseIds =
                listOf("legacy_exercise"),
            recordedAtMillis = 1000L,
            notes = "Observación inicial"
        )

        createViewModel(
            initialSessions = listOf(original)
        )

        awaitReady()

        onMainThread {

            viewModel.openHistory()

            viewModel.startEditing(
                original.id
            )
        }

        val editing =
            viewModel.uiState.value

        assertTrue(editing.isEditing)

        assertFalse(editing.hasDraft)

        assertEquals(
            original.sourceRoutineId,
            editing.sourceRoutineId
        )

        onMainThread {

            viewModel.onRoutineChange(1L)

            viewModel.onTitleChange(
                "Cambio descartado"
            )

            viewModel.cancelSession()
        }

        assertEquals(
            original,
            viewModel.uiState.value
                .sessions.first()
        )

        onMainThread {

            viewModel.startEditing(
                original.id
            )

            viewModel.onNotesChange(
                "Observación corregida"
            )

            viewModel.reviewSession()

            viewModel.saveSession()
        }

        val updated = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.sessions.size == 1 &&
                    it.sessions.first().notes ==
                    "Observación corregida"
        }

        assertTrue(
            updated.isHistoryOpen
        )

        assertEquals(
            original.copy(
                notes = "Observación corregida"
            ),
            updated.sessions.first()
        )

        assertEquals(
            "Sesión actualizada correctamente",
            updated.successMessage
        )
    }

    @Test
    fun viewModel_deletesOnlyAfterConfirmation() {

        createViewModel()

        val session =
            savePreparedSession()

        onMainThread {

            viewModel.openHistory()

            viewModel.requestDelete(
                session.id
            )
        }

        assertNotNull(
            viewModel.uiState.value
                .sessionToDelete
        )

        assertEquals(
            1,
            viewModel.uiState.value
                .totalSessions
        )

        onMainThread {

            viewModel.cancelDelete()
        }

        assertNull(
            viewModel.uiState.value
                .sessionToDelete
        )

        assertEquals(
            1,
            viewModel.uiState.value
                .totalSessions
        )

        onMainThread {

            viewModel.requestDelete(
                session.id
            )

            viewModel.confirmDelete()
        }

        val deleted = awaitState {

            !it.isDeleting &&
                    it.sessions.isEmpty() &&
                    it.sessionToDelete == null
        }

        assertEquals(
            "Sesión eliminada correctamente",
            deleted.successMessage
        )
    }

    @Test
    fun viewModel_recoversFromSaveAndDeleteErrors() {

        createViewModel()

        prepareForm()

        onMainThread {

            viewModel.reviewSession()

            repository.failNextInsert = true

            viewModel.saveSession()
        }

        val saveError = awaitState {

            !it.isSaving &&
                    it.saveError != null
        }

        assertTrue(saveError.isFormOpen)

        assertTrue(saveError.isSummaryOpen)

        assertNotNull(
            saveError.pendingSession
        )

        assertTrue(
            saveError.sessions.isEmpty()
        )

        onMainThread {

            viewModel.saveSession()
        }

        val saved = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.sessions.size == 1
        }

        val session =
            saved.sessions.first()

        onMainThread {

            viewModel.openHistory()

            repository.failNextDelete = true

            viewModel.requestDelete(
                session.id
            )

            viewModel.confirmDelete()
        }

        val deleteError = awaitState {

            !it.isDeleting &&
                    it.deleteError != null
        }

        assertNotNull(
            deleteError.sessionToDelete
        )

        assertEquals(
            1,
            deleteError.totalSessions
        )

        onMainThread {

            viewModel.confirmDelete()
        }

        val recovered = awaitState {

            !it.isDeleting &&
                    it.sessionToDelete == null &&
                    it.sessions.isEmpty()
        }

        assertNull(
            recovered.deleteError
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        createViewModel(
            failLoading = true
        )

        val errorState = awaitState {

            !it.isLoading &&
                    it.loadError != null
        }

        assertFalse(
            errorState.canManageSessions
        )

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered = awaitState {

            !it.isLoading &&
                    it.loadError == null
        }

        assertTrue(
            recovered.canManageSessions
        )
    }

    private class FakeSessionRepository(
        initialSessions: List<ExerciseSession>
    ) : SessionRepository {

        private val sessions =
            MutableStateFlow(initialSessions)

        private var nextId =
            (initialSessions.maxOfOrNull {
                it.id
            } ?: 0L) + 1L

        var failNextLoad = false

        var failNextInsert = false

        var failNextDelete = false

        override fun observeAll():
                Flow<List<ExerciseSession>> = flow {

            if (failNextLoad) {

                failNextLoad = false

                error(
                    "Error de lectura simulado"
                )
            }

            emitAll(sessions)
        }

        override fun observeById(
            id: Long
        ): Flow<ExerciseSession?> {

            return sessions.map { list ->

                list.firstOrNull {
                    it.id == id
                }
            }
        }

        override suspend fun insert(
            session: ExerciseSession
        ): Long {

            if (failNextInsert) {

                failNextInsert = false

                error(
                    "Error de guardado simulado"
                )
            }

            val id = nextId++

            sessions.value =
                listOf(session.copy(id = id)) +
                        sessions.value

            return id
        }

        override suspend fun update(
            session: ExerciseSession
        ) {

            check(
                sessions.value.any {
                    it.id == session.id
                }
            )

            sessions.value =
                sessions.value.map {

                    if (it.id == session.id) {

                        session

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

                error(
                    "Error de eliminación simulado"
                )
            }

            check(
                sessions.value.any {
                    it.id == id
                }
            )

            sessions.value =
                sessions.value.filterNot {
                    it.id == id
                }
        }
    }

    private class FakeRoutineRepository :
        RoutineRepository {

        private val routines = listOf(

            ExerciseRoutine(
                id = 1L,
                name = "Rutina temporal",
                exercises = listOf(
                    "mobility_002",
                    "mobility_001"
                ).map { exerciseId ->

                    RoutineExercise(
                        exerciseId = exerciseId
                    )
                },
                createdAtMillis = 1000L,
                updatedAtMillis = 1000L
            )
        )

        override fun observeAll():
                Flow<List<ExerciseRoutine>> {

            return flowOf(routines)
        }

        override fun observeById(
            id: Long
        ): Flow<ExerciseRoutine?> {

            return flowOf(
                routines.firstOrNull {
                    it.id == id
                }
            )
        }

        override suspend fun insert(
            routine: ExerciseRoutine
        ): Long {

            error(
                "Operación no utilizada en estas pruebas"
            )
        }

        override suspend fun update(
            routine: ExerciseRoutine
        ) {

            error(
                "Operación no utilizada en estas pruebas"
            )
        }

        override suspend fun deleteById(
            id: Long
        ) {

            error(
                "Operación no utilizada en estas pruebas"
            )
        }
    }
}