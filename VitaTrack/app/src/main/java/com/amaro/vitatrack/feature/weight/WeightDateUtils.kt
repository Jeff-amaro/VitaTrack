package com.amaro.vitatrack.feature.weight

import com.amaro.vitatrack.domain.weight.WeightAnalytics
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.round

private val SpanishLocale =
    Locale.forLanguageTag("es-PE")

object WeightDateUtils {

    fun startOfDay(
        millis: Long
    ): Long {

        val calendar = Calendar.getInstance().apply {

            timeInMillis = millis

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return calendar.timeInMillis
    }

    fun combineDateWithTime(
        dateMillis: Long,
        timeSourceMillis: Long
    ): Long {

        val date = Calendar.getInstance().apply {
            timeInMillis = dateMillis
        }

        val time = Calendar.getInstance().apply {
            timeInMillis = timeSourceMillis
        }

        date.set(
            Calendar.HOUR_OF_DAY,
            time.get(Calendar.HOUR_OF_DAY)
        )

        date.set(
            Calendar.MINUTE,
            time.get(Calendar.MINUTE)
        )

        date.set(
            Calendar.SECOND,
            time.get(Calendar.SECOND)
        )

        date.set(
            Calendar.MILLISECOND,
            time.get(Calendar.MILLISECOND)
        )

        return date.timeInMillis
    }

    fun formatWeight(
        value: Double
    ): String {

        return String.format(
            Locale.US,
            "%.1f",
            WeightAnalytics.roundToTenths(value)
        )
    }

    fun hasSingleDecimal(
        value: Double
    ): Boolean {

        val scaled = value * 10.0

        return abs(scaled - round(scaled)) < 0.0001
    }

    fun formattedDate(
        millis: Long
    ): String {

        val format = SimpleDateFormat(
            "EEEE d 'de' MMMM",
            SpanishLocale
        )

        val text = format.format(Date(millis))

        return text.replaceFirstChar { char ->

            if (char.isLowerCase()) {
                char.titlecase(SpanishLocale)
            } else {
                char.toString()
            }
        }
    }

    fun dateBadge(
        millis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {

        val day = startOfDay(millis)
        val today = startOfDay(nowMillis)
        val yesterday = today - DAY_MILLIS

        return when (day) {

            today -> "HOY"

            yesterday -> "AYER"

            else -> {

                SimpleDateFormat(
                    "d MMM",
                    SpanishLocale
                )
                    .format(Date(day))
                    .replace(".", "")
                    .uppercase(SpanishLocale)
            }
        }
    }

    fun localDayToUtcMillis(
        dayMillis: Long
    ): Long {

        val local = Calendar.getInstance().apply {
            timeInMillis = dayMillis
        }

        val utc = Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {

            clear()

            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
        }

        return utc.timeInMillis
    }

    fun utcMillisToLocalDay(
        utcMillis: Long
    ): Long {

        val utc = Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            timeInMillis = utcMillis
        }

        val local = Calendar.getInstance().apply {

            clear()

            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH)
            )
        }

        return local.timeInMillis
    }

    private const val DAY_MILLIS =
        24L * 60L * 60L * 1000L
}
