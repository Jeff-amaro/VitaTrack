package com.amaro.vitatrack.feature.calendar

import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth

data class CalendarUiState(

    val today: CalendarDate =
        CalendarDateUtils.today(),

    val selectedDate: CalendarDate =
        today,

    val visibleMonth: CalendarMonth =
        selectedDate.calendarMonth,

    val entriesByDate:
    Map<CalendarDate, List<CalendarEntry>> =
        emptyMap(),

    val selectedType: CalendarEntryType? = null,

    val isLoading: Boolean = true,

    val loadError: String? = null

) {

    val monthGrid: List<CalendarDate?>
        get() = CalendarDateUtils.buildMonthGrid(
            visibleMonth
        )

    val canGoPrevious: Boolean
        get() = visibleMonth.previousMonth() != null

    val canGoNext: Boolean
        get() = visibleMonth.nextMonth() != null

    val isCurrentMonth: Boolean
        get() = visibleMonth ==
                today.calendarMonth

    val isTodaySelected: Boolean
        get() = selectedDate == today

    val hasActiveFilter: Boolean
        get() = selectedType != null

    val entriesAvailable: Boolean
        get() = !isLoading &&
                loadError == null

    val selectedDateEntries: List<CalendarEntry>
        get() {

            if (!entriesAvailable) {
                return emptyList()
            }

            return entriesByDate[selectedDate]
                .orEmpty()
        }

    val filteredEntries: List<CalendarEntry>
        get() {

            val type = selectedType

            return if (type == null) {

                selectedDateEntries

            } else {

                selectedDateEntries.filter {
                    it.type == type
                }
            }
        }

    val isSelectedDateEmpty: Boolean
        get() = entriesAvailable &&
                selectedDateEntries.isEmpty()

    val isFilterEmpty: Boolean
        get() = entriesAvailable &&
                hasActiveFilter &&
                selectedDateEntries.isNotEmpty() &&
                filteredEntries.isEmpty()

    fun entriesForDate(
        date: CalendarDate
    ): List<CalendarEntry> {

        if (!entriesAvailable) {
            return emptyList()
        }

        return entriesByDate[date].orEmpty()
    }

    fun typesForDate(
        date: CalendarDate
    ): Set<CalendarEntryType> {

        return entriesForDate(date)
            .map { entry ->
                entry.type
            }
            .toSet()
    }

    fun hasEntries(
        date: CalendarDate
    ): Boolean {

        return entriesForDate(date).isNotEmpty()
    }

    fun isSelected(
        date: CalendarDate
    ): Boolean {

        return selectedDate == date
    }

    fun isToday(
        date: CalendarDate
    ): Boolean {

        return today == date
    }
}