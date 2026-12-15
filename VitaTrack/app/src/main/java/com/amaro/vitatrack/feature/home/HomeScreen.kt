package com.amaro.vitatrack.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaEmptyState
import com.amaro.vitatrack.core.designsystem.components.VitaHeroCard
import com.amaro.vitatrack.core.designsystem.components.VitaIconBadge
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaStatCard
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.ui.theme.BarlowCondensedFamily
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    activities: List<ActivityRecord>,
    activitiesLoading: Boolean,
    activitiesError: String?,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onOpenTraining: () -> Unit = {},
    onOpenRecords: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        activities = activities,
        activitiesLoading = activitiesLoading,
        activitiesError = activitiesError,
        modifier = modifier,
        onOpenTraining = onOpenTraining,
        onOpenRecords = onOpenRecords
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    activities: List<ActivityRecord>,
    activitiesLoading: Boolean,
    activitiesError: String?,
    modifier: Modifier = Modifier,
    onOpenTraining: () -> Unit = {},
    onOpenRecords: () -> Unit = {}
) {
    val colors = VitaTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = VitaDimensions.screenPadding,
                end = VitaDimensions.screenPadding,
                top = VitaDimensions.spaceExtraLarge,
                bottom = VitaDimensions.spaceHuge
            ),
        verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceLarge)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = uiState.dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                )
                Text(
                    text = uiState.greeting,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        lineHeight = 36.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.granaSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.avatarInitial,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.grana
                )
            }
        }

        VitaHeroCard {
            Text(
                text = "TU RUTINA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = colors.heroText
            )
            Spacer(Modifier.height(VitaDimensions.spaceSmall))
            Text(
                text = (uiState.routineName ?: "ENTRENA HOY").uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = colors.heroText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 250.dp)
            )
            Spacer(Modifier.height(VitaDimensions.spaceSmall))
            Text(
                text = uiState.routineMeta,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.heroMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 250.dp)
            )
            Spacer(Modifier.height(VitaDimensions.spaceLarge))
            VitaButton(
                text = if (uiState.routineName != null) "Empezar sesión" else "Ver entrenamiento",
                onClick = onOpenTraining
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
        ) {
            QuickAccessCard(
                label = "Actividad",
                icon = VitaIcons.Activity,
                onClick = onOpenRecords,
                modifier = Modifier.weight(1f)
            )
            QuickAccessCard(
                label = "Sesión",
                icon = VitaIcons.Dumbbell,
                onClick = onOpenTraining,
                modifier = Modifier.weight(1f)
            )
            QuickAccessCard(
                label = "Bienestar",
                icon = VitaIcons.Heart,
                onClick = onOpenRecords,
                modifier = Modifier.weight(1f)
            )
        }

        VitaSectionHeader(title = "Tu semana")

        WeekChartCard(
            activeDays = uiState.activeDays,
            activeDayCount = uiState.activeDayCount
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
        ) {
            VitaStatCard(
                value = uiState.activityCount.toString(),
                label = "Actividades",
                modifier = Modifier.weight(1f)
            )
            VitaStatCard(
                value = uiState.sessionCount.toString(),
                label = "Sesiones",
                modifier = Modifier.weight(1f)
            )
            VitaStatCard(
                value = uiState.wellbeingCount.toString(),
                label = "Bienestar",
                modifier = Modifier.weight(1f)
            )
        }

        VitaSectionHeader(title = "Actividad reciente")

        when {
            activitiesLoading && activities.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(VitaDimensions.spaceExtraLarge),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.blue)
                }
            }

            activitiesError != null -> {
                VitaCard {
                    Text(
                        text = activitiesError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error
                    )
                }
            }

            activities.isEmpty() -> {
                VitaCard {
                    Text(
                        text = "Todavía no tienes actividades registradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
                ) {
                    activities.take(3).forEach { activity ->
                        VitaListRow(
                            title = activity.title,
                            subtitle = "${activity.type.label} · ${relativeDay(activity.recordedAtMillis)}",
                            leadingIcon = activityIcon(activity.type),
                            leadingTint = colors.blue,
                            leadingBackground = colors.blueSoft
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(VitaDimensions.radiusLarge)

    Column(
        modifier = modifier
            .height(76.dp)
            .clip(shape)
            .background(colors.card)
            .clickable(onClick = onClick)
            .padding(horizontal = VitaDimensions.spaceSmall, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        VitaIcon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.blue,
            size = VitaDimensions.iconLarge
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeekChartCard(
    activeDays: List<Boolean>,
    activeDayCount: Int
) {
    val colors = VitaTheme.colors
    val dayLabels = listOf("L", "M", "M", "J", "V", "S", "D")
    val todayIndex = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7)

    VitaCard(contentPadding = VitaDimensions.spaceLarge) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceLarge)
        ) {
            Column {
                Text(
                    text = activeDayCount.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp,
                        lineHeight = 58.sp
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = "días\nactivos",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(88.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                dayLabels.forEachIndexed { index, day ->
                    val active = activeDays.getOrElse(index) { false }
                    val isToday = index == todayIndex
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier.height(64.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(if (active) 56.dp else 14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (active) colors.blue else colors.line
                                    )
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) colors.blue else colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun activityIcon(type: ActivityType): ImageVector = when (type) {
    ActivityType.STRENGTH -> VitaIcons.Dumbbell
    ActivityType.CARDIO -> VitaIcons.Heart
    ActivityType.MOBILITY -> VitaIcons.PersonStanding
    ActivityType.WALKING -> VitaIcons.Activity
    ActivityType.STRETCHING -> VitaIcons.PersonStanding
    ActivityType.REST -> VitaIcons.Moon
    ActivityType.OTHER -> VitaIcons.StickyNote
}

private fun relativeDay(millis: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return "Hoy"
    val yesterday = Calendar.getInstance().apply {
        timeInMillis = now.timeInMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    if (isYesterday) return "Ayer"
    val locale = Locale("es", "ES")
    val text = SimpleDateFormat("EEEE", locale).format(Date(millis))
    return text.replaceFirstChar { it.titlecase(locale) }
}

@Preview(name = "Inicio claro", showBackground = true, widthDp = 390, heightDp = 980)
@Preview(
    name = "Inicio oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 980,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HomePreview() {
    VitaTrackTheme(darkTheme = isSystemInDarkTheme()) {
        androidx.compose.material3.Surface(color = VitaTheme.colors.background) {
            HomeContent(
                uiState = HomeUiState(
                    alias = "Jeff",
                    dateLabel = "Domingo 13 de diciembre",
                    routineName = "Día de piernas",
                    routineMeta = "3 ejercicios",
                    activeDays = listOf(true, true, false, true, true, true, false),
                    activeDayCount = 5,
                    activityCount = 5,
                    sessionCount = 2,
                    wellbeingCount = 3
                ),
                activities = listOf(
                    ActivityRecord(
                        title = "Caminata en el parque",
                        type = ActivityType.WALKING
                    ),
                    ActivityRecord(
                        title = "Rutina de piernas",
                        type = ActivityType.STRENGTH
                    )
                ),
                activitiesLoading = false,
                activitiesError = null
            )
        }
    }
}
