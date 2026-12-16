package com.amaro.vitatrack.data.export

import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportSnapshot

object CsvExportGenerator {

    fun generate(
        snapshot: ExportSnapshot
    ): String {

        val includeNotes =
            snapshot.request.includeNotes

        val headers = mutableListOf(
            "categoria",
            "id",
            "titulo",
            "tipo",
            "fecha_registro_ms",
            "duracion_minutos",
            "estado_animo",
            "calidad_descanso",
            "rutina_id",
            "ejercicios",
            "fecha_creacion_ms",
            "fecha_actualizacion_ms",
            "peso_kg"
        )

        if (includeNotes) {
            headers.add("notas")
        }

        return buildString {

            // BOM para facilitar la lectura UTF-8 en Excel.
            append('\uFEFF')

            appendRow(
                headers
            )

            if (
                snapshot.request.isSelected(
                    ExportCategory.ACTIVITIES
                )
            ) {

                snapshot.activities.forEach { activity ->

                    appendRecord(
                        values = listOf(
                            "ACTIVITIES",
                            activity.id,
                            activity.title,
                            activity.type,
                            activity.recordedAtMillis,
                            activity.durationMinutes,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                        ),
                        includeNotes = includeNotes,
                        notes = activity.notes
                    )
                }
            }

            if (
                snapshot.request.isSelected(
                    ExportCategory.SESSIONS
                )
            ) {

                snapshot.sessions.forEach { session ->

                    appendRecord(
                        values = listOf(
                            "SESSIONS",
                            session.id,
                            session.title,
                            null,
                            session.recordedAtMillis,
                            session.durationMinutes,
                            null,
                            null,
                            session.sourceRoutineId,
                            session.exerciseIds.joinToString("|"),
                            null,
                            null,
                            null
                        ),
                        includeNotes = includeNotes,
                        notes = session.notes
                    )
                }
            }

            if (
                snapshot.request.isSelected(
                    ExportCategory.WELLBEING
                )
            ) {

                snapshot.wellbeing.forEach { record ->

                    appendRecord(
                        values = listOf(
                            "WELLBEING",
                            record.id,
                            null,
                            null,
                            record.recordedAtMillis,
                            null,
                            record.mood,
                            record.restQuality,
                            null,
                            null,
                            null,
                            null,
                            null
                        ),
                        includeNotes = includeNotes,
                        notes = record.notes
                    )
                }
            }

            if (
                snapshot.request.isSelected(
                    ExportCategory.WEIGHT
                )
            ) {

                snapshot.weights.forEach { record ->

                    appendRecord(
                        values = listOf(
                            "WEIGHT",
                            record.id,
                            null,
                            null,
                            record.recordedAtMillis,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            record.weightKg
                        ),
                        includeNotes = includeNotes,
                        notes = record.notes
                    )
                }
            }

            if (
                snapshot.request.isSelected(
                    ExportCategory.ROUTINES
                )
            ) {

                snapshot.routines.forEach { routine ->

                    appendRecord(
                        values = listOf(
                            "ROUTINES",
                            routine.id,
                            routine.name,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            routine.exerciseIds.joinToString("|"),
                            routine.createdAtMillis,
                            routine.updatedAtMillis,
                            null
                        ),
                        includeNotes = includeNotes,
                        notes = routine.description
                    )
                }
            }
        }
    }

    private fun StringBuilder.appendRecord(
        values: List<Any?>,
        includeNotes: Boolean,
        notes: String?
    ) {

        val row = if (includeNotes) {
            values + notes
        } else {
            values
        }

        appendRow(row)
    }

    private fun StringBuilder.appendRow(
        values: List<Any?>
    ) {

        append(
            values.joinToString(",") {
                escapeValue(it)
            }
        )

        append("\r\n")
    }

    private fun escapeValue(
        value: Any?
    ): String {

        if (value == null) {
            return ""
        }

        if (value is Number) {
            return value.toString()
        }

        val text = value.toString()

        val safeText =
            protectSpreadsheetText(text)

        val escaped =
            safeText.replace("\"", "\"\"")

        return "\"$escaped\""
    }

    private fun protectSpreadsheetText(
        text: String
    ): String {

        val trimmed = text.trimStart()

        val startsWithFormula =
            trimmed.firstOrNull() in
                    listOf('=', '+', '-', '@')

        val startsWithControl =
            text.firstOrNull() in
                    listOf('\t', '\r', '\n')

        return if (
            startsWithFormula ||
            startsWithControl
        ) {

            "'$text"

        } else {

            text
        }
    }
}