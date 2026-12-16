package com.amaro.vitatrack.domain.model

enum class ExportCategory(
    val label: String,
    val description: String
) {

    ACTIVITIES(
        label = "Actividades",
        description = "Registros personales de actividades guardadas."
    ),

    SESSIONS(
        label = "Sesiones",
        description = "Sesiones registradas y sus ejercicios asociados."
    ),

    WELLBEING(
        label = "Bienestar",
        description = "Registros personales de \u00e1nimo y descanso."
    ),

    WEIGHT(
        label = "Peso",
        description = "Registros personales de peso corporal."
    ),

    ROUTINES(
        label = "Rutinas",
        description = "Rutinas y ejercicios guardados."
    )
}