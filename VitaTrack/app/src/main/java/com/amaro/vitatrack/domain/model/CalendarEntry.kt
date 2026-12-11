package com.amaro.vitatrack.domain.model

enum class CalendarEntryType(
    val label: String
) {

    ACTIVITY("Actividades"),

    SESSION("Sesiones"),

    WELLBEING("Bienestar")
}

sealed interface CalendarEntry {

    val id: Long

    val recordedAtMillis: Long

    val type: CalendarEntryType

    val title: String

    val key: String
        get() = "${type.name}:$id"

    data class Activity(
        val record: ActivityRecord
    ) : CalendarEntry {

        override val id: Long
            get() = record.id

        override val recordedAtMillis: Long
            get() = record.recordedAtMillis

        override val type: CalendarEntryType
            get() = CalendarEntryType.ACTIVITY

        override val title: String
            get() = record.title
    }

    data class Session(
        val record: ExerciseSession
    ) : CalendarEntry {

        override val id: Long
            get() = record.id

        override val recordedAtMillis: Long
            get() = record.recordedAtMillis

        override val type: CalendarEntryType
            get() = CalendarEntryType.SESSION

        override val title: String
            get() = record.title
    }

    data class Wellbeing(
        val record: WellbeingRecord
    ) : CalendarEntry {

        override val id: Long
            get() = record.id

        override val recordedAtMillis: Long
            get() = record.recordedAtMillis

        override val type: CalendarEntryType
            get() = CalendarEntryType.WELLBEING

        override val title: String
            get() = "Registro personal"
    }
}