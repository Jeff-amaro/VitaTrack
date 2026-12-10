package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.repository.RoutineRepository
import com.amaro.vitatrack.feature.routines.RoutineUiState
import com.amaro.vitatrack.feature.routines.RoutineViewModel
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
class RoutineViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeRoutineRepository

    private lateinit var viewModel:
            RoutineViewModel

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
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository = FakeRoutineRepository()

            repository.failNextLoad =
                failLoading

            viewModel = ViewModelProvider(
                owner,
                RoutineViewModel.factory(
                    routineRepository = repository,
                    exerciseRepository =
                        ExerciseRepositoryImpl()
                )
            )[RoutineViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (RoutineUiState) -> Boolean
    ): RoutineUiState {

        return runBlocking {

            withTimeout(5000L) {

                viewModel.uiState.first {
                    predicate(it)
                }
            }
        }
    }

    private fun prepareForm() {

        awaitState {
            !it.isLoading &&
                    !it.isCatalogLoading
        }

        onMainThread {

            viewModel.startCreating()

            viewModel.onNameChange(
                "Rutina de prueba"
            )

            viewModel.toggleExercise(
                "mobility_001"
            )

            viewModel.toggleExercise(
                "mobility_002"
            )

            viewModel.toggleExercise(
                "mobility_003"
            )
        }
    }

    private fun savePreparedRoutine():
            ExerciseRoutine {

        prepareForm()

        onMainThread {
            viewModel.saveRoutine()
        }

        return awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.routines.size == 1

        }.routines.first()
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_createsAndEditsWithoutDuplicating() {

        createViewModel()

        val original =
            savePreparedRoutine()

        assertEquals(
            3,
            original.exerciseCount
        )

        onMainThread {

            viewModel.startEditing(
                original.id
            )

            viewModel.onNameChange(
                "Rutina modificada"
            )

            viewModel.toggleExercise(
                "mobility_002"
            )

            viewModel.saveRoutine()
        }

        val updatedState = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.routines.size == 1 &&
                    it.routines.first().name ==
                    "Rutina modificada"
        }

        assertEquals(
            original.id,
            updatedState.routines.first().id
        )

        assertEquals(
            listOf(
                "mobility_001",
                "mobility_003"
            ),
            updatedState.routines.first()
                .exerciseIds
        )
    }

    @Test
    fun viewModel_reordersAndRespectsListLimits() {

        createViewModel()

        val original =
            savePreparedRoutine()

        onMainThread {

            viewModel.startEditing(
                original.id
            )

            viewModel.moveExerciseUp(
                "mobility_001"
            )

            viewModel.moveExerciseDown(
                "mobility_003"
            )

            viewModel.moveExerciseUp(
                "unknown_id"
            )
        }

        assertEquals(
            original.exerciseIds,
            viewModel.uiState.value
                .selectedExerciseIds
        )

        onMainThread {

            viewModel.moveExerciseUp(
                "mobility_003"
            )

            viewModel.moveExerciseDown(
                "mobility_001"
            )
        }

        val expected = listOf(
            "mobility_003",
            "mobility_001",
            "mobility_002"
        )

        assertEquals(
            expected,
            viewModel.uiState.value
                .selectedExerciseIds
        )

        assertTrue(
            viewModel.uiState.value.hasDraft
        )

        onMainThread {

            viewModel.saveRoutine()
        }

        val saved = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.routines.firstOrNull()
                        ?.exerciseIds == expected
        }

        assertEquals(
            expected,
            saved.routines.first()
                .exerciseIds
        )

        onMainThread {

            viewModel.startEditing(
                original.id
            )

            viewModel.moveExerciseDown(
                "mobility_003"
            )

            viewModel.cancelForm()
        }

        assertEquals(
            expected,
            viewModel.uiState.value
                .routines.first().exerciseIds
        )
    }

    @Test
    fun viewModel_deletesOnlyAfterConfirmation() {

        createViewModel()

        val routine =
            savePreparedRoutine()

        onMainThread {

            viewModel.requestDelete(
                routine.id
            )
        }

        assertNotNull(
            viewModel.uiState.value
                .routineToDelete
        )

        assertEquals(
            1,
            viewModel.uiState.value
                .totalRoutines
        )

        onMainThread {

            viewModel.cancelDelete()
        }

        assertNull(
            viewModel.uiState.value
                .routineToDelete
        )

        assertEquals(
            1,
            viewModel.uiState.value
                .totalRoutines
        )

        onMainThread {

            viewModel.requestDelete(
                routine.id
            )

            viewModel.confirmDelete()
        }

        val finalState = awaitState {

            !it.isDeleting &&
                    it.routines.isEmpty() &&
                    it.routineToDelete == null
        }

        assertEquals(
            "Rutina eliminada correctamente",
            finalState.successMessage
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
            errorState.canManageRoutines
        )

        onMainThread {
            viewModel.retryLoading()
        }

        val recovered = awaitState {

            !it.isLoading &&
                    it.loadError == null
        }

        assertTrue(
            recovered.canManageRoutines
        )
    }

    @Test
    fun viewModel_preservesDataAfterOperationErrors() {

        createViewModel()

        prepareForm()

        onMainThread {

            repository.failNextInsert = true

            viewModel.saveRoutine()
        }

        val saveError = awaitState {

            !it.isSaving &&
                    it.saveError != null
        }

        assertTrue(saveError.isFormOpen)

        assertEquals(
            "Rutina de prueba",
            saveError.name
        )

        assertEquals(
            3,
            saveError.selectedExerciseCount
        )

        onMainThread {
            viewModel.saveRoutine()
        }

        val saved = awaitState {

            !it.isSaving &&
                    !it.isFormOpen &&
                    it.routines.size == 1
        }

        val routine = saved.routines.first()

        onMainThread {

            repository.failNextDelete = true

            viewModel.requestDelete(
                routine.id
            )

            viewModel.confirmDelete()
        }

        val deleteError = awaitState {

            !it.isDeleting &&
                    it.deleteError != null
        }

        assertNotNull(
            deleteError.routineToDelete
        )

        assertEquals(
            1,
            deleteError.totalRoutines
        )

        onMainThread {
            viewModel.confirmDelete()
        }

        val recovered = awaitState {

            !it.isDeleting &&
                    it.routineToDelete == null &&
                    it.routines.isEmpty()
        }

        assertNull(
            recovered.deleteError
        )
    }

    private class FakeRoutineRepository :
        RoutineRepository {

        private val routines =
            MutableStateFlow<
                    List<ExerciseRoutine>
                    >(emptyList())

        private var nextId = 1L

        var failNextLoad = false

        var failNextInsert = false

        var failNextDelete = false

        override fun observeAll():
                Flow<List<ExerciseRoutine>> = flow {

            if (failNextLoad) {

                failNextLoad = false

                error(
                    "Error de lectura simulado"
                )
            }

            emitAll(routines)
        }

        override fun observeById(
            id: Long
        ): Flow<ExerciseRoutine?> {

            return routines.map { list ->

                list.firstOrNull {
                    it.id == id
                }
            }
        }

        override suspend fun insert(
            routine: ExerciseRoutine
        ): Long {

            if (failNextInsert) {

                failNextInsert = false

                error(
                    "Error de guardado simulado"
                )
            }

            val id = nextId++

            routines.value =
                routines.value +
                        routine.copy(id = id)

            return id
        }

        override suspend fun update(
            routine: ExerciseRoutine
        ) {

            check(
                routines.value.any {
                    it.id == routine.id
                }
            )

            routines.value =
                routines.value.map {

                    if (it.id == routine.id) {

                        routine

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
                routines.value.any {
                    it.id == id
                }
            )

            routines.value =
                routines.value.filterNot {
                    it.id == id
                }
        }
    }
}