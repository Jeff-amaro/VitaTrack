package com.amaro.vitatrack.feature.reminder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaBackHeader
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaHeroCard
import com.amaro.vitatrack.core.designsystem.components.VitaIconBadge
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.components.VitaSwitchRow
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun ReminderScreen(
    uiState: ReminderUiState,
    onEnabledChange: (Boolean) -> Unit,
    onWeightReminderChange: (Boolean) -> Unit = {},
    onSelectTime: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onSave: () -> Unit,
    onCancelChanges: () -> Unit,
    onRetryLoading: () -> Unit,
    onRetryScheduling: () -> Unit,
    onDismissSuccess: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors
    val canGoBack = !uiState.isSaving &&
            !uiState.isSynchronizing

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = VitaDimensions.screenPadding
            )
            .padding(
                top = VitaDimensions.spaceSmall,
                bottom = VitaDimensions.spaceHuge
            ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        VitaBackHeader(
            text = "Volver al perfil",
            onBack = {
                if (canGoBack) {
                    onBack()
                }
            },
            modifier = Modifier.alpha(
                if (canGoBack) 1f else 0.5f
            )
        )

        VitaScreenHeader(
            title = "Recordatorios",
            subtitle = "Personaliza tus recordatorios opcionales de bienestar."
        )

        when {

            uiState.isLoading -> {

                VitaCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                    ) {
                        CircularProgressIndicator(
                            color = colors.blue
                        )

                        Text(
                            text = "Cargando recordatorios...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            uiState.loadError != null -> {

                VitaCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                    ) {
                        Text(
                            text = "No se pudieron cargar los recordatorios",
                            style = VitaTextStyles.sectionTitle,
                            color = colors.textPrimary
                        )

                        Text(
                            text = uiState.loadError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )

                        VitaOutlinedButton(
                            text = "Reintentar",
                            onClick = onRetryLoading,
                            enabled = uiState.canRetryLoading
                        )
                    }
                }
            }

            else -> {

                ReminderHeroCard(
                    uiState = uiState
                )

                ReminderToggleCard(
                    uiState = uiState,
                    onEnabledChange = onEnabledChange
                )

                ReminderWeightToggleCard(
                    uiState = uiState,
                    onCheckedChange =
                        onWeightReminderChange
                )

                VitaOutlinedButton(
                    text = "Seleccionar hora",
                    onClick = onSelectTime,
                    enabled = uiState.canEdit &&
                            uiState.draftEnabled
                )

                uiState.timeError?.let { error ->
                    Text(
                        text = error,
                        color = colors.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (uiState.hasChanges) {
                    Text(
                        text = "Tienes cambios sin guardar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                if (uiState.draftEnabled ||
                    uiState.settings.enabled ||
                    uiState.draftWeightReminderEnabled ||
                    uiState.settings
                        .weightReminderEnabled
                ) {
                    ReminderNotificationsCard(
                        uiState = uiState,
                        onRequestPermission = onRequestPermission,
                        onOpenSettings = onOpenSettings
                    )
                }

                if (uiState.isSaving ||
                    uiState.isSynchronizing
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.blue,
                        trackColor = colors.line
                    )
                }

                VitaButton(
                    text = if (uiState.isSaving) {
                        "Guardando recordatorio..."
                    } else {
                        "Guardar recordatorio"
                    },
                    onClick = onSave,
                    enabled = uiState.canSave
                )

                if (uiState.hasChanges) {
                    VitaOutlinedButton(
                        text = "Descartar cambios",
                        onClick = onCancelChanges,
                        enabled = uiState.canCancelChanges
                    )
                }

                uiState.scheduleError?.let { error ->
                    ReminderScheduleErrorCard(
                        message = error,
                        canRetry = uiState.canRetryScheduling,
                        onRetry = onRetryScheduling
                    )
                }

                uiState.actionError?.let { error ->
                    ReminderMessageCard(
                        message = error,
                        isError = true,
                        onDismiss = onDismissError
                    )
                }

                uiState.successMessage?.let { message ->
                    ReminderMessageCard(
                        message = message,
                        isError = false,
                        onDismiss = onDismissSuccess
                    )
                }

                VitaSectionHeader(
                    title = "Configuración guardada"
                )

                ReminderSavedCard(
                    uiState = uiState
                )
            }
        }

        VitaSectionHeader(
            title = "Información"
        )

        VitaCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {
                Text(
                    text = "Tú decides",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )

                Text(
                    text = "Los recordatorios son opcionales. Puedes desactivarlos en cualquier momento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )

                HorizontalDivider(
                    color = colors.line
                )

                Text(
                    text = "Android puede retrasar las notificaciones según sus restricciones de batería.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ReminderHeroCard(
    uiState: ReminderUiState
) {

    val colors = VitaTheme.colors

    VitaHeroCard {
        Text(
            text = "HORA SELECCIONADA",
            style = VitaTextStyles.overline,
            color = colors.heroMuted
        )

        Text(
            text = uiState.formattedDraftTime,
            style = VitaTextStyles.heroTitle,
            color = colors.heroText,
            modifier = Modifier.padding(
                top = VitaDimensions.spaceSmall
            )
        )

        Text(
            text = if (uiState.draftEnabled) {
                "Frecuencia diaria, a la hora aproximada"
            } else {
                "Activa el recordatorio para recibir un aviso diario"
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.heroMuted,
            modifier = Modifier.padding(
                top = VitaDimensions.spaceSmall
            )
        )
    }
}

@Composable
private fun ReminderToggleCard(
    uiState: ReminderUiState,
    onEnabledChange: (Boolean) -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = VitaDimensions.spaceMedium,
                vertical = VitaDimensions.spaceSmall
            )
        ) {
            VitaSwitchRow(
                title = "Recordatorio personal",
                subtitle = if (uiState.draftEnabled) {
                    "Activado"
                } else {
                    "Desactivado"
                },
                checked = uiState.draftEnabled,
                onCheckedChange = onEnabledChange,
                enabled = uiState.canEdit,
                leadingIcon = VitaIcons.Clock
            )
        }
    }
}

@Composable
private fun ReminderWeightToggleCard(
    uiState: ReminderUiState,
    onCheckedChange: (Boolean) -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = VitaDimensions.spaceMedium,
                vertical = VitaDimensions.spaceSmall
            )
        ) {
            VitaSwitchRow(
                title = "Aviso semanal de peso",
                subtitle =
                    if (uiState.draftWeightReminderEnabled) {

                        "Domingos a las 19:00"

                    } else {

                        "Desactivado"
                    },
                checked =
                    uiState.draftWeightReminderEnabled,
                onCheckedChange = onCheckedChange,
                enabled = uiState.canEdit,
                leadingIcon = VitaIcons.Scale
            )
        }
    }
}

@Composable
private fun ReminderNotificationsCard(
    uiState: ReminderUiState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {

    val colors = VitaTheme.colors
    val available = uiState.notificationsAvailable

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {
        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {
                VitaIconBadge(
                    icon = VitaIcons.Bell,
                    tint = if (available) {
                        colors.blue
                    } else {
                        colors.grana
                    },
                    background = if (available) {
                        colors.blueSoft
                    } else {
                        colors.granaSoft
                    }
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Notificaciones",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    Text(
                        text = when {
                            available ->
                                "Notificaciones disponibles"

                            uiState.needsPermission ->
                                "Permítelas para recibir recordatorios"

                            uiState.notificationsBlocked ->
                                "Revisa los ajustes de Android"

                            else ->
                                "Comprobando estado de las notificaciones"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            if (!available) {

                Text(
                    text = uiState.notificationStatusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.error
                )

                Text(
                    text = "Puedes permitir las notificaciones si deseas recibir recordatorios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            if (uiState.canRequestPermission) {
                VitaButton(
                    text = "Permitir notificaciones",
                    onClick = onRequestPermission
                )
            }

            if (uiState.canOpenNotificationSettings) {
                VitaOutlinedButton(
                    text = "Abrir ajustes de Android",
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun ReminderScheduleErrorCard(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.error
        )
    ) {
        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error
            )

            VitaOutlinedButton(
                text = "Reintentar programación",
                onClick = onRetry,
                enabled = canRetry
            )
        }
    }
}

@Composable
private fun ReminderSavedCard(
    uiState: ReminderUiState
) {

    val colors = VitaTheme.colors

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {
            Text(
                text = if (uiState.settings.enabled) {
                    "Recordatorio activado"
                } else {
                    "Recordatorio desactivado"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )

            Text(
                text = "Hora guardada: ${uiState.settings.formattedTime}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )

            if (uiState.settings.enabled &&
                !uiState.notificationsAvailable
            ) {
                Text(
                    text = "Las notificaciones no se mostrarán mientras estén bloqueadas.",
                    color = colors.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (uiState.settings.enabled &&
                uiState.scheduleError == null &&
                uiState.notificationsAvailable
            ) {
                Text(
                    text = "Frecuencia: diaria, a la hora aproximada seleccionada.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = if (
                    uiState.settings
                        .weightReminderEnabled
                ) {

                    "Aviso semanal de peso: domingos a las 19:00."

                } else {

                    "Aviso semanal de peso: desactivado."
                },
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ReminderMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            if (isError) colors.error else colors.line
        )
    ) {
        Row(
            modifier = Modifier.padding(
                start = VitaDimensions.spaceLarge,
                end = VitaDimensions.spaceSmall,
                top = VitaDimensions.spaceSmall,
                bottom = VitaDimensions.spaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {
            VitaIcon(
                imageVector = if (isError) {
                    VitaIcons.Info
                } else {
                    VitaIcons.Check
                },
                contentDescription = null,
                tint = if (isError) {
                    colors.error
                } else {
                    colors.grana
                },
                size = VitaDimensions.iconMedium
            )

            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary
            )

            VitaSmallTextButton(
                text = "Cerrar mensaje",
                onClick = onDismiss
            )
        }
    }
}

@Preview(
    name = "Recordatorios - Claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1150
)
@Composable
private fun ReminderLightPreview() {

    ReminderPreview(
        darkTheme = false,
        status = ReminderNotificationStatus.AVAILABLE,
        enabled = true
    )
}

@Preview(
    name = "Recordatorios - Oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1150
)
@Composable
private fun ReminderDarkPreview() {

    ReminderPreview(
        darkTheme = true,
        status = ReminderNotificationStatus.APP_BLOCKED,
        enabled = true
    )
}

@Composable
private fun ReminderPreview(
    darkTheme: Boolean,
    status: ReminderNotificationStatus,
    enabled: Boolean
) {

    val settings = ReminderSettings(
        enabled = enabled,
        hour = ReminderSettings.DEFAULT_HOUR,
        minute = ReminderSettings.DEFAULT_MINUTE
    )

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ReminderScreen(
                uiState = ReminderUiState(
                    settings = settings,
                    draftEnabled = settings.enabled,
                    draftHour = settings.hour,
                    draftMinute = settings.minute,
                    notificationStatus = status,
                    isLoading = false
                ),
                onEnabledChange = {},
                onWeightReminderChange = {},
                onSelectTime = {},
                onRequestPermission = {},
                onOpenSettings = {},
                onSave = {},
                onCancelChanges = {},
                onRetryLoading = {},
                onRetryScheduling = {},
                onDismissSuccess = {},
                onDismissError = {},
                onBack = {}
            )
        }
    }
}
