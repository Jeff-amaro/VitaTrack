package com.amaro.vitatrack.domain.model

enum class ExportFormat(
    val label: String,
    val extension: String,
    val mimeType: String,
    val description: String
) {

    CSV(
        label = "CSV",
        extension = "csv",
        mimeType = "text/csv",
        description = "Compatible con hojas de cálculo."
    ),

    JSON(
        label = "JSON",
        extension = "json",
        mimeType = "application/json",
        description = "Formato estructurado para consultar los datos."
    );

    fun buildFileName(
        baseName: String
    ): String {

        return "$baseName.$extension"
    }
}