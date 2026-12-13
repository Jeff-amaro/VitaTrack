package com.amaro.vitatrack.feature.reminder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader

@Composable
fun ReminderScreen(
    uiState: ReminderUiState,
    onEnabledChange: (Boolean) -> Unit,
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(VitaDimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        TextButton(
            onClick = onBack,
            enabled = !uiState.isSaving &&
                    !uiState.isSynchronizing
        ) {
            Text("← Volver al perfil")
        }

        Text(
            text = "Recordatorios",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Personaliza tus recordatorios opcionales de bienestar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        CircularProgressIndicator()

                        Text("Cargando recordatorios...")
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
                            text = uiState.loadError,
                            color = MaterialTheme.colorScheme.error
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

                VitaSectionHeader(
                    title = "Configuración"
                )

                ReminderConfigurationCard(
                    uiState = uiState,
                    onEnabledChange = onEnabledChange,
                    onSelectTime = onSelectTime
                )

                if (uiState.draftEnabled ||
                    uiState.settings.enabled
                ) {

                    VitaSectionHeader(
                        title = "Notificaciones"
                    )

                    ReminderPermissionCard(
                        uiState = uiState,
                        onRequestPermission = onRequestPermission,
                        onOpenSettings = onOpenSettings
                    )
                }

                if (uiState.isSaving ||
                    uiState.isSynchronizing
                ) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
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

                VitaSectionHeader(
                    title = "Configuración guardada"
                )

                ReminderSavedCard(
                    uiState = uiState
                )
            }
        }

        uiState.scheduleError?.let { error ->

            VitaCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
                ) {

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )

                    VitaOutlinedButton(
                        text = "Reintentar programación",
                        onClick = onRetryScheduling,
                        enabled = uiState.canRetryScheduling
                    )
                }
            }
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
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Los recordatorios son opcionales. Puedes desactivarlos en cualquier momento.",
                    style = MaterialTheme.typography.bodyMedium
                )

                HorizontalDivider()

                Text(
                    text = "Android puede retrasar las notificaciones según sus restricciones de batería.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReminderConfigurationCard(
    uiState: ReminderUiState,
    onEnabledChange: (Boolean) -> Unit,
    onSelectTime: () -> Unit
) {

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
                ) {

                    Text(
                        text = "Recordatorio personal",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (uiState.draftEnabled) {
                            "Activado"
                        } else {
                            "Desactivado"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = uiState.draftEnabled,
                    onCheckedChange = onEnabledChange,
                    enabled = uiState.canEdit
                )
            }

            HorizontalDivider()

            Text(
                text = "Hora seleccionada",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = uiState.formattedDraftTime,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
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
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (uiState.hasChanges) {

                Text(
                    text = "Tienes cambios sin guardar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReminderPermissionCard(
    uiState: ReminderUiState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Text(
                text = uiState.notificationStatusMessage,
                style = MaterialTheme.typography.titleMedium,
                color = if (uiState.notificationsAvailable) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            if (!uiState.notificationsAvailable) {

                Text(
                    text = "Puedes permitir las notificaciones si deseas recibir recordatorios.",
                    style = MaterialTheme.typography.bodyMedium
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
private fun ReminderSavedCard(
    uiState: ReminderUiState
) {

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
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Hora guardada: ${uiState.settings.formattedTime}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (uiState.settings.enabled &&
                !uiState.notificationsAvailable
            ) {

                Text(
                    text = "Las notificaciones no se mostrarán mientras estén bloqueadas.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (uiState.settings.enabled &&
                uiState.scheduleError == null &&
                uiState.notificationsAvailable
            ) {

                Text(
                    text = "Frecuencia: diaria, a la hora aproximada seleccionada.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ReminderMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }
    ) {

        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            )
        ) {

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )

            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Cerrar mensaje",
                    color = LocalContentColor.current
                )
            }
        }
    }
}