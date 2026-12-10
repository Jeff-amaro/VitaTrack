package com.amaro.vitatrack.domain.model

enum class MoodType(
    val label: String
) {

    HAPPY("Alegre"),

    CALM("En calma"),

    NEUTRAL("Neutral"),

    SAD("Triste"),

    WORRIED("Preocupado"),

    OTHER("Otro")
}