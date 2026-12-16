package com.amaro.vitatrack

import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.util.ReminderTimeCalculator
import com.amaro.vitatrack.feature.reminder.ReminderUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class WeeklyReminderTest {

    private val utc =
        TimeZone.getTimeZone("UTC")

    private fun utcMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Long {

        return Calendar.getInstance(utc).apply {

            clear()

            set(year, month, day, hour, minute)
        }.timeInMillis
    }

    private fun calendarOf(
        millis: Long
    ): Calendar {

        return Calendar.getInstance(utc).apply {

            timeInMillis = millis
        }
    }

    @Test
    fun calculator_movesToNextSundayAtSevenPm() {

        val monday =
            utcMillis(
                year = 2026,
                month = Calendar.MAY,
                day = 18,
                hour = 10,
                minute = 0
            )

        val next =
            ReminderTimeCalculator
                .nextWeightReminderMillis(
                    nowMillis = monday,
                    timeZone = utc
                )

        val calendar = calendarOf(next)

        assertEquals(
            Calendar.SUNDAY,
            calendar.get(Calendar.DAY_OF_WEEK)
        )

        assertEquals(
            24,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        assertEquals(
            19,
            calendar.get(Calendar.HOUR_OF_DAY)
        )

        assertEquals(
            0,
            calendar.get(Calendar.MINUTE)
        )
    }

    @Test
    fun calculator_skipsPastSundayWindow() {

        val sundayEvening =
            utcMillis(
                year = 2026,
                month = Calendar.MAY,
                day = 24,
                hour = 20,
                minute = 0
            )

        val next =
            ReminderTimeCalculator
                .nextWeightReminderMillis(
                    nowMillis = sundayEvening,
                    timeZone = utc
                )

        val calendar = calendarOf(next)

        assertEquals(
            31,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        assertEquals(
            19,
            calendar.get(Calendar.HOUR_OF_DAY)
        )
    }

    @Test
    fun calculator_keepsSameSundayBeforeWindow() {

        val sundayAfternoon =
            utcMillis(
                year = 2026,
                month = Calendar.MAY,
                day = 24,
                hour = 18,
                minute = 30
            )

        val next =
            ReminderTimeCalculator
                .nextWeightReminderMillis(
                    nowMillis = sundayAfternoon,
                    timeZone = utc
                )

        val calendar = calendarOf(next)

        assertEquals(
            24,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        assertEquals(
            19,
            calendar.get(Calendar.HOUR_OF_DAY)
        )
    }

    @Test
    fun uiState_requiresPermissionForWeeklyOnly() {

        val blocked = ReminderUiState(
            isLoading = false,
            draftWeightReminderEnabled = true,
            notificationStatus =
                ReminderNotificationStatus
                    .PERMISSION_REQUIRED
        )

        assertTrue(blocked.hasChanges)
        assertFalse(blocked.canSave)

        val allowed = blocked.copy(
            notificationStatus =
                ReminderNotificationStatus.AVAILABLE
        )

        assertTrue(allowed.canSave)

        val saved = allowed.copy(
            settings = ReminderSettings(
                weightReminderEnabled = true
            ),
            draftWeightReminderEnabled = false
        )

        assertTrue(saved.canSave)
    }
}
