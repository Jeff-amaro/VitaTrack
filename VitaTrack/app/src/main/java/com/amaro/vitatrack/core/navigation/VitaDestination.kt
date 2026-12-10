package com.amaro.vitatrack.core.navigation

enum class VitaDestination(
    val route: String,
    val label: String
) {
    HOME("home", "Inicio"),
    TRAINING("training", "Entrenar"),
    RECORDS("records", "Registro"),
    ANALYTICS("analytics", "Análisis"),
    PROFILE("profile", "Perfil")
}