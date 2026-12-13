package com.amaro.vitatrack

import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.util.ReminderTimeCalculator
import com.amaro.vitatrack.domain.validation.ReminderValidator
import com.amaro.vitatrack.feature.reminder.ReminderUiState
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderValidationTest {

    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun settings_defaultReminderIsDisabled() {

        val settings = ReminderSettings.default()

        assertFalse(settings.enabled)
        assertEquals(19, settings.hour)
        assertEquals(0, settings.minute)
        assertEquals("19:00", settings.formattedTime)
        assertEquals("Desactivado", settings.statusLabel)
        assertEquals(1140, settings.minutesOfDay)
    }

    @Test
    fun validator_acceptsTimeBoundaries() {

        assertTrue(ReminderValidator.isValid(0, 0))
        assertTrue(ReminderValidator.isValid(23, 59))
        assertTrue(ReminderValidator.isValid(12, 30))

        assertNull(
            ReminderValidator.validateTime(19, 0)
        )
    }

    @Test
    fun validator_rejectsInvalidTimes() {

        assertFalse(ReminderValidator.isValid(-1, 0))
        assertFalse(ReminderValidator.isValid(24, 0))
        assertFalse(ReminderValidator.isValid(12, -1))
        assertFalse(ReminderValidator.isValid(12, 60))

        val result = runCatching {
            ReminderSettings(hour = 24)
        }

        assertTrue(
            result.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun settings_updatesWithoutModifyingOriginal() {

        val original = ReminderSettings.default()

        val updated = original
            .withEnabled(true)
            .withTime(8, 5)

        assertFalse(original.enabled)
        assertEquals("19:00", original.formattedTime)

        assertTrue(updated.enabled)
        assertEquals("08:05", updated.formattedTime)
        assertEquals(485, updated.minutesOfDay)
        assertEquals("Activado", updated.statusLabel)
    }

    @Test
    fun calculator_schedulesTodayWhenTimeIsAhead() {

        val now = dateMillis(
            day = 10,
            hour = 15,
            minute = 0
        )

        val settings = ReminderSettings(
            enabled = true,
            hour = 19,
            minute = 30
        )

        val result =
            ReminderTimeCalculator.nextTriggerMillis(
                settings = settings,
                nowMillis = now,
                timeZone = utc
            )

        assertEquals(
            dateMillis(10, 19, 30),
            result
        )
    }

    @Test
    fun calculator_schedulesTomorrowWhenTimeHasPassed() {

        val settings = ReminderSettings(
            enabled = true,
            hour = 19,
            minute = 0
        )

        val passedTime =
            ReminderTimeCalculator.nextTriggerMillis(
                settings,
                dateMillis(10, 20, 0),
                utc
            )

        val equalTime =
            ReminderTimeCalculator.nextTriggerMillis(
                settings,
                dateMillis(10, 19, 0),
                utc
            )

        assertEquals(
            dateMillis(11, 19, 0),
            passedTime
        )

        assertEquals(
            dateMillis(11, 19, 0),
            equalTime
        )
    }

    @Test
    fun calculator_respectsLocalTimeZone() {

        val lima =
            TimeZone.getTimeZone("America/Lima")

        val settings = ReminderSettings(
            enabled = true,
            hour = 19,
            minute = 0
        )

        val now =
            dateMillis(10, 15, 0)

        val result =
            ReminderTimeCalculator.nextTriggerMillis(
                settings,
                now,
                lima
            )

        assertEquals(
            dateMillis(10, 19, 0, lima),
            result
        )
    }

    @Test
    fun calculator_rejectsExpiredOrPrematureDeliveries() {

        val scheduled =
            dateMillis(10, 19, 0)

        val limit =
            ReminderTimeCalculator
                .MAX_DELIVERY_DELAY_MILLIS

        assertTrue(
            ReminderTimeCalculator
                .isDeliveryAllowed(
                    scheduled,
                    scheduled
                )
        )

        assertTrue(
            ReminderTimeCalculator
                .isDeliveryAllowed(
                    scheduled,
                    scheduled + limit
                )
        )

        assertFalse(
            ReminderTimeCalculator
                .isDeliveryAllowed(
                    scheduled,
                    scheduled + limit + 1
                )
        )

        assertFalse(
            ReminderTimeCalculator
                .isDeliveryAllowed(
                    scheduled,
                    scheduled - 1
                )
        )

        assertFalse(
            ReminderTimeCalculator
                .isDeliveryAllowed(-1L, scheduled)
        )
    }

    @Test
    fun uiState_requiresPermissionBeforeEnabling() {

        val state = ReminderUiState(
            isLoading = false,
            draftEnabled = true,
            notificationStatus =
                ReminderNotificationStatus.PERMISSION_REQUIRED
        )

        assertTrue(state.hasChanges)
        assertTrue(state.canRequestPermission)
        assertFalse(state.canSave)

        val allowed = state.copy(
            notificationStatus =
                ReminderNotificationStatus.AVAILABLE
        )

        assertTrue(allowed.canSave)
        assertFalse(allowed.canRequestPermission)

        val disabled = state.copy(
            settings = ReminderSettings(
                enabled = true
            ),
            draftEnabled = false
        )

        assertTrue(disabled.canSave)
    }

    @Test
    fun uiState_handlesValidationLoadingAndErrors() {

        val loading = ReminderUiState()

        assertTrue(loading.isBusy)
        assertFalse(loading.canEdit)

        val ready = ReminderUiState(
            isLoading = false,
            notificationStatus =
                ReminderNotificationStatus.AVAILABLE
        )

        assertTrue(ready.canEdit)
        assertFalse(ready.canSave)

        val invalid = ready.copy(
            draftHour = 25
        )

        assertNotNull(invalid.timeError)
        assertEquals("--:--", invalid.formattedDraftTime)
        assertFalse(invalid.canSave)

        val saving = ready.copy(
            draftEnabled = true,
            isSaving = true
        )

        assertFalse(saving.canSave)
        assertFalse(saving.canCancelChanges)

        val loadError = ready.copy(
            loadError = "Error simulado"
        )

        assertTrue(loadError.canRetryLoading)
        assertFalse(loadError.canEdit)

        val scheduleError = ready.copy(
            scheduleError = "Error simulado"
        )

        assertTrue(
            scheduleError.canRetryScheduling
        )
    }

    private fun dateMillis(
        day: Int,
        hour: Int,
        minute: Int,
        zone: TimeZone = utc
    ): Long {

        return Calendar.getInstance(zone).apply {

            clear()

            set(
                2026,
                Calendar.DECEMBER,
                day,
                hour,
                minute,
                0
            )

        }.timeInMillis
    }
}