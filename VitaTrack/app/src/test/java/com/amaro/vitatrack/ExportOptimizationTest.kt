package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportFormat
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream

class ExportOptimizationTest {

    @Test
    fun document_bufferedWritingPreservesUtf8Content() {

        val content =
            "\uFEFFcategoria,titulo\r\n" +
                    "ACTIVITIES,\"Día de descanso\"\r\n" +
                    "WELLBEING,\"Información personal\"\r\n"

        val document = ExportDocument(
            fileName = "vitatrack_prueba.csv",
            format = ExportFormat.CSV,
            content = content,
            totalRecords = 2
        )

        val output = ByteArrayOutputStream()

        document.writeTo(output)

        val writtenBytes = output.toByteArray()

        assertArrayEquals(
            document.toByteArray(),
            writtenBytes
        )

        assertEquals(
            content,
            writtenBytes.toString(Charsets.UTF_8)
        )

        assertEquals(
            writtenBytes.size,
            document.sizeInBytes
        )
    }

    @Test
    fun document_bufferedWritingSupportsLargeContent() {

        val header = "categoria,id,titulo\r\n"

        val content = buildString {

            append(header)

            repeat(10000) { index ->

                append(
                    "ACTIVITIES,$index,\"Registro ficticio $index\"\r\n"
                )
            }
        }

        val document = ExportDocument(
            fileName = "vitatrack_registros.csv",
            format = ExportFormat.CSV,
            content = content,
            totalRecords = 10000
        )

        val output = ByteArrayOutputStream()

        document.writeTo(output)

        assertEquals(
            10000,
            document.totalRecords
        )

        assertEquals(
            document.sizeInBytes,
            output.size()
        )

        assertArrayEquals(
            document.toByteArray(),
            output.toByteArray()
        )

        assertEquals(
            content,
            output.toString("UTF-8")
        )
    }
}