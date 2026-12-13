package com.amaro.vitatrack.domain.model

import java.io.OutputStream

data class ExportDocument(
    val fileName: String,
    val format: ExportFormat,
    val content: String,
    val totalRecords: Int
) {

    init {
        require(fileName.isNotBlank()) {
            "El nombre del archivo es obligatorio"
        }

        require(fileName.endsWith(".${format.extension}")) {
            "La extensión del archivo no corresponde al formato"
        }

        require(content.isNotBlank()) {
            "El contenido del archivo está vacío"
        }

        require(totalRecords >= 0) {
            "La cantidad de registros no es válida"
        }
    }

    val mimeType: String
        get() = format.mimeType

    val sizeInBytes: Int =
        content.toByteArray(Charsets.UTF_8).size

    fun toByteArray(): ByteArray {
        return content.toByteArray(Charsets.UTF_8)
    }

    fun writeTo(outputStream: OutputStream) {

        outputStream
            .bufferedWriter(Charsets.UTF_8)
            .use { writer ->

                writer.write(content)
                writer.flush()
            }
    }

    override fun toString(): String {

        return "ExportDocument(" +
                "format=${format.name}, " +
                "totalRecords=$totalRecords, " +
                "content=[PROTEGIDO])"
    }
}