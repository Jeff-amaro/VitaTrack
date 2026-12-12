package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.validation.ProfileValidator
import com.amaro.vitatrack.feature.profile.ProfileUiState
import org.junit.Assert.*
import org.junit.Test

class ProfileValidationTest {

    @Test
    fun profile_createsDefaultProfile() {

        val profile = LocalProfile.empty()

        assertEquals("", profile.alias)
        assertFalse(profile.hasAlias)
        assertEquals("Perfil local", profile.displayName)
    }

    @Test
    fun profile_normalizesAlias() {

        val profile =
            LocalProfile.fromAlias("  Alex  ")

        assertEquals("Alex", profile.alias)
        assertEquals("Alex", profile.displayName)
        assertTrue(profile.hasAlias)

        assertEquals(
            LocalProfile.empty(),
            LocalProfile.fromAlias("   ")
        )
    }

    @Test
    fun validator_acceptsValidAliases() {

        listOf(
            "",
            "Alex",
            "María",
            "Usuario 01",
            "Álex Pérez",
            "A".repeat(40)
        ).forEach { alias ->

            assertTrue(
                ProfileValidator.isValid(alias)
            )

            assertNull(
                ProfileValidator.validateAlias(alias)
            )
        }
    }

    @Test
    fun validator_rejectsExcessiveLength() {

        val alias = "A".repeat(41)

        assertFalse(
            ProfileValidator.isValid(alias)
        )

        assertEquals(
            "El alias no puede superar los 40 caracteres",
            ProfileValidator.validateAlias(alias)
        )
    }

    @Test
    fun validator_rejectsControlCharacters() {

        listOf(
            "Alex\nPrueba",
            "Alex\tPrueba",
            "Alex\rPrueba",
            "Alex\u0000"
        ).forEach { alias ->

            assertFalse(
                ProfileValidator.isValid(alias)
            )

            assertEquals(
                "El alias contiene caracteres no permitidos",
                ProfileValidator.validateAlias(alias)
            )
        }
    }

    @Test
    fun validator_countsUnicodeCodePoints() {

        val symbol = "\uD83D\uDE00"

        assertTrue(
            ProfileValidator.isValid(
                symbol.repeat(40)
            )
        )

        assertFalse(
            ProfileValidator.isValid(
                symbol.repeat(41)
            )
        )

        val state = ProfileUiState(
            draftAlias = symbol.repeat(5)
        )

        assertEquals(
            5,
            state.aliasCharacterCount
        )
    }

    @Test
    fun profile_rejectsInvalidOrUnnormalizedValues() {

        assertInvalid {
            LocalProfile(alias = " Alex ")
        }

        assertInvalid {
            LocalProfile.fromAlias(
                "A".repeat(41)
            )
        }

        assertInvalid {
            LocalProfile.fromAlias(
                "Alex\n"
            )
        }
    }

    @Test
    fun uiState_validatesEditingAndOperationStates() {

        val state = ProfileUiState(
            profile = LocalProfile.fromAlias("Alex"),
            draftAlias = "Alex",
            isLoading = false
        )

        assertTrue(state.isReady)
        assertTrue(state.canEdit)
        assertTrue(state.canClear)
        assertFalse(state.canSave)

        val editing = state.copy(
            isEditing = true,
            draftAlias = "María"
        )

        assertTrue(editing.hasChanges)
        assertTrue(editing.canSave)
        assertTrue(editing.canCancel)
        assertFalse(editing.canClear)

        val unchanged = editing.copy(
            draftAlias = "  Alex  "
        )

        assertFalse(unchanged.hasChanges)
        assertFalse(unchanged.canSave)

        val invalid = editing.copy(
            draftAlias = "A".repeat(41)
        )

        assertNotNull(invalid.aliasError)
        assertFalse(invalid.canSave)

        val saving = editing.copy(
            isSaving = true
        )

        assertTrue(saving.isBusy)
        assertFalse(saving.canSave)
        assertFalse(saving.canCancel)

        val confirmation = state.copy(
            isClearConfirmationOpen = true
        )

        assertTrue(confirmation.canConfirmClear)
        assertFalse(confirmation.canEdit)

        val error = state.copy(
            loadError = "Error simulado"
        )

        assertFalse(error.isReady)
        assertTrue(error.canRetry)
        assertFalse(error.canEdit)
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