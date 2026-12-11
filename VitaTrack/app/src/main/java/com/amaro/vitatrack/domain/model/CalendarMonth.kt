package com.amaro.vitatrack.domain.model

data class CalendarMonth(

    val year: Int,

    val month: Int

) {

    init {

        require(year in 1..9999) {
            "El año no es válido"
        }

        require(month in 1..12) {
            "El mes no es válido"
        }
    }

    val isLeapYear: Boolean
        get() = year % 400 == 0 ||
                (
                        year % 4 == 0 &&
                                year % 100 != 0
                        )

    val daysInMonth: Int
        get() = when (month) {

            2 -> if (isLeapYear) 29 else 28

            4, 6, 9, 11 -> 30

            else -> 31
        }

    fun previousMonth(): CalendarMonth? {

        return when {

            year == 1 && month == 1 -> null

            month == 1 -> CalendarMonth(
                year = year - 1,
                month = 12
            )

            else -> CalendarMonth(
                year = year,
                month = month - 1
            )
        }
    }

    fun nextMonth(): CalendarMonth? {

        return when {

            year == 9999 && month == 12 -> null

            month == 12 -> CalendarMonth(
                year = year + 1,
                month = 1
            )

            else -> CalendarMonth(
                year = year,
                month = month + 1
            )
        }
    }

    fun contains(date: CalendarDate): Boolean {

        return year == date.year &&
                month == date.month
    }
}