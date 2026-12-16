package com.amaro.vitatrack

import com.amaro.vitatrack.data.export.CsvExportGenerator
import com.amaro.vitatrack.data.export.ExportFileGenerator
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.feature.datamanagement.DataManagementUiState
import org.junit.Assert.*
import org.junit.Test

class ExportValidationTest {

    private val timestamp = 1797156000000L

    @Test
    fun request_defaultProtectsPersonalInformation() {

        val request = ExportRequest.default()

        assertEquals(ExportFormat.CSV, request.format)
        assertFalse(request.includeNotes)
        assertTrue(request.categories.isEmpty())
        assertFalse(request.isValid)
        assertNotNull(request.validationError)
    }

    @Test
    fun request_updatesCategoriesAndFormat() {

        val original = ExportRequest.default()

        val selected = original
            .toggleCategory(ExportCategory.ACTIVITIES)
            .withFormat(ExportFormat.JSON)
            .withNotes(true)

        assertTrue(selected.isValid)
        assertEquals(1, selected.selectedCount)
        assertEquals(ExportFormat.JSON, selected.format)
        assertTrue(selected.includeNotes)

        assertTrue(original.categories.isEmpty())
        assertFalse(original.includeNotes)

        val all = selected.selectAll()

        assertEquals(
            ExportCategory.entries.size,
            all.selectedCount
        )
        assertTrue(all.allCategoriesSelected)

        val cleared = all.clearCategories()

        assertFalse(cleared.isValid)
        assertEquals(0, cleared.selectedCount)
    }

    @Test
    fun snapshot_rejectsUnauthorizedNotes() {

        val request = ExportRequest(
            categories = setOf(ExportCategory.ACTIVITIES)
        )

        val result = runCatching {

            ExportSnapshot(
                request = request,
                activities = listOf(
                    createActivity(notes = "Nota privada")
                )
            )
        }

        assertTrue(
            result.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun snapshot_rejectsUnselectedCategories() {

        val request = ExportRequest(
            categories = setOf(ExportCategory.WELLBEING)
        )

        val result = runCatching {

            ExportSnapshot(
                request = request,
                activities = listOf(createActivity())
            )
        }

        assertTrue(
            result.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun inventory_countsOnlySelectedCategories() {

        val inventory = DataInventory(
            activityCount = 3,
            sessionCount = 2,
            wellbeingCount = 4,
            routineCount = 1
        )

        assertEquals(10, inventory.totalRecords)

        val selected = inventory.selectedCounts(
            setOf(
                ExportCategory.ACTIVITIES,
                ExportCategory.ROUTINES
            )
        )

        assertEquals(4, selected.totalRecords)
        assertEquals(3, selected.activityCount)
        assertEquals(1, selected.routineCount)
        assertEquals(0, selected.wellbeingCount)
        assertEquals(0, selected.sessionCount)
    }

    @Test
    fun deletion_requiresExplicitConfirmation() {

        val request = DataDeletionRequest(
            categories = setOf(ExportCategory.ACTIVITIES),
            expectedCounts = DataInventory(
                activityCount = 3
            )
        )

        assertFalse(request.isValid)
        assertEquals(3, request.totalToDelete)

        val confirmed = request.copy(
            confirmed = true
        )

        assertTrue(confirmed.isValid)

        assertFalse(
            confirmed.copy(
                categories = emptySet()
            ).isValid
        )

        assertFalse(
            confirmed.copy(
                expectedCounts = DataInventory()
            ).isValid
        )
    }

    @Test
    fun csv_escapesTextAndProtectsSpreadsheetCells() {

        val snapshot = ExportSnapshot(
            request = ExportRequest(
                categories = setOf(ExportCategory.ACTIVITIES),
                includeNotes = true
            ),
            activities = listOf(
                createActivity(
                    title = "Paseo, \"parque\"",
                    notes = "=1+1"
                )
            )
        )

        val csv = CsvExportGenerator.generate(snapshot)

        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"notas\""))
        assertTrue(csv.contains("\"Paseo, \"\"parque\"\"\""))
        assertTrue(csv.contains("\"'=1+1\""))
        assertTrue(csv.endsWith("\r\n"))
    }

    @Test
    fun documentAndUiState_validateExportAvailability() {

        val request = ExportRequest(
            categories = setOf(ExportCategory.ACTIVITIES)
        )

        val snapshot = ExportSnapshot(
            request = request,
            exportedAtMillis = timestamp,
            activities = listOf(
                createActivity(title = "Actividad de prueba")
            )
        )

        val document =
            ExportFileGenerator().generate(snapshot)

        assertTrue(document.fileName.endsWith(".csv"))
        assertEquals("text/csv", document.mimeType)
        assertEquals(1, document.totalRecords)
        assertEquals(
            document.toByteArray().size,
            document.sizeInBytes
        )

        assertFalse(
            document.content.contains("\"notas\"")
        )

        val ready = DataManagementUiState(
            inventory = DataInventory(activityCount = 1),
            exportRequest = request,
            isLoading = false
        )

        assertTrue(ready.canPrepareExport)

        val pending = ready.copy(
            pendingDocument = document
        )

        assertTrue(pending.canSaveDocument)
        assertFalse(pending.canPrepareExport)
        assertFalse(pending.canEdit)
    }

    private fun createActivity(
        title: String = "Actividad ficticia",
        notes: String? = null
    ): ExportActivity {

        return ExportActivity(
            id = 1L,
            title = title,
            type = "WALKING",
            recordedAtMillis = timestamp,
            durationMinutes = null,
            notes = notes
        )
    }
}