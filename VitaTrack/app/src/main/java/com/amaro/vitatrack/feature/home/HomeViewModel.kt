package com.amaro.vitatrack.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.repository.ActivityRepository
import com.amaro.vitatrack.domain.repository.ProfileRepository
import com.amaro.vitatrack.domain.repository.RoutineRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val activityRepository: ActivityRepository? = null,
    private val sessionRepository: SessionRepository? = null,
    private val wellbeingRepository: WellbeingRepository? = null,
    private val routineRepository: RoutineRepository? = null,
    private val profileRepository: ProfileRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(dateLabel = todayLabel())
    )

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val activities = activityRepository
        val sessions = sessionRepository
        val wellbeing = wellbeingRepository
        val routines = routineRepository
        val profile = profileRepository

        if (
            activities != null &&
            sessions != null &&
            wellbeing != null &&
            routines != null &&
            profile != null
        ) {
            viewModelScope.launch {
                combine(
                    activities.observeAll(),
                    sessions.observeAll(),
                    wellbeing.observeAll(),
                    routines.observeAll(),
                    profile.observeProfile()
                ) { activityList, sessionList, wellbeingList, routineList, localProfile ->
                    HomeSnapshot(
                        activities = activityList,
                        sessions = sessionList,
                        wellbeing = wellbeingList,
                        routines = routineList,
                        profile = localProfile
                    )
                }
                    .catch {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                    .collect { snapshot ->
                        _uiState.value = snapshot.toUiState()
                    }
            }
        }
    }

    companion object {

        fun factory(
            activityRepository: ActivityRepository,
            sessionRepository: SessionRepository,
            wellbeingRepository: WellbeingRepository,
            routineRepository: RoutineRepository,
            profileRepository: ProfileRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    activityRepository = activityRepository,
                    sessionRepository = sessionRepository,
                    wellbeingRepository = wellbeingRepository,
                    routineRepository = routineRepository,
                    profileRepository = profileRepository
                )
            }
        }
    }
}

private data class HomeSnapshot(
    val activities: List<ActivityRecord>,
    val sessions: List<ExerciseSession>,
    val wellbeing: List<WellbeingRecord>,
    val routines: List<ExerciseRoutine>,
    val profile: LocalProfile
) {
    fun toUiState(): HomeUiState {
        val (weekStart, weekEnd) = currentWeekRange()
        val todayStart = startOfDay(System.currentTimeMillis())
        val tomorrowStart = todayStart + DAY_MILLIS

        val activeDays = (0..6).map { offset ->
            val dayStart = weekStart + offset * DAY_MILLIS
            val dayEnd = dayStart + DAY_MILLIS
            activities.any { it.recordedAtMillis in dayStart until dayEnd } ||
                sessions.any { it.recordedAtMillis in dayStart until dayEnd } ||
                wellbeing.any { it.recordedAtMillis in dayStart until dayEnd }
        }

        val weekActivities = activities.count { it.recordedAtMillis in weekStart until weekEnd }
        val weekSessions = sessions.count { it.recordedAtMillis in weekStart until weekEnd }
        val weekWellbeing = wellbeing.count { it.recordedAtMillis in weekStart until weekEnd }
        val routine = routines.firstOrNull()

        return HomeUiState(
            alias = profile.alias,
            dateLabel = todayLabel(),
            routineName = routine?.name,
            routineMeta = routine?.let { selected ->
                val count = selected.exerciseIds.size
                val exercisesText = if (count == 1) "1 ejercicio" else "$count ejercicios"
                exercisesText
            } ?: "Elige una rutina o crea la tuya",
            activeDays = activeDays,
            activeDayCount = activeDays.count { it },
            activityCount = weekActivities,
            sessionCount = weekSessions,
            wellbeingCount = weekWellbeing
        )
    }
}

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

private fun currentWeekRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance()
    calendar.firstDayOfWeek = Calendar.MONDAY
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val offset = (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    calendar.add(Calendar.DAY_OF_MONTH, -offset)
    val start = calendar.timeInMillis
    return start to start + 7 * DAY_MILLIS
}

private fun startOfDay(millis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

internal fun todayLabel(millis: Long = System.currentTimeMillis()): String {
    val locale = Locale("es", "ES")
    val format = SimpleDateFormat("EEEE d 'de' MMMM", locale)
    val text = format.format(Date(millis))
    return text.replaceFirstChar { it.titlecase(locale) }
}
