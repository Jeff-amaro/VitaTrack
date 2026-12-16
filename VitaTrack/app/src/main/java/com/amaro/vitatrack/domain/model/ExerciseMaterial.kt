package com.amaro.vitatrack.domain.model

enum class ExerciseMaterial(
    val label: String
) {

    NONE("Sin equipo"),

    DUMBBELLS("Mancuernas"),

    BARBELL("Barra"),

    BANDS("Bandas"),

    KETTLEBELL("Pesa rusa"),

    PULL_UP_BAR("Barra de dominadas")
}
