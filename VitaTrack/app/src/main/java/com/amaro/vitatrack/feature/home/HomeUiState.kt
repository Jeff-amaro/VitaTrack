package com.amaro.vitatrack.feature.home

data class HomeUiState(
    val title: String = "VitaTrack",
    val subtitle: String = "Tu bienestar, a tu ritmo",
    val isLoading: Boolean = false,
    val alias: String = "",
    val dateLabel: String = "",
    val routineName: String? = null,
    val routineMeta: String = "",
    val activeDays: List<Boolean> = List(7) { false },
    val activeDayCount: Int = 0,
    val activityCount: Int = 0,
    val sessionCount: Int = 0,
    val wellbeingCount: Int = 0
) {
    val greeting: String
        get() = if (alias.isBlank()) "Hola" else "Hola, $alias"

    val avatarInitial: String
        get() = alias.trim().firstOrNull()?.uppercase() ?: "V"
}
