package com.amaro.vitatrack.domain.util

import com.amaro.vitatrack.domain.model.ReminderSettings
import java.util.Calendar
import java.util.TimeZone

object ReminderTimeCalculator {

    const val MAX_DELIVERY_DELAY_MILLIS =
        2L * 60 * 60 * 1000

    fun nextTriggerMillis(
        settings: ReminderSettings,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {

        val calendar = Calendar.getInstance(
            timeZone
        ).apply {

            timeInMillis = nowMillis
        }

        applyReminderTime(
            calendar,
            settings
        )

        if (calendar.timeInMillis <= nowMillis) {

            calendar.timeInMillis = nowMillis

            calendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )

            applyReminderTime(
                calendar,
                settings
            )
        }

        return calendar.timeInMillis
    }

    private fun applyReminderTime(
        calendar: Calendar,
        settings: ReminderSettings
    ) {

        calendar.set(
            Calendar.HOUR_OF_DAY,
            settings.hour
        )

        calendar.set(
            Calendar.MINUTE,
            settings.minute
        )

        calendar.set(
            Calendar.SECOND,
            0
        )

        calendar.set(
            Calendar.MILLISECOND,
            0
        )
    }

    fun isDeliveryAllowed(
        scheduledMillis: Long,
        nowMillis: Long
    ): Boolean {

        if (
            scheduledMillis <= 0 ||
            nowMillis < scheduledMillis
        ) {

            return false
        }

        return nowMillis - scheduledMillis <=
                MAX_DELIVERY_DELAY_MILLIS
    }
}