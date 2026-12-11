package com.amaro.vitatrack.domain.model

data class CalendarDate(

    val year: Int,

    val month: Int,

    val day: Int

) : Comparable<CalendarDate> {

    init {

        val calendarMonth = CalendarMonth(
            year = year,
            month = month
        )

        require(
            day in 1..calendarMonth.daysInMonth
        ) {

            "El día no es válido para este mes"
        }
    }

    val calendarMonth: CalendarMonth
        get() = CalendarMonth(
            year = year,
            month = month
        )

    override fun compareTo(
        other: CalendarDate
    ): Int {

        return compareValuesBy(
            this,
            other,
            { it.year },
            { it.month },
            { it.day }
        )
    }
}