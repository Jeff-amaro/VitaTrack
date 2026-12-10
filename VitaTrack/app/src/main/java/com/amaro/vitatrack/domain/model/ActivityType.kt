package com.amaro.vitatrack.domain.model

enum class ActivityType(
    val label: String
) {
    STRENGTH("Fuerza"),
    CARDIO("Cardio"),
    MOBILITY("Movilidad"),
    WALKING("Caminata"),
    STRETCHING("Estiramiento"),
    REST("Descanso"),
    OTHER("Otra actividad")
}