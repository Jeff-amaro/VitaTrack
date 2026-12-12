package com.amaro.vitatrack.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import java.util.Locale

@Composable
fun ProfileContentScreen(
    uiState: ProfileUiState,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onStartEditing: () -> Unit,
    onAliasChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancelEditing: () -> Unit,
    onRequestClear: () -> Unit,
    onConfirmClear: () -> Unit,
    onCancelClear: () -> Unit,
    onRetry: () -> Unit,
    onDismissSuccess: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {

    BackHandler(
        enabled =
            uiState.isEditing || uiState.isBusy
    ) {

        if (uiState.canCancel) {

            onCancelEditing()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                VitaDimensions.screenPadding
            ),

        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        Text(
            text = "Mi perfil",
            style =
                MaterialTheme.typography.headlineLarge
        )

        // APARIENCIA

        VitaSectionHeader(
            title = "Apariencia"
        )

        AppearanceCard(
            darkMode = darkMode,
            onThemeChange = onThemeChange
        )

        themeError?.let { error ->

            Text(
                text = error,
                color =
                    MaterialTheme.colorScheme.error,
                style =
                    MaterialTheme.typography.bodyMedium
            )
        }

        // PERFIL LOCAL

        VitaSectionHeader(
            title = "Perfil local"
        )

        when {

            uiState.isLoading -> {

                VitaCard {

                    Column(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                    ) {

                        CircularProgressIndicator()

                        Text(
                            text = "Cargando perfil..."
                        )
                    }
                }
            }

            uiState.hasError -> {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                    ) {

                        Text(
                            text = "No se pudo cargar el perfil",
                            style =
                                MaterialTheme.typography.titleMedium,

                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Text(
                            text =
                                uiState.loadError.orEmpty()
                        )

                        VitaOutlinedButton(
                            text = "Reintentar",
                            onClick = onRetry,
                            enabled = uiState.canRetry
                        )
                    }
                }
            }

            uiState.isEditing -> {

                ProfileEditCard(
                    uiState = uiState,
                    onAliasChange = onAliasChange,
                    onSave = onSave,
                    onCancel = onCancelEditing
                )
            }

            else -> {

                ProfileSummaryCard(
                    uiState = uiState,
                    onEdit = onStartEditing,
                    onClear = onRequestClear
                )
            }
        }

        // MENSAJES DE OPERACIÓN

        uiState.successMessage?.let { message ->

            ProfileMessageCard(
                message = message,
                isError = false,
                onDismiss = onDismissSuccess
            )
        }

        uiState.actionError?.let { message ->

            ProfileMessageCard(
                message = message,
                isError = true,
                onDismiss = onDismissError
            )
        }

        // PRIVACIDAD

        VitaSectionHeader(
            title = "Privacidad"
        )

        ProfilePrivacyCard()
    }

    // CONFIRMACIÓN PARA ELIMINAR EL ALIAS

    if (uiState.isClearConfirmationOpen) {

        AlertDialog(
            onDismissRequest = onCancelClear,

            title = {

                Text("Eliminar alias")
            },

            text = {

                Text(
                    "Se eliminará el alias de tu perfil. Tus registros, favoritos y preferencias de apariencia se conservarán."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = onConfirmClear,
                    enabled =
                        uiState.canConfirmClear
                ) {

                    Text(
                        text = "Eliminar",
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = onCancelClear
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AppearanceCard(
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {

    VitaCard {

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Modo oscuro",
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = if (darkMode) {

                        "Activado"

                    } else {

                        "Desactivado"
                    },

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = darkMode,
                onCheckedChange = onThemeChange
            )
        }
    }
}

@Composable
private fun ProfileSummaryCard(
    uiState: ProfileUiState,
    onEdit: () -> Unit,
    onClear: () -> Unit
) {

    VitaCard {

        Column(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            ProfileAvatar(
                alias = uiState.profile.alias
            )

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = uiState.displayName,
                    style =
                        MaterialTheme.typography.headlineSmall,

                    textAlign =
                        TextAlign.Center,

                    overflow =
                        TextOverflow.Ellipsis,

                    maxLines = 2
                )

                Text(
                    text = if (uiState.hasAlias) {

                        "Perfil personalizado"

                    } else {

                        "Puedes personalizar tu perfil"
                    },

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            VitaOutlinedButton(
                text = "Editar perfil",
                onClick = onEdit,
                enabled = uiState.canEdit
            )

            if (uiState.hasAlias) {

                TextButton(
                    onClick = onClear,
                    enabled = uiState.canClear
                ) {

                    Text(
                        text = if (uiState.isClearing) {

                            "Eliminando alias..."

                        } else {

                            "Eliminar alias"
                        },

                        color =
                            if (uiState.canClear) {

                                MaterialTheme.colorScheme.error

                            } else {

                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                    )
                }
            }

            if (uiState.isClearing) {

                LinearProgressIndicator(
                    modifier =
                        Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    alias: String,
    modifier: Modifier = Modifier
) {

    val initial = remember(alias) {

        val normalized =
            alias.trim()

        if (normalized.isEmpty()) {

            "V"

        } else {

            String(
                Character.toChars(
                    normalized.codePointAt(0)
                )
            ).uppercase(Locale.ROOT)
        }
    }

    Box(
        modifier = modifier
            .size(84.dp)
            .background(
                color =
                    MaterialTheme.colorScheme.primaryContainer,

                shape = CircleShape
            ),

        contentAlignment =
            Alignment.Center
    ) {

        Text(
            text = initial,

            style =
                MaterialTheme.typography.headlineLarge,

            color =
                MaterialTheme.colorScheme.onPrimaryContainer,

            maxLines = 1
        )
    }
}

@Composable
private fun ProfileEditCard(
    uiState: ProfileUiState,
    onAliasChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            Text(
                text = "Editar perfil",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Box(
                modifier =
                    Modifier.fillMaxWidth(),

                contentAlignment =
                    Alignment.Center
            ) {

                ProfileAvatar(
                    alias = uiState.normalizedAlias
                )
            }

            Text(
                text = "Utiliza un alias opcional para personalizar VitaTrack.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            VitaTextField(
                value = uiState.draftAlias,

                onValueChange = onAliasChange,

                label = "Alias opcional",

                placeholder = "Escribe un alias",

                enabled = uiState.formEnabled,

                isError =
                    uiState.aliasError != null,

                supportingText =
                    uiState.aliasError
                        ?: "El alias puede quedar vacío."
            )

            Text(
                text =
                    "${uiState.aliasCharacterCount}/${uiState.maxAliasLength} caracteres",

                modifier =
                    Modifier.fillMaxWidth(),

                textAlign =
                    TextAlign.End,

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    if (uiState.aliasError != null) {

                        MaterialTheme.colorScheme.error

                    } else {

                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
            )

            if (uiState.isSaving) {

                LinearProgressIndicator(
                    modifier =
                        Modifier.fillMaxWidth()
                )
            }

            VitaButton(
                text = if (uiState.isSaving) {

                    "Guardando..."

                } else {

                    "Guardar cambios"
                },

                onClick = onSave,

                enabled = uiState.canSave
            )

            VitaOutlinedButton(
                text = "Cancelar",
                onClick = onCancel,
                enabled = uiState.canCancel
            )
        }
    }
}

@Composable
private fun ProfileMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    Surface(
        modifier =
            Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),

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
            ),

            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text = message,
                style =
                    MaterialTheme.typography.bodyMedium
            )

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Cerrar",
                    color = LocalContentColor.current
                )
            }
        }
    }
}

@Composable
private fun ProfilePrivacyCard() {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text = "Perfil sin cuenta",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Tu alias se almacena localmente. No necesitas iniciar sesión ni proporcionar información personal para utilizar la aplicación.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Puedes cambiar o eliminar tu alias cuando lo desees.",

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// VISTAS PREVIAS

@Preview(
    name = "Perfil - Claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 950
)
@Composable
private fun ProfileLightPreview() {

    ProfileContentPreview(
        initialDarkMode = false
    )
}

@Preview(
    name = "Perfil - Oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 950
)
@Composable
private fun ProfileDarkPreview() {

    ProfileContentPreview(
        initialDarkMode = true
    )
}

@Preview(
    name = "Perfil - Edición",
    showBackground = true,
    widthDp = 390,
    heightDp = 1050
)
@Composable
private fun ProfileEditPreview() {

    ProfileContentPreview(
        initialDarkMode = false,
        initiallyEditing = true
    )
}

@Composable
private fun ProfileContentPreview(
    initialDarkMode: Boolean,
    initiallyEditing: Boolean = false
) {

    var darkMode by remember {

        mutableStateOf(initialDarkMode)
    }

    var state by remember {

        mutableStateOf(

            ProfileUiState(

                profile =
                    LocalProfile.fromAlias("Alex"),

                draftAlias = "Alex",

                isEditing =
                    initiallyEditing,

                isLoading = false
            )
        )
    }

    VitaTrackTheme(
        darkTheme = darkMode
    ) {

        Surface(
            modifier =
                Modifier.fillMaxSize(),

            color =
                MaterialTheme.colorScheme.background
        ) {

            ProfileContentScreen(
                uiState = state,

                darkMode = darkMode,

                onThemeChange = {

                    darkMode = it
                },

                onStartEditing = {

                    state = state.copy(
                        isEditing = true,
                        draftAlias = state.profile.alias,
                        successMessage = null,
                        actionError = null
                    )
                },

                onAliasChange = { alias ->

                    state = state.copy(
                        draftAlias = alias
                    )
                },

                onSave = {

                    if (state.canSave) {

                        val updatedProfile =
                            LocalProfile.fromAlias(
                                state.draftAlias
                            )

                        state = state.copy(

                            profile =
                                updatedProfile,

                            draftAlias =
                                updatedProfile.alias,

                            isEditing = false,

                            successMessage =
                                "Perfil actualizado correctamente."
                        )
                    }
                },

                onCancelEditing = {

                    state = state.copy(

                        isEditing = false,

                        draftAlias =
                            state.profile.alias
                    )
                },

                onRequestClear = {

                    state = state.copy(
                        isClearConfirmationOpen = true,
                        successMessage = null
                    )
                },

                onConfirmClear = {

                    state = state.copy(

                        profile =
                            LocalProfile.empty(),

                        draftAlias = "",

                        isClearConfirmationOpen =
                            false,

                        successMessage =
                            "El alias del perfil fue eliminado."
                    )
                },

                onCancelClear = {

                    state = state.copy(
                        isClearConfirmationOpen = false
                    )
                },

                onRetry = {

                    state = state.copy(
                        isLoading = false,
                        loadError = null
                    )
                },

                onDismissSuccess = {

                    state = state.copy(
                        successMessage = null
                    )
                },

                onDismissError = {

                    state = state.copy(
                        actionError = null
                    )
                }
            )
        }
    }
}