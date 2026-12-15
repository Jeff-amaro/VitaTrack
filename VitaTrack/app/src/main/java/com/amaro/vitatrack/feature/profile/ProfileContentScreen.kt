package com.amaro.vitatrack.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.components.VitaSwitchRow
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.ui.theme.BarlowCondensedFamily
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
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
    themeError: String? = null,
    onOpenReminders: () -> Unit = {},
    onOpenDataManagement: () -> Unit = {}
) {

    val colors = VitaTheme.colors

    var showPrivacyDialog by rememberSaveable {

        mutableStateOf(false)
    }

    BackHandler(
        enabled = uiState.isEditing || uiState.isBusy
    ) {

        if (uiState.canCancel) {

            onCancelEditing()
        }
    }

    val canOpenSettings =
        !uiState.isEditing &&
                !uiState.isBusy &&
                !uiState.isClearConfirmationOpen

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = VitaDimensions.screenPadding
            )
            .padding(
                top = VitaDimensions.spaceExtraLarge,
                bottom = VitaDimensions.spaceHuge
            ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        VitaScreenHeader(
            title = "Mi perfil",
            subtitle = "Perfil sin cuenta"
        )

        when {

            uiState.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(VitaDimensions.spaceHuge),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = colors.blue
                    )
                }
            }

            uiState.hasError -> {

                VitaCard {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                    ) {

                        Text(
                            text = "No se pudo cargar el perfil",
                            style = VitaTextStyles.sectionTitle,
                            color = colors.textPrimary
                        )

                        Text(
                            text = uiState.loadError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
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

        VitaSectionHeader(
            title = "Apariencia"
        )

        VitaCard {

            VitaSwitchRow(
                title = "Modo oscuro",
                subtitle = "Cambia la apariencia",
                checked = darkMode,
                onCheckedChange = onThemeChange,
                leadingIcon = VitaIcons.Moon
            )
        }

        themeError?.let { error ->

            Text(
                text = error,
                color = colors.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        VitaSectionHeader(
            title = "Opciones"
        )

        VitaListRow(
            title = "Recordatorios",
            subtitle = "Avisos opcionales",
            leadingIcon = VitaIcons.Bell,
            onClick = if (canOpenSettings) {
                onOpenReminders
            } else {
                null
            },
            modifier = Modifier.alpha(
                if (canOpenSettings) 1f else 0.5f
            )
        )

        VitaListRow(
            title = "Gestionar datos",
            subtitle = "Exportar o eliminar registros",
            leadingIcon = VitaIcons.Sliders,
            onClick = if (canOpenSettings) {
                onOpenDataManagement
            } else {
                null
            },
            modifier = Modifier.alpha(
                if (canOpenSettings) 1f else 0.5f
            )
        )

        VitaListRow(
            title = "Privacidad",
            subtitle = "Tu alias se almacena localmente",
            leadingIcon = VitaIcons.Shield,
            onClick = {

                showPrivacyDialog = true
            }
        )
    }

    if (showPrivacyDialog) {

        AlertDialog(
            onDismissRequest = {

                showPrivacyDialog = false
            },
            title = {

                Text("Privacidad")
            },
            text = {

                Text(
                    "Tu alias se almacena localmente. No necesitas iniciar sesión ni proporcionar información personal para utilizar la aplicación. Puedes cambiar o eliminar tu alias cuando lo desees."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showPrivacyDialog = false
                    }
                ) {

                    Text("Cerrar")
                }
            }
        )
    }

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
                    enabled = uiState.canConfirmClear
                ) {

                    Text(
                        text = "Eliminar",
                        color = colors.error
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
private fun ProfileSummaryCard(
    uiState: ProfileUiState,
    onEdit: () -> Unit,
    onClear: () -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusExtraLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(VitaDimensions.spaceExtraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            ProfileAvatar(
                alias = uiState.profile.alias
            )

            Spacer(
                modifier = Modifier.height(
                    VitaDimensions.spaceSmall
                )
            )

            Text(
                text = uiState.displayName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 32.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )

            if (!uiState.hasAlias) {

                Text(
                    text = "Puedes personalizar tu perfil",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(
                modifier = Modifier.height(
                    VitaDimensions.spaceExtraSmall
                )
            )

            VitaSmallTextButton(
                text = "Editar perfil",
                enabled = uiState.canEdit,
                onClick = onEdit
            )

            if (uiState.hasAlias) {

                VitaSmallTextButton(
                    text = if (uiState.isClearing) {
                        "Eliminando alias..."
                    } else {
                        "Eliminar alias"
                    },
                    enabled = uiState.canClear,
                    onClick = onClear,
                    color = if (uiState.canClear) {
                        colors.grana
                    } else {
                        colors.textSecondary
                    }
                )
            }

            if (uiState.isClearing) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.blue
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

    val colors = VitaTheme.colors

    val initial = remember(alias) {

        val normalized = alias.trim()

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
            .size(VitaDimensions.avatarSize)
            .clip(CircleShape)
            .background(colors.blueSoft),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = initial,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = BarlowCondensedFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                lineHeight = 36.sp
            ),
            color = colors.blue,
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

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusExtraLarge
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
                VitaDimensions.spaceLarge
            )
        ) {

            Text(
                text = "Editar perfil",
                style = VitaTextStyles.sectionTitle,
                color = colors.textPrimary,
                modifier = Modifier.semantics {
                    heading()
                }
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                ProfileAvatar(
                    alias = uiState.normalizedAlias
                )
            }

            Text(
                text = "Utiliza un alias opcional para personalizar VitaTrack.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            VitaTextField(
                value = uiState.draftAlias,
                onValueChange = onAliasChange,
                label = "Alias opcional",
                placeholder = "Escribe un alias",
                enabled = uiState.formEnabled,
                isError = uiState.aliasError != null,
                supportingText = uiState.aliasError
                    ?: "El alias puede quedar vacío."
            )

            Text(
                text = "${uiState.aliasCharacterCount}/${uiState.maxAliasLength} caracteres",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall,
                color = if (uiState.aliasError != null) {
                    colors.error
                } else {
                    colors.textSecondary
                }
            )

            if (uiState.isSaving) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.blue
                )
            }

            VitaButton(
                text = if (uiState.isSaving) {
                    "Guardando..."
                } else {
                    "Guardar cambios"
                },
                onClick = onSave,
                enabled = uiState.canSave,
                modifier = Modifier.fillMaxWidth()
            )

            VitaOutlinedButton(
                text = "Cancelar",
                onClick = onCancel,
                enabled = uiState.canCancel,
                modifier = Modifier.fillMaxWidth()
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
                text = "Cerrar",
                onClick = onDismiss
            )
        }
    }
}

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
                profile = LocalProfile.fromAlias("Alex"),
                draftAlias = "Alex",
                isEditing = initiallyEditing,
                isLoading = false
            )
        )
    }

    VitaTrackTheme(
        darkTheme = darkMode
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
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
                            profile = updatedProfile,
                            draftAlias = updatedProfile.alias,
                            isEditing = false,
                            successMessage =
                                "Perfil actualizado correctamente."
                        )
                    }
                },
                onCancelEditing = {

                    state = state.copy(
                        isEditing = false,
                        draftAlias = state.profile.alias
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
                        profile = LocalProfile.empty(),
                        draftAlias = "",
                        isClearConfirmationOpen = false,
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
