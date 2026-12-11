package com.amaro.vitatrack.domain.calendar

import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarMonth
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.TimeZone

object CalendarDateUtils {

    private fun createCalendar(
        timeZone: TimeZone
    ): GregorianCalendar {

        return GregorianCalendar(
            timeZone
        ).apply {

            gregorianChange =
                Date(Long.MIN_VALUE)

            isLenient = false
        }
    }

    fun dateOf(
        timestamp: Long,
        timeZone: TimeZone =
            TimeZone.getDefault()
    ): CalendarDate {

        val calendar = createCalendar(
            timeZone
        ).apply {

            timeInMillis = timestamp
        }

        require(
            calendar.get(Calendar.ERA) ==
                    GregorianCalendar.AD
        ) {

            "La fecha no pertenece al rango compatible"
        }

        return CalendarDate(

            year = calendar.get(
                Calendar.YEAR
            ),

            month = calendar.get(
                Calendar.MONTH
            ) + 1,

            day = calendar.get(
                Calendar.DAY_OF_MONTH
            )
        )
    }

    fun today(
        timeZone: TimeZone =
            TimeZone.getDefault()
    ): CalendarDate {

        return dateOf(
            timestamp =
                System.currentTimeMillis(),
            timeZone = timeZone
        )
    }

    fun currentMonth(
        timeZone: TimeZone =
            TimeZone.getDefault()
    ): CalendarMonth {

        return today(
            timeZone
        ).calendarMonth
    }

    fun firstDayOffset(
        month: CalendarMonth
    ): Int {

        val calendar = createCalendar(
            TimeZone.getTimeZone("UTC")
        ).apply {

            clear()

            set(
                month.year,
                month.month - 1,
                1
            )
        }

        val dayOfWeek = calendar.get(
            Calendar.DAY_OF_WEEK
        )

        return (dayOfWeek + 5) % 7
    }

    fun buildMonthGrid(
        month: CalendarMonth
    ): List<CalendarDate?> {

        val offset = firstDayOffset(
            month
        )

        return List(42) { index ->

            val day = index - offset + 1

            if (day in 1..month.daysInMonth) {

                CalendarDate(
                    year = month.year,
                    month = month.month,
                    day = day
                )

            } else {

                null
            }
        }
    }
}