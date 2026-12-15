package com.amaro.vitatrack.core.format

import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

private val SpanishLocale = Locale.forLanguageTag("es-PE")

fun relativeDayLabel(
    millis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    val now = Calendar.getInstance().apply { timeInMillis = nowMillis }

    val diffDays = (startOfDay(now) - startOfDay(target)) / DAY_MILLIS

    return when {
        diffDays == 0L -> "Hoy"
        diffDays == 1L -> "Ayer"
        diffDays in 2L..6L -> weekdayName(target)
        target.get(Calendar.YEAR) == now.get(Calendar.YEAR) -> shortDate(target, includeYear = false)
        else -> shortDate(target, includeYear = true)
    }
}

private fun startOfDay(calendar: Calendar): Long {
    val copy = calendar.clone() as Calendar
    copy.set(Calendar.HOUR_OF_DAY, 0)
    copy.set(Calendar.MINUTE, 0)
    copy.set(Calendar.SECOND, 0)
    copy.set(Calendar.MILLISECOND, 0)
    return copy.timeInMillis
}

private fun weekdayName(calendar: Calendar): String {
    return calendar
        .getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, SpanishLocale)
        .orEmpty()
        .replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(SpanishLocale) else char.toString()
        }
}

private fun shortDate(calendar: Calendar, includeYear: Boolean): String {
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val month = calendar
        .getDisplayName(Calendar.MONTH, Calendar.SHORT, SpanishLocale)
        .orEmpty()
        .trimEnd('.')
        .lowercase(SpanishLocale)
    return if (includeYear) {
        "$day $month ${calendar.get(Calendar.YEAR)}"
    } else {
        "$day $month"
    }
}

fun formattedDateTime(millis: Long): String {
    return DateFormat.getDateTimeInstance(
        DateFormat.MEDIUM,
        DateFormat.SHORT,
        SpanishLocale
    ).format(Date(millis))
}
