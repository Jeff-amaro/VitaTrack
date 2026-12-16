package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.EquipmentRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.EquipmentRepository
import com.amaro.vitatrack.feature.equipment.EquipmentViewModel
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipmentViewModelTest {

    private val store =
        ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private val realRepository =
        EquipmentRepositoryImpl(
            ExerciseRepositoryImpl()
        )

    private lateinit var viewModel:
            EquipmentViewModel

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
        repository: EquipmentRepository =
            realRepository
    ) {

        onMainThread {

            viewModel =
                ViewModelProvider(
                    owner,
                    EquipmentViewModel.factory(
                        repository
                    )
                )[EquipmentViewModel::class.java]
        }
    }

    @After
    fun tearDown() {

        onMainThread {
            store.clear()
        }
    }

    @Test
    fun viewModel_loadsCatalogAndReferences() {

        createViewModel()

        val state =
            viewModel.uiState.value

        assertTrue(state.isReady)

        assertFalse(state.isLoading)

        assertFalse(state.hasError)

        assertEquals(
            5,
            state.totalMaterials
        )

        assertEquals(
            5,
            state.filteredCount
        )

        assertEquals(
            7,
            state.getRelatedCount(
                ExerciseMaterial.DUMBBELLS
            )
        )

        assertEquals(
            4,
            state.getRelatedCount(
                ExerciseMaterial.BARBELL
            )
        )

        assertEquals(
            1,
            state.getRelatedCount(
                ExerciseMaterial.PULL_UP_BAR
            )
        )

        assertEquals(
            10,
            state.withoutEquipmentCount
        )

        assertFalse(state.isDetailOpen)
    }

    @Test
    fun viewModel_preservesFiltersAfterClosingDetail() {

        createViewModel()

        onMainThread {

            viewModel.onSearchChange(
                "MANCUERNA"
            )

            viewModel.onCategoryChange(
                EquipmentCategory.FREE_WEIGHT
            )
        }

        val filtered =
            viewModel.uiState.value

        assertEquals(
            1,
            filtered.filteredCount
        )

        onMainThread {

            viewModel.openEquipment(
                ExerciseMaterial.DUMBBELLS
            )
        }

        val detail =
            viewModel.uiState.value

        assertTrue(detail.isDetailOpen)

        assertEquals(
            ExerciseMaterial.DUMBBELLS,
            detail.selectedEquipment
        )

        assertEquals(
            7,
            detail.relatedExerciseCount
        )

        onMainThread {

            viewModel.closeDetail()
        }

        val returned =
            viewModel.uiState.value

        assertFalse(
            returned.isDetailOpen
        )

        assertEquals(
            "MANCUERNA",
            returned.searchQuery
        )

        assertEquals(
            EquipmentCategory.FREE_WEIGHT,
            returned.selectedCategory
        )

        assertEquals(
            1,
            returned.filteredCount
        )

        onMainThread {

            viewModel.clearFilters()
        }

        val cleared =
            viewModel.uiState.value

        assertFalse(
            cleared.hasActiveFilters
        )

        assertEquals(
            5,
            cleared.filteredCount
        )
    }

    @Test
    fun viewModel_handlesMaterialWithFewReferences() {

        createViewModel()

        onMainThread {

            viewModel.openEquipment(
                ExerciseMaterial.PULL_UP_BAR
            )
        }

        val state =
            viewModel.uiState.value

        assertTrue(state.isDetailOpen)

        assertEquals(
            "Barra de dominadas",
            state.selectedEquipmentInfo?.title
        )

        assertFalse(
            state.isRelatedExercisesEmpty
        )

        assertTrue(
            state.hasRelatedExercises
        )

        assertEquals(
            1,
            state.relatedExerciseCount
        )

        assertFalse(state.hasError)
    }

    @Test
    fun viewModel_switchesBetweenMaterialAndWithoutEquipment() {

        createViewModel()

        onMainThread {

            viewModel.openEquipment(
                ExerciseMaterial.DUMBBELLS
            )

            viewModel.openWithoutEquipment()
        }

        val withoutEquipment =
            viewModel.uiState.value

        assertNull(
            withoutEquipment.selectedEquipment
        )

        assertTrue(
            withoutEquipment.isWithoutEquipmentOpen
        )

        assertFalse(
            withoutEquipment.isDetailOpen
        )

        assertEquals(
            10,
            withoutEquipment.relatedExerciseCount
        )

        assertTrue(
            withoutEquipment.relatedExercises.all {
                it.material == ExerciseMaterial.NONE &&
                        !it.requiresEquipment
            }
        )

        onMainThread {

            viewModel.openEquipment(
                ExerciseMaterial.BARBELL
            )
        }

        val barbell =
            viewModel.uiState.value

        assertTrue(barbell.isDetailOpen)

        assertFalse(
            barbell.isWithoutEquipmentOpen
        )

        assertEquals(
            4,
            barbell.relatedExerciseCount
        )

        onMainThread {

            viewModel.closeDetail()
        }

        assertFalse(
            viewModel.uiState.value.isDetailOpen
        )

        assertFalse(
            viewModel.uiState.value
                .isWithoutEquipmentOpen
        )
    }

    @Test
    fun viewModel_handlesEmptyCatalogAndInvalidSelection() {

        val emptyRepository =
            object : EquipmentRepository
            by realRepository {

                override fun getAll():
                        List<EquipmentInfo> {

                    return emptyList()
                }

                override fun getExercisesWithoutEquipment():
                        List<Exercise> {

                    return emptyList()
                }
            }

        createViewModel(
            emptyRepository
        )

        val initial =
            viewModel.uiState.value

        assertTrue(initial.isReady)

        assertTrue(initial.isEmpty)

        onMainThread {

            viewModel.openEquipment(
                ExerciseMaterial.DUMBBELLS
            )
        }

        val state =
            viewModel.uiState.value

        assertEquals(
            initial,
            state
        )

        assertNull(
            state.selectedEquipment
        )

        assertFalse(
            state.isDetailOpen
        )

        onMainThread {

            viewModel.openWithoutEquipment()
        }

        assertTrue(
            viewModel.uiState.value
                .isRelatedExercisesEmpty
        )
    }

    @Test
    fun viewModel_recoversFromRepositoryError() {

        val failingRepository =
            object : EquipmentRepository
            by realRepository {

                private var failNextLoad =
                    true

                override fun getAll():
                        List<EquipmentInfo> {

                    if (failNextLoad) {

                        failNextLoad = false

                        error(
                            "Error de carga simulado"
                        )
                    }

                    return realRepository.getAll()
                }
            }

        createViewModel(
            failingRepository
        )

        val error =
            viewModel.uiState.value

        assertTrue(error.hasError)

        assertTrue(error.canRetry)

        assertFalse(error.isLoading)

        onMainThread {

            viewModel.onSearchChange(
                "Mancuerna"
            )

            viewModel.openEquipment(
                ExerciseMaterial.DUMBBELLS
            )
        }

        assertNull(
            viewModel.uiState.value
                .selectedEquipment
        )

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered =
            viewModel.uiState.value

        assertTrue(recovered.isReady)

        assertFalse(recovered.hasError)

        assertEquals(
            5,
            recovered.totalMaterials
        )

        assertEquals(
            "Mancuerna",
            recovered.searchQuery
        )

        assertEquals(
            1,
            recovered.filteredCount
        )
    }
}