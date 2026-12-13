package com.amaro.vitatrack.domain.validation

object ReminderValidator {

    const val MIN_HOUR = 0

    const val MAX_HOUR = 23

    const val MIN_MINUTE = 0

    const val MAX_MINUTE = 59

    fun validateHour(
        hour: Int
    ): String? {

        return if (
            hour in MIN_HOUR..MAX_HOUR
        ) {

            null

        } else {

            "La hora debe estar entre 0 y 23"
        }
    }

    fun validateMinute(
        minute: Int
    ): String? {

        return if (
            minute in MIN_MINUTE..MAX_MINUTE
        ) {

            null

        } else {

            "Los minutos deben estar entre 0 y 59"
        }
    }

    fun validateTime(
        hour: Int,
        minute: Int
    ): String? {

        return validateHour(hour)
            ?: validateMinute(minute)
    }

    fun isValid(
        hour: Int,
        minute: Int
    ): Boolean {

        return validateTime(
            hour,
            minute
        ) == null
    }
}