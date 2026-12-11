package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.validation.WellbeingValidator
import com.amaro.vitatrack.feature.wellbeing.WellbeingUiState
import org.junit.Assert.*
import org.junit.Test

class WellbeingValidationTest {

    @Test
    fun validator_checksOptionalContent() {

        assertNotNull(
            WellbeingValidator.validateContent(
                null, null, ""
            )
        )

        assertNotNull(
            WellbeingValidator.validateContent(
                null, null, "   "
            )
        )

        assertNull(
            WellbeingValidator.validateContent(
                MoodType.CALM, null, ""
            )
        )

        assertNull(
            WellbeingValidator.validateContent(
                null, RestQuality.RESTED, ""
            )
        )

        assertNull(
            WellbeingValidator.validateContent(
                null, null, "Observación temporal"
            )
        )
    }

    @Test
    fun validator_checksNotesLength() {

        assertNull(
            WellbeingValidator.validateNotes("")
        )

        assertNull(
            WellbeingValidator.validateNotes(
                "a".repeat(500)
            )
        )

        assertNotNull(
            WellbeingValidator.validateNotes(
                "a".repeat(501)
            )
        )
    }

    @Test
    fun validator_checksDate() {

        assertNotNull(
            WellbeingValidator.validateDate(-1L)
        )

        assertNotNull(
            WellbeingValidator.validateDate(0L)
        )

        assertNull(
            WellbeingValidator.validateDate(1000L)
        )

        assertTrue(
            WellbeingValidator.isValid(
                mood = MoodType.CALM,
                restQuality = null,
                notes = "",
                recordedAtMillis = 1000L
            )
        )
    }

    @Test
    fun model_rejectsInvalidRecords() {

        val valid = WellbeingRecord(
            mood = MoodType.CALM,
            recordedAtMillis = 1000L
        )

        val invalidCases = listOf<() -> Unit>(
            {
                valid.copy(id = -1L)
            },
            {
                valid.copy(recordedAtMillis = 0L)
            },
            {
                valid.copy(mood = null)
            },
            {
                valid.copy(notes = "a".repeat(501))
            }
        )

        invalidCases.forEach { invalidCase ->

            try {

                invalidCase()

                fail(
                    "El modelo debió rechazar los datos inválidos"
                )

            } catch (_: IllegalArgumentException) {

                // Resultado esperado.
            }
        }

        assertTrue(valid.hasMood)

        assertFalse(valid.hasRestQuality)

        assertFalse(valid.hasNotes)
    }

    @Test
    fun mapper_preservesFieldsAndOptionalValues() {

        val records = listOf(

            WellbeingRecord(
                id = 1L,
                mood = MoodType.CALM,
                restQuality = RestQuality.RESTED,
                notes = "Observación temporal",
                recordedAtMillis = 1000L
            ),

            WellbeingRecord(
                id = 2L,
                notes = "Registro de prueba",
                recordedAtMillis = 2000L
            )
        )

        records.forEach { record ->

            val entity = record.toEntity()

            assertEquals(record.id, entity.id)

            assertEquals(
                record.mood?.name,
                entity.mood
            )

            assertEquals(
                record.restQuality?.name,
                entity.restQuality
            )

            assertEquals(
                record,
                entity.toDomain()
            )
        }

        val optionalEntity =
            records.last().toEntity()

        assertNull(optionalEntity.mood)

        assertNull(optionalEntity.restQuality)
    }

    @Test
    fun mapper_rejectsUnknownEnumValues() {

        val invalidMood = WellbeingEntity(
            mood = "UNKNOWN_MOOD",
            notes = "Registro temporal",
            recordedAtMillis = 1000L
        )

        val invalidRest = WellbeingEntity(
            restQuality = "UNKNOWN_REST",
            notes = "Registro temporal",
            recordedAtMillis = 1000L
        )

        listOf(
            invalidMood,
            invalidRest
        ).forEach { entity ->

            val result = runCatching {
                entity.toDomain()
            }

            assertTrue(
                result.exceptionOrNull()
                        is IllegalStateException
            )
        }
    }

    @Test
    fun state_validatesCreationAndEditing() {

        val initial = WellbeingUiState(
            isLoading = false,
            isFormOpen = true,
            recordedAtMillis = 1000L
        )

        assertFalse(initial.canSave)

        val valid = initial.copy(
            mood = MoodType.CALM
        )

        assertTrue(valid.canSave)

        assertTrue(valid.hasDraft)

        assertFalse(
            valid.copy(
                notes = "a".repeat(501)
            ).canSave
        )

        assertFalse(
            valid.copy(
                isSaving = true
            ).canSave
        )

        val original = WellbeingRecord(
            id = 1L,
            mood = MoodType.CALM,
            recordedAtMillis = 1000L
        )

        val editing = valid.copy(
            editingRecord = original
        )

        assertTrue(editing.isEditing)

        assertFalse(editing.hasDraft)

        assertFalse(editing.canSave)

        val changed = editing.copy(
            notes = "Observación corregida"
        )

        assertTrue(changed.hasDraft)

        assertTrue(changed.canSave)

        assertFalse(
            changed.copy(
                isDeleting = true
            ).canSave
        )
    }
}