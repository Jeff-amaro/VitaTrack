package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.validation.ActivityValidator
import com.amaro.vitatrack.feature.records.RecordsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordsValidationTest {

    private val activities = listOf(

        ActivityRecord(
            id = 1L,
            title = "Caminata de prueba",
            type = ActivityType.WALKING
        ),

        ActivityRecord(
            id = 2L,
            title = "Movilidad de prueba",
            type = ActivityType.MOBILITY
        ),

        ActivityRecord(
            id = 3L,
            title = "Registro de descanso",
            type = ActivityType.REST
        )
    )

    @Test
    fun validator_rejectsEmptyAndBlankTitle() {

        assertNotNull(
            ActivityValidator.validateTitle("")
        )

        assertNotNull(
            ActivityValidator.validateTitle("   ")
        )

        assertNull(
            ActivityValidator.validateTitle("Caminata")
        )
    }

    @Test
    fun validator_checksTitleLength() {

        assertNull(
            ActivityValidator.validateTitle(
                "A".repeat(80)
            )
        )

        assertNotNull(
            ActivityValidator.validateTitle(
                "A".repeat(81)
            )
        )
    }

    @Test
    fun validator_checksNotesLength() {

        assertNull(
            ActivityValidator.validateNotes("")
        )

        assertNull(
            ActivityValidator.validateNotes(
                "A".repeat(500)
            )
        )

        assertNotNull(
            ActivityValidator.validateNotes(
                "A".repeat(501)
            )
        )
    }

    @Test
    fun state_onlyAllowsSavingValidForm() {

        val state = RecordsUiState(
            isLoading = false
        )

        assertFalse(state.canSave)

        val validState = state.copy(
            title = "Actividad de prueba"
        )

        assertTrue(validState.canSave)

        assertFalse(
            validState.copy(
                notes = "A".repeat(501)
            ).canSave
        )

        assertFalse(
            validState.copy(
                isSaving = true
            ).canSave
        )

        assertFalse(
            validState.copy(
                isDeleting = true
            ).canSave
        )

        assertFalse(
            validState.copy(
                activityToDelete = activities.first()
            ).canSave
        )
    }

    @Test
    fun filters_searchIgnoresCaseAndSpaces() {

        val state = RecordsUiState(
            activities = activities,
            searchQuery = "  CAMINATA  "
        )

        assertEquals(
            1,
            state.filteredActivities.size
        )

        assertEquals(
            1L,
            state.filteredActivities.first().id
        )
    }

    @Test
    fun filters_combinesSearchAndActivityType() {

        val state = RecordsUiState(
            activities = activities,
            searchQuery = "prueba",
            selectedFilter = ActivityType.MOBILITY
        )

        assertTrue(state.hasActiveFilters)

        assertEquals(
            1,
            state.filteredActivities.size
        )

        assertEquals(
            2L,
            state.filteredActivities.first().id
        )

        val noResults = state.copy(
            selectedFilter = ActivityType.REST
        )

        assertTrue(
            noResults.filteredActivities.isEmpty()
        )

        val clearedState = state.copy(
            searchQuery = "",
            selectedFilter = null
        )

        assertFalse(
            clearedState.hasActiveFilters
        )

        assertEquals(
            3,
            clearedState.filteredActivities.size
        )

        assertEquals(
            activities,
            clearedState.activities
        )
    }
}