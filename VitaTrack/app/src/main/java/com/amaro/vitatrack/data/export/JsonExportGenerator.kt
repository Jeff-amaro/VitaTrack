package com.amaro.vitatrack.data.export

import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportSnapshot
import org.json.JSONArray
import org.json.JSONObject

object JsonExportGenerator {

    const val SCHEMA_VERSION = 1

    fun generate(
        snapshot: ExportSnapshot
    ): String {

        val includeNotes =
            snapshot.request.includeNotes

        val categories = JSONArray()

        ExportCategory.entries
            .filter {
                snapshot.request.isSelected(it)
            }
            .forEach {
                categories.put(it.name)
            }

        val metadata = JSONObject().apply {

            put("application", "VitaTrack")

            put("schemaVersion", SCHEMA_VERSION)

            put(
                "exportedAtMillis",
                snapshot.exportedAtMillis
            )

            put(
                "totalRecords",
                snapshot.totalRecords
            )

            put(
                "includeNotes",
                includeNotes
            )

            put(
                "categories",
                categories
            )
        }

        val records = JSONObject()

        if (
            snapshot.request.isSelected(
                ExportCategory.ACTIVITIES
            )
        ) {

            val activities = JSONArray()

            snapshot.activities.forEach { activity ->

                activities.put(
                    JSONObject().apply {

                        put("id", activity.id)

                        put("title", activity.title)

                        put("type", activity.type)

                        put(
                            "recordedAtMillis",
                            activity.recordedAtMillis
                        )

                        put(
                            "durationMinutes",
                            activity.durationMinutes
                                ?: JSONObject.NULL
                        )

                        if (includeNotes) {

                            put(
                                "notes",
                                activity.notes
                                    ?: JSONObject.NULL
                            )
                        }
                    }
                )
            }

            records.put(
                "activities",
                activities
            )
        }

        if (
            snapshot.request.isSelected(
                ExportCategory.SESSIONS
            )
        ) {

            val sessions = JSONArray()

            snapshot.sessions.forEach { session ->

                sessions.put(
                    JSONObject().apply {

                        put("id", session.id)

                        put("title", session.title)

                        put(
                            "sourceRoutineId",
                            session.sourceRoutineId
                                ?: JSONObject.NULL
                        )

                        put(
                            "exerciseIds",
                            toJsonArray(
                                session.exerciseIds
                            )
                        )

                        put(
                            "recordedAtMillis",
                            session.recordedAtMillis
                        )

                        put(
                            "durationMinutes",
                            session.durationMinutes
                                ?: JSONObject.NULL
                        )

                        if (includeNotes) {

                            put(
                                "notes",
                                session.notes
                                    ?: JSONObject.NULL
                            )
                        }
                    }
                )
            }

            records.put(
                "sessions",
                sessions
            )
        }

        if (
            snapshot.request.isSelected(
                ExportCategory.WELLBEING
            )
        ) {

            val wellbeing = JSONArray()

            snapshot.wellbeing.forEach { record ->

                wellbeing.put(
                    JSONObject().apply {

                        put("id", record.id)

                        put(
                            "mood",
                            record.mood
                                ?: JSONObject.NULL
                        )

                        put(
                            "restQuality",
                            record.restQuality
                                ?: JSONObject.NULL
                        )

                        put(
                            "recordedAtMillis",
                            record.recordedAtMillis
                        )

                        if (includeNotes) {

                            put(
                                "notes",
                                record.notes
                                    ?: JSONObject.NULL
                            )
                        }
                    }
                )
            }

            records.put(
                "wellbeing",
                wellbeing
            )
        }

        if (
            snapshot.request.isSelected(
                ExportCategory.WEIGHT
            )
        ) {

            val weights = JSONArray()

            snapshot.weights.forEach { record ->

                weights.put(
                    JSONObject().apply {

                        put("id", record.id)

                        put(
                            "weightKg",
                            record.weightKg
                        )

                        put(
                            "recordedAtMillis",
                            record.recordedAtMillis
                        )

                        if (includeNotes) {

                            put(
                                "notes",
                                record.notes
                                    ?: JSONObject.NULL
                            )
                        }
                    }
                )
            }

            records.put(
                "weights",
                weights
            )
        }

        if (
            snapshot.request.isSelected(
                ExportCategory.ROUTINES
            )
        ) {

            val routines = JSONArray()

            snapshot.routines.forEach { routine ->

                routines.put(
                    JSONObject().apply {

                        put("id", routine.id)

                        put("name", routine.name)

                        put(
                            "exerciseIds",
                            toJsonArray(
                                routine.exerciseIds
                            )
                        )

                        put(
                            "createdAtMillis",
                            routine.createdAtMillis
                        )

                        put(
                            "updatedAtMillis",
                            routine.updatedAtMillis
                        )

                        if (includeNotes) {

                            put(
                                "description",
                                routine.description
                                    ?: JSONObject.NULL
                            )
                        }
                    }
                )
            }

            records.put(
                "routines",
                routines
            )
        }

        return JSONObject().apply {

            put("metadata", metadata)

            put("records", records)

        }.toString(2)
    }

    private fun toJsonArray(
        values: List<String>
    ): JSONArray {

        return JSONArray().apply {

            values.forEach {
                put(it)
            }
        }
    }
}