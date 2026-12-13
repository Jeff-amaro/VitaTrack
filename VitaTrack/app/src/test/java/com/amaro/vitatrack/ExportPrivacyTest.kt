package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportFormat
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream

class ExportPrivacyTest {

    @Test
    fun document_toStringDoesNotExposePersonalContent() {

        val privateContent =
            "Información personal ficticia"

        val document = ExportDocument(
            fileName = "registro_personal.csv",
            format = ExportFormat.CSV,
            content = privateContent,
            totalRecords = 1
        )

        val description = document.toString()

        assertFalse(
            description.contains(privateContent)
        )

        assertFalse(
            description.contains(document.fileName)
        )

        assertTrue(
            description.contains("[PROTEGIDO]")
        )

        assertTrue(
            description.contains("format=CSV")
        )
    }

    @Test
    fun document_privacyProtectionPreservesExportContent() {

        val content =
            "{\"notes\":\"Registro ficticio\"}"

        val document = ExportDocument(
            fileName = "vitatrack_prueba.json",
            format = ExportFormat.JSON,
            content = content,
            totalRecords = 1
        )

        val output = ByteArrayOutputStream()

        document.writeTo(output)

        assertEquals(
            content,
            output.toString("UTF-8")
        )

        assertEquals(
            content,
            document.content
        )

        assertFalse(
            document.toString()
                .contains("Registro ficticio")
        )
    }
}