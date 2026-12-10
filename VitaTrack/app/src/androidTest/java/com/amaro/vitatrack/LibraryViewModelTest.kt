package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.FavoriteExerciseRepository
import com.amaro.vitatrack.feature.library.LibraryEquipmentFilter
import com.amaro.vitatrack.feature.library.LibraryUiState
import com.amaro.vitatrack.feature.library.LibraryViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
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
class LibraryViewModelTest {

    private val store = ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private lateinit var viewModel:
            LibraryViewModel

    private lateinit var favoritesRepository:
            FakeFavoritesRepository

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
        failCatalog: Boolean = false,
        failFavorites: Boolean = false
    ) {

        onMainThread {

            val repository =
                FakeExerciseRepository()

            repository.failNextLoad =
                failCatalog

            favoritesRepository =
                FakeFavoritesRepository()

            favoritesRepository.failNextRead =
                failFavorites

            viewModel = ViewModelProvider(
                owner,
                LibraryViewModel.factory(
                    repository = repository,
                    favoritesRepository =
                        favoritesRepository
                )
            )[LibraryViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (LibraryUiState) -> Boolean
    ): LibraryUiState {

        return runBlocking {

            withTimeout(5000L) {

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
    fun viewModel_addsRemovesAndFiltersFavorites() {

        createViewModel()

        awaitState {

            !it.isLoading &&
                    !it.favoritesLoading
        }

        onMainThread {

            viewModel.toggleFavorite(
                "strength_001"
            )
        }

        awaitState {

            !it.isUpdatingFavorite &&
                    it.isFavorite("strength_001")
        }

        onMainThread {

            viewModel.toggleFavorite(
                "mobility_001"
            )
        }

        awaitState {

            !it.isUpdatingFavorite &&
                    it.favoriteCount == 2
        }

        onMainThread {

            viewModel.onFavoritesFilterChange(
                true
            )

            viewModel.onCategoryChange(
                ExerciseCategory.MOBILITY
            )

            viewModel.onEquipmentChange(
                LibraryEquipmentFilter.NONE
            )

            viewModel.onSearchChange(
                "hombros"
            )
        }

        val filteredState =
            viewModel.uiState.value

        assertEquals(
            1,
            filteredState.filteredCount
        )

        assertEquals(
            "mobility_001",
            filteredState.filteredExercises.first().id
        )

        onMainThread {

            viewModel.clearFilters()
        }

        val clearedState =
            viewModel.uiState.value

        assertFalse(
            clearedState.hasActiveFilters
        )

        assertEquals(
            15,
            clearedState.filteredCount
        )

        assertEquals(
            2,
            clearedState.favoriteCount
        )

        onMainThread {

            viewModel.toggleFavorite(
                "strength_001"
            )
        }

        val finalState = awaitState {

            !it.isUpdatingFavorite &&
                    it.favoriteCount == 1
        }

        assertFalse(
            finalState.isFavorite(
                "strength_001"
            )
        )

        assertTrue(
            finalState.isFavorite(
                "mobility_001"
            )
        )

        onMainThread {

            viewModel.toggleFavorite(
                "unknown_id"
            )
        }

        assertEquals(
            1,
            viewModel.uiState.value.favoriteCount
        )
    }

    @Test
    fun viewModel_recoversFromCatalogError() {

        createViewModel(
            failCatalog = true
        )

        val errorState = awaitState {

            !it.isLoading &&
                    it.error != null
        }

        assertNotNull(errorState.error)

        onMainThread {

            viewModel.retryLoading()
        }

        val recoveredState = awaitState {

            !it.isLoading &&
                    it.error == null &&
                    it.totalExercises == 15
        }

        assertEquals(
            15,
            recoveredState.totalExercises
        )
    }

    @Test
    fun viewModel_recoversFromFavoritesReadError() {

        createViewModel(
            failFavorites = true
        )

        val errorState = awaitState {

            !it.favoritesLoading &&
                    it.favoritesReadError != null
        }

        assertFalse(
            errorState.canUpdateFavorites
        )

        onMainThread {

            viewModel.retryFavorites()
        }

        val recoveredState = awaitState {

            !it.favoritesLoading &&
                    it.favoritesReadError == null
        }

        assertTrue(
            recoveredState.canUpdateFavorites
        )
    }

    @Test
    fun viewModel_recoversFromFavoriteSaveError() {

        createViewModel()

        awaitState {

            !it.isLoading &&
                    !it.favoritesLoading
        }

        onMainThread {

            favoritesRepository.failNextWrite =
                true

            viewModel.toggleFavorite(
                "cardio_001"
            )
        }

        val errorState = awaitState {

            !it.isUpdatingFavorite &&
                    it.favoriteSaveError != null
        }

        assertFalse(
            errorState.isFavorite("cardio_001")
        )

        assertTrue(
            errorState.canUpdateFavorites
        )

        onMainThread {

            viewModel.toggleFavorite(
                "cardio_001"
            )
        }

        val recoveredState = awaitState {

            !it.isUpdatingFavorite &&
                    it.isFavorite("cardio_001")
        }

        assertNull(
            recoveredState.favoriteSaveError
        )

        assertEquals(
            1,
            recoveredState.favoriteCount
        )
    }

    private class FakeExerciseRepository :
        ExerciseRepository by ExerciseRepositoryImpl() {

        var failNextLoad = false

        override fun getAll(): List<Exercise> {

            if (failNextLoad) {

                failNextLoad = false

                throw IllegalStateException(
                    "Error de catalogo simulado"
                )
            }

            return ExerciseRepositoryImpl()
                .getAll()
        }
    }

    private class FakeFavoritesRepository :
        FavoriteExerciseRepository {

        private val favorites =
            MutableStateFlow<Set<String>>(
                emptySet()
            )

        var failNextRead = false

        var failNextWrite = false

        override fun observeFavorites():
                Flow<Set<String>> = flow {

            if (failNextRead) {

                failNextRead = false

                throw IllegalStateException(
                    "Error de lectura simulado"
                )
            }

            emitAll(favorites)
        }

        override suspend fun toggleFavorite(
            exerciseId: String
        ): Set<String> {

            if (failNextWrite) {

                failNextWrite = false

                throw IllegalStateException(
                    "Error de escritura simulado"
                )
            }

            val updated =
                favorites.value.toMutableSet()

            if (exerciseId in updated) {

                updated.remove(exerciseId)

            } else {

                updated.add(exerciseId)
            }

            favorites.value =
                updated.toSet()

            return favorites.value
        }
    }
}