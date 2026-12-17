package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.BodyMapRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.BodyMapRepository
import com.amaro.vitatrack.feature.bodymap.BodyMapViewModel
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BodyMapViewModelTest {

    private val store =
        ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private val realRepository =
        BodyMapRepositoryImpl(
            ExerciseRepositoryImpl()
        )

    private lateinit var viewModel:
            BodyMapViewModel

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

        repository: BodyMapRepository =
            realRepository

    ) {

        onMainThread {

            val factory =
                BodyMapViewModel.factory(
                    repository
                )

            viewModel =
                ViewModelProvider(
                    owner,
                    factory
                )[BodyMapViewModel::class.java]
        }
    }

    @After
    fun tearDown() {

        onMainThread {

            store.clear()
        }
    }

    @Test
    fun viewModel_loadsDefaultRegion() {

        createViewModel()

        val state =
            viewModel.uiState.value

        assertTrue(
            state.isReady
        )

        assertFalse(
            state.isLoading
        )

        assertEquals(
            BodyMapView.FRONT,
            state.selectedView
        )

        assertEquals(
            BodyRegion.SHOULDERS,
            state.selectedRegion
        )

        assertEquals(
            8,
            state.regions.size
        )

        assertEquals(
            7,
            state.availableRegions.size
        )

        assertEquals(
            3,
            state.relatedExercises.size
        )
    }

    @Test
    fun viewModel_updatesSelectedRegionAndReferences() {

        createViewModel()

        onMainThread {

            viewModel.onRegionSelected(
                BodyRegion.CHEST
            )
        }

        val state =
            viewModel.uiState.value

        assertEquals(
            BodyRegion.CHEST,
            state.selectedRegion
        )

        assertEquals(
            "Pecho",
            state.selectedRegionInfo?.title
        )

        assertEquals(
            listOf(
                "pushups",
                "incline_push_up"
            ),
            state.relatedExercises.map {
                it.id
            }
        )

        assertNotNull(
            state.findRelatedExercise(
                "pushups"
            )
        )

        assertNull(
            state.findRelatedExercise(
                "plank"
            )
        )
    }

    @Test
    fun viewModel_preservesOrReplacesRegionWhenViewChanges() {

        createViewModel()

        onMainThread {

            viewModel.onViewChange(
                BodyMapView.BACK
            )
        }

        val backState =
            viewModel.uiState.value

        assertEquals(
            BodyRegion.SHOULDERS,
            backState.selectedRegion
        )

        assertEquals(
            6,
            backState.availableRegions.size
        )

        onMainThread {

            viewModel.onRegionSelected(
                BodyRegion.BACK
            )

            viewModel.onViewChange(
                BodyMapView.FRONT
            )
        }

        val frontState =
            viewModel.uiState.value

        assertEquals(
            BodyMapView.FRONT,
            frontState.selectedView
        )

        assertEquals(
            BodyRegion.FULL_BODY,
            frontState.selectedRegion
        )

        assertEquals(
            2,
            frontState.relatedExercises.size
        )
    }

    @Test
    fun viewModel_ignoresUnavailableRegionsAndResets() {

        createViewModel()

        val initial =
            viewModel.uiState.value

        onMainThread {

            viewModel.onRegionSelected(
                BodyRegion.BACK
            )
        }

        assertEquals(
            initial,
            viewModel.uiState.value
        )

        onMainThread {

            viewModel.showFullBody()
        }

        assertEquals(
            BodyRegion.FULL_BODY,
            viewModel.uiState.value.selectedRegion
        )

        onMainThread {

            viewModel.onViewChange(
                BodyMapView.BACK
            )

            viewModel.resetSelection()
        }

        val reset =
            viewModel.uiState.value

        assertEquals(
            BodyMapView.FRONT,
            reset.selectedView
        )

        assertEquals(
            BodyRegion.SHOULDERS,
            reset.selectedRegion
        )
    }

    @Test
    fun viewModel_handlesEmptyCatalog() {

        val emptyRepository =
            object : BodyMapRepository
            by realRepository {

                override fun getAll():
                        List<BodyRegionInfo> {

                    return emptyList()
                }
            }

        createViewModel(
            emptyRepository
        )

        val state =
            viewModel.uiState.value

        assertTrue(
            state.isReady
        )

        assertTrue(
            state.isEmpty
        )

        assertNull(
            state.selectedRegion
        )

        assertTrue(
            state.relatedExercises.isEmpty()
        )

        assertFalse(
            state.hasError
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        val failingRepository =
            object : BodyMapRepository
            by realRepository {

                private var failNextLoad =
                    true

                override fun getAll():
                        List<BodyRegionInfo> {

                    if (failNextLoad) {

                        failNextLoad = false

                        error(
                            "Error simulado"
                        )
                    }

                    return realRepository.getAll()
                }
            }

        createViewModel(
            failingRepository
        )

        val errorState =
            viewModel.uiState.value

        assertTrue(
            errorState.hasError
        )

        assertTrue(
            errorState.canRetry
        )

        assertFalse(
            errorState.isLoading
        )

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered =
            viewModel.uiState.value

        assertTrue(
            recovered.isReady
        )

        assertFalse(
            recovered.hasError
        )

        assertEquals(
            BodyRegion.SHOULDERS,
            recovered.selectedRegion
        )

        assertEquals(
            8,
            recovered.regions.size
        )
    }
}