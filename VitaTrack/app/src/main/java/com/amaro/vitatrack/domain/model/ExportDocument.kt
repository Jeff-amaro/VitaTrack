package com.amaro.vitatrack.domain.model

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

    val sizeInBytes: Int
        get() = content.toByteArray(Charsets.UTF_8).size

    fun toByteArray(): ByteArray {
        return content.toByteArray(Charsets.UTF_8)
    }
}