package com.amaro.vitatrack.domain.model

enum class MuscleGroup(
    val label: String,
    val bodyRegions: Set<BodyRegion>
) {

    CHEST(
        label = "Pecho",
        bodyRegions = setOf(
            BodyRegion.CHEST,
            BodyRegion.ARMS,
            BodyRegion.SHOULDERS
        )
    ),

    BACK(
        label = "Espalda",
        bodyRegions = setOf(
            BodyRegion.BACK,
            BodyRegion.ARMS
        )
    ),

    LEGS(
        label = "Piernas",
        bodyRegions = setOf(
            BodyRegion.LEGS,
            BodyRegion.HIPS
        )
    ),

    GLUTES(
        label = "Glúteos",
        bodyRegions = setOf(
            BodyRegion.HIPS,
            BodyRegion.LEGS
        )
    ),

    SHOULDERS(
        label = "Hombros",
        bodyRegions = setOf(
            BodyRegion.SHOULDERS,
            BodyRegion.ARMS
        )
    ),

    ARMS(
        label = "Brazos",
        bodyRegions = setOf(
            BodyRegion.ARMS
        )
    ),

    CORE(
        label = "Core",
        bodyRegions = setOf(
            BodyRegion.CORE
        )
    ),

    FULL_BODY(
        label = "Cuerpo completo",
        bodyRegions = setOf(
            BodyRegion.FULL_BODY
        )
    )
}
