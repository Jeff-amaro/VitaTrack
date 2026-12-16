package com.amaro.vitatrack.domain.model

import com.amaro.vitatrack.domain.validation.ReminderValidator
import java.util.Locale

data class ReminderSettings(

    val enabled: Boolean = false,

    val hour: Int = DEFAULT_HOUR,

    val minute: Int = DEFAULT_MINUTE,

    val weightReminderEnabled: Boolean = false

) {

    init {

        require(
            ReminderValidator.isValid(
                hour,
                minute
            )
        ) {

            "La hora del recordatorio no es válida"
        }
    }

    val formattedTime: String
        get() = String.format(
            Locale.ROOT,
            "%02d:%02d",
            hour,
            minute
        )

    val minutesOfDay: Int
        get() = hour * 60 + minute

    val statusLabel: String
        get() = if (enabled) {

            "Activado"

        } else {

            "Desactivado"
        }

    fun withEnabled(
        enabled: Boolean
    ): ReminderSettings {

        return copy(
            enabled = enabled
        )
    }

    fun withTime(
        hour: Int,
        minute: Int
    ): ReminderSettings {

        return copy(
            hour = hour,
            minute = minute
        )
    }

    fun withWeightReminderEnabled(
        enabled: Boolean
    ): ReminderSettings {

        return copy(
            weightReminderEnabled = enabled
        )
    }

    companion object {

        const val DEFAULT_HOUR = 19

        const val DEFAULT_MINUTE = 0

        const val WEIGHT_REMINDER_HOUR = 19

        const val WEIGHT_REMINDER_MINUTE = 0

        fun default(): ReminderSettings {

            return ReminderSettings()
        }
    }
}