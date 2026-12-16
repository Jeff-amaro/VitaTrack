package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.BodyRegionCatalog
import com.amaro.vitatrack.data.repository.BodyMapRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.feature.bodymap.BodyMapUiState
import org.junit.Assert.*
import org.junit.Test

class BodyMapValidationTest {

    private val exerciseRepository =
        ExerciseRepositoryImpl()

    private val repository =
        BodyMapRepositoryImpl(
            exerciseRepository
        )

    @Test
    fun catalog_containsAllBodyRegions() {

        val regions =
            repository.getAll()

        assertEquals(
            8,
            regions.size
        )

        assertEquals(
            BodyRegion.entries.toSet(),
            regions.map {
                it.region
            }.toSet()
        )

        regions.forEach { info ->

            assertEquals(
                info,
                repository.getByRegion(
                    info.region
                )
            )

            assertTrue(
                info.description.isNotBlank()
            )

            assertTrue(
                info.generalFunction.isNotBlank()
            )
        }
    }

    @Test
    fun catalog_filtersRegionsByView() {

        val front =
            repository.getByView(
                BodyMapView.FRONT
            ).map {
                it.region
            }.toSet()

        val back =
            repository.getByView(
                BodyMapView.BACK
            ).map {
                it.region
            }.toSet()

        assertEquals(
            7,
            front.size
        )

        assertEquals(
            6,
            back.size
        )

        assertTrue(
            BodyRegion.CHEST in front
        )

        assertTrue(
            BodyRegion.CORE in front
        )

        assertFalse(
            BodyRegion.BACK in front
        )

        assertTrue(
            BodyRegion.BACK in back
        )

        assertFalse(
            BodyRegion.CHEST in back
        )

        assertFalse(
            BodyRegion.CORE in back
        )

        assertTrue(
            BodyRegion.FULL_BODY in front
        )

        assertTrue(
            BodyRegion.FULL_BODY in back
        )
    }

    @Test
    fun regionInfo_rejectsInvalidRequiredFields() {

        val info = requireNotNull(
            repository.getByRegion(
                BodyRegion.SHOULDERS
            )
        )

        assertInvalid {

            info.copy(
                description = ""
            )
        }

        assertInvalid {

            info.copy(
                generalFunction = " "
            )
        }

        assertInvalid {

            info.copy(
                availableViews = emptySet()
            )
        }
    }

    @Test
    fun regionInfo_validatesMuscleNames() {

        val info = requireNotNull(
            repository.getByRegion(
                BodyRegion.SHOULDERS
            )
        )

        assertTrue(
            info.hasMuscleInformation
        )

        assertEquals(
            info.muscleNames.size,
            info.muscleCount
        )

        assertInvalid {

            info.copy(
                muscleNames = emptyList()
            )
        }

        assertInvalid {

            info.copy(
                muscleNames = listOf("")
            )
        }

        assertInvalid {

            info.copy(
                muscleNames = listOf(
                    "Deltoides",
                    "Deltoides"
                )
            )
        }
    }

    @Test
    fun fullBody_supportsGeneralInformation() {

        val info = requireNotNull(
            repository.getByRegion(
                BodyRegion.FULL_BODY
            )
        )

        assertFalse(
            info.hasMuscleInformation
        )

        assertEquals(
            0,
            info.muscleCount
        )

        assertTrue(
            info.isVisibleIn(
                BodyMapView.FRONT
            )
        )

        assertTrue(
            info.isVisibleIn(
                BodyMapView.BACK
            )
        )
    }

    @Test
    fun repository_returnsExactRegionRelationships() {

        val exercises =
            exerciseRepository.getAll()

        BodyRegion.entries.forEach { region ->

            val expected =
                exercises.filter {

                    region in it.bodyRegions

                }.map {

                    it.id

                }.toSet()

            val actual =
                repository.getRelatedExercises(
                    region
                )

            assertEquals(
                expected,
                actual.map {
                    it.id
                }.toSet()
            )

            assertEquals(
                actual.map {
                    it.name
                }.sorted(),
                actual.map {
                    it.name
                }
            )
        }

        val fullBodyIds =
            repository.getRelatedExercises(
                BodyRegion.FULL_BODY
            ).map {
                it.id
            }.toSet()

        assertEquals(
            setOf(
                "mountain_climbers"
            ),
            fullBodyIds
        )

        BodyRegion.entries.forEach { region ->

            assertTrue(
                repository.getRelatedExercises(
                    region
                ).isNotEmpty()
            )
        }
    }

    @Test
    fun repository_removesDuplicateExerciseReferences() {

        val exercise = requireNotNull(
            exerciseRepository.getById(
                "pushups"
            )
        )

        val fakeRepository =
            object : ExerciseRepository {

                override fun getAll():
                        List<Exercise> {

                    return listOf(
                        exercise,
                        exercise
                    )
                }

                override fun getById(
                    id: String
                ): Exercise? {

                    return getAll()
                        .firstOrNull {
                            it.id == id
                        }
                }

                override fun getByCategory(
                    category: ExerciseCategory
                ): List<Exercise> {

                    return getAll().filter {

                        it.category == category
                    }
                }
            }

        val bodyMapRepository =
            BodyMapRepositoryImpl(
                fakeRepository
            )

        val related =
            bodyMapRepository.getRelatedExercises(
                BodyRegion.CHEST
            )

        assertEquals(
            1,
            related.size
        )

        assertEquals(
            exercise.id,
            related.first().id
        )
    }

    @Test
    fun uiState_handlesSelectionAndUnavailableData() {

        val loading =
            BodyMapUiState()

        assertFalse(
            loading.isReady
        )

        assertTrue(
            loading.availableRegions.isEmpty()
        )

        val ready = BodyMapUiState(

            regions =
                BodyRegionCatalog.getAll(),

            selectedRegion =
                BodyRegion.SHOULDERS,

            relatedExercises =
                repository.getRelatedExercises(
                    BodyRegion.SHOULDERS
                ),

            isLoading = false
        )

        assertTrue(
            ready.isReady
        )

        assertTrue(
            ready.hasSelectedRegion
        )

        assertTrue(
            ready.hasRelatedExercises
        )

        assertNotNull(
            ready.findRelatedExercise(
                "pushups"
            )
        )

        assertNull(
            ready.findRelatedExercise(
                "unknown"
            )
        )

        val unavailable = ready.copy(
            selectedRegion =
                BodyRegion.BACK
        )

        assertNull(
            unavailable.selectedRegionInfo
        )

        assertNull(
            unavailable.findRelatedExercise(
                "pushups"
            )
        )

        val empty = ready.copy(

            relatedExercises = emptyList()
        )

        assertTrue(
            empty.isRelatedExercisesEmpty
        )

        val error = ready.copy(

            loadError = "Error simulado"
        )

        assertTrue(error.hasError)

        assertTrue(error.canRetry)

        assertFalse(error.isReady)

        assertNull(
            error.selectedRegionInfo
        )
    }

    private fun assertInvalid(
        action: () -> Unit
    ) {

        val result = runCatching {

            action()
        }

        assertTrue(
            result.exceptionOrNull()
                    is IllegalArgumentException
        )
    }
}