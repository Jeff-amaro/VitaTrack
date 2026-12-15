package com.amaro.vitatrack.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class VitaColors(
    val background: Color,
    val card: Color,
    val line: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val blue: Color,
    val onBlue: Color,
    val blueSoft: Color,
    val grana: Color,
    val onGrana: Color,
    val granaSoft: Color,
    val buttonPrimary: Color,
    val onButtonPrimary: Color,
    val gold: Color,
    val goldInk: Color,
    val onGold: Color,
    val hero: Color,
    val heroText: Color,
    val heroMuted: Color,
    val heroStripeBlue: Color,
    val heroStripeGrana: Color,
    val scrim: Color,
    val success: Color,
    val error: Color,
    val onError: Color
)

val LightVitaColors = VitaColors(
    background = Color(0xFFFFFFFF),
    card = Color(0xFFF8FAFC),
    line = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF0E0E10),
    textSecondary = Color(0xFF5B5B63),
    blue = Color(0xFF004D98),
    onBlue = Color(0xFFFFFFFF),
    blueSoft = Color(0xFFE6EEF6),
    grana = Color(0xFFA50044),
    onGrana = Color(0xFFFFFFFF),
    granaSoft = Color(0xFFF9E6EE),
    buttonPrimary = Color(0xFFA50044),
    onButtonPrimary = Color(0xFFFFFFFF),
    gold = Color(0xFFEDBB00),
    goldInk = Color(0xFF7A5B00),
    onGold = Color(0xFF0E0E10),
    hero = Color(0xFF0E0E10),
    heroText = Color(0xFFFAFAFA),
    heroMuted = Color(0xFFA1A1AA),
    heroStripeBlue = Color(0xFF004D98),
    heroStripeGrana = Color(0xFFA50044),
    scrim = Color(0xFF0E0E10),
    success = Color(0xFF1B6B3A),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

val DarkVitaColors = VitaColors(
    background = Color(0xFF0A0A0A),
    card = Color(0xFF141414),
    line = Color(0xFF27272A),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFFA1A1AA),
    blue = Color(0xFF6AA8EC),
    onBlue = Color(0xFF0A0A0A),
    blueSoft = Color(0xFF12263D),
    grana = Color(0xFFF06A9B),
    onGrana = Color(0xFF0A0A0A),
    granaSoft = Color(0xFF3A1424),
    buttonPrimary = Color(0xFFA50044),
    onButtonPrimary = Color(0xFFFFFFFF),
    gold = Color(0xFFEDBB00),
    goldInk = Color(0xFFEDBB00),
    onGold = Color(0xFF0E0E10),
    hero = Color(0xFF141414),
    heroText = Color(0xFFFAFAFA),
    heroMuted = Color(0xFFA1A1AA),
    heroStripeBlue = Color(0xFF004D98),
    heroStripeGrana = Color(0xFFA50044),
    scrim = Color(0xFF000000),
    success = Color(0xFF6FD08C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

// Compatibilidad con mapeos Material

val LightPrimary = LightVitaColors.blue
val LightOnPrimary = LightVitaColors.onBlue
val LightPrimaryContainer = LightVitaColors.blueSoft
val LightOnPrimaryContainer = LightVitaColors.blue
val LightSecondary = LightVitaColors.grana
val LightOnSecondary = LightVitaColors.onGrana
val LightSecondaryContainer = LightVitaColors.granaSoft
val LightOnSecondaryContainer = LightVitaColors.grana
val LightBackground = LightVitaColors.background
val LightSurface = LightVitaColors.card
val LightSurfaceVariant = LightVitaColors.card
val LightTextPrimary = LightVitaColors.textPrimary
val LightTextSecondary = LightVitaColors.textSecondary
val LightOutline = LightVitaColors.textSecondary
val LightOutlineVariant = LightVitaColors.line
val LightError = LightVitaColors.error
val LightOnError = LightVitaColors.onError

val DarkPrimary = DarkVitaColors.blue
val DarkOnPrimary = DarkVitaColors.onBlue
val DarkPrimaryContainer = DarkVitaColors.blueSoft
val DarkOnPrimaryContainer = DarkVitaColors.blue
val DarkSecondary = DarkVitaColors.grana
val DarkOnSecondary = DarkVitaColors.onGrana
val DarkSecondaryContainer = DarkVitaColors.granaSoft
val DarkOnSecondaryContainer = DarkVitaColors.grana
val DarkBackground = DarkVitaColors.background
val DarkSurface = DarkVitaColors.card
val DarkSurfaceVariant = DarkVitaColors.card
val DarkTextPrimary = DarkVitaColors.textPrimary
val DarkTextSecondary = DarkVitaColors.textSecondary
val DarkOutline = DarkVitaColors.textSecondary
val DarkOutlineVariant = DarkVitaColors.line
val DarkError = DarkVitaColors.error
val DarkOnError = DarkVitaColors.onError
