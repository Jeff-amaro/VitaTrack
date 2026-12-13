package com.amaro.vitatrack.data.export

import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportFormat
import com.amaro.vitatrack.domain.model.ExportSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportFileGenerator {

    fun generate(
        snapshot: ExportSnapshot
    ): ExportDocument {

        require(snapshot.request.isValid) {
            "La configuración de exportación no es válida"
        }

        val format =
            snapshot.request.format

        val content = when (format) {

            ExportFormat.CSV ->
                CsvExportGenerator.generate(
                    snapshot
                )

            ExportFormat.JSON ->
                JsonExportGenerator.generate(
                    snapshot
                )
        }

        val fileName =
            buildFileName(snapshot)

        return ExportDocument(

            fileName = fileName,

            format = format,

            content = content,

            totalRecords =
                snapshot.totalRecords
        )
    }

    private fun buildFileName(
        snapshot: ExportSnapshot
    ): String {

        val dateFormatter =
            SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.ROOT
            )

        val date =
            dateFormatter.format(
                Date(snapshot.exportedAtMillis)
            )

        val baseName =
            "vitatrack_registros_$date"

        return snapshot.request.format
            .buildFileName(baseName)
    }
}