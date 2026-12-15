package com.amaro.vitatrack.feature.wellbeing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaEmptyState
import com.amaro.vitatrack.core.designsystem.components.VitaHeroCard
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.core.format.relativeDayLabel
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

private fun moodIcon(mood: MoodType?): ImageVector = when (mood) {

    MoodType.HAPPY -> VitaIcons.Smile

    MoodType.CALM -> VitaIcons.Heart

    MoodType.NEUTRAL -> VitaIcons.Smile

    MoodType.SAD -> VitaIcons.Droplet

    MoodType.WORRIED -> VitaIcons.Activity

    MoodType.OTHER, null -> VitaIcons.StickyNote
}

@Composable
fun WellbeingScreen(
    uiState: WellbeingUiState,
    viewModel: WellbeingViewModel,
    onBackToActivities: () -> Unit,
    modifier: Modifier = Modifier
) {

    when {

        uiState.isFormOpen -> {

            WellbeingFormScreen(
                uiState = uiState,
                onMoodChange =
                    viewModel::onMoodChange,
                onRestQualityChange =
                    viewModel::onRestQualityChange,
                onNotesChange =
                    viewModel::onNotesChange,
                onClearForm =
                    viewModel::clearForm,
                onSave =
                    viewModel::saveRecord,
                onCancel =
                    viewModel::cancelForm,
                modifier = modifier
            )
        }

        uiState.isHistoryOpen -> {

            WellbeingHistoryScreen(
                uiState = uiState,
                onRetry =
                    viewModel::retryLoading,
                onEdit =
                    viewModel::startEditing,
                onDeleteRequest =
                    viewModel::requestDelete,
                onDeleteConfirm =
                    viewModel::confirmDelete,
                onDeleteCancel =
                    viewModel::cancelDelete,
                onClearSuccessMessage =
                    viewModel::clearSuccessMessage,
                onBack =
                    viewModel::closeHistory,
                modifier = modifier
            )
        }

        else -> {

            BackHandler(enabled = true) {

                if (!uiState.isBusy) {
                    onBackToActivities()
                }
            }

            WellbeingStartScreen(
                uiState = uiState,
                onCreate =
                    viewModel::startCreating,
                onRetry =
                    viewModel::retryLoading,
                onClearSuccessMessage =
                    viewModel::clearSuccessMessage,
                onOpenHistory =
                    viewModel::openHistory,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun WellbeingStartScreen(
    uiState: WellbeingUiState,
    onCreate: () -> Unit,
    onRetry: () -> Unit,
    onClearSuccessMessage: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    val recentRecords = remember(uiState.records) {

        uiState.records
            .sortedByDescending { record -> record.recordedAtMillis }
            .take(3)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = VitaDimensions.screenPadding,
            end = VitaDimensions.screenPadding,
            top = VitaDimensions.spaceExtraSmall,
            bottom = VitaDimensions.spaceHuge
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        uiState.successMessage?.let { message ->

            item(key = "success") {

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

                    Row(
                        modifier = Modifier.padding(
                            start = VitaDimensions.spaceMedium,
                            end = VitaDimensions.spaceExtraSmall,
                            top = VitaDimensions.spaceSmall,
                            bottom = VitaDimensions.spaceSmall
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                    ) {

                        VitaIcon(
                            imageVector = VitaIcons.Check,
                            contentDescription = null,
                            tint = colors.grana,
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
                            onClick = onClearSuccessMessage
                        )
                    }
                }
            }
        }

        item(key = "hero") {

            VitaHeroCard {

                Text(
                    text = "UN ESPACIO PARA TI",
                    style = VitaTextStyles.overline,
                    color = colors.heroMuted
                )

                Spacer(
                    modifier = Modifier.height(
                        VitaDimensions.spaceSmall
                    )
                )

                Text(
                    text = "¿CÓMO TE SIENTES?",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.heroText,
                    modifier = Modifier.widthIn(
                        max = 220.dp
                    )
                )

                Spacer(
                    modifier = Modifier.height(
                        VitaDimensions.spaceExtraSmall
                    )
                )

                Text(
                    text = "Registro personal y opcional",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.heroMuted
                )

                Spacer(
                    modifier = Modifier.height(
                        VitaDimensions.spaceLarge
                    )
                )

                VitaButton(
                    text = "Nuevo registro",
                    enabled = uiState.canStartRecord,
                    onClick = onCreate,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {

                        VitaIcon(
                            imageVector = VitaIcons.Plus,
                            contentDescription = null,
                            tint = colors.onButtonPrimary,
                            size = VitaDimensions.iconMedium
                        )
                    }
                )
            }
        }

        item(key = "saved_header") {

            VitaSectionHeader(
                title = "Registros guardados"
            )
        }

        when {

            uiState.isLoading -> {

                item(key = "loading") {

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
            }

            uiState.loadError != null -> {

                item(key = "load_error") {

                    VitaCard {

                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                        ) {

                            Text(
                                text = "No pudimos cargar tus registros",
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
                                enabled = !uiState.isBusy,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.isEmpty -> {

                item(key = "empty") {

                    VitaEmptyState(
                        title = "Aún no tienes registros",
                        message = "Cuando quieras, registra cómo te sientes o cómo descansaste.",
                        icon = VitaIcons.Heart
                    )
                }
            }

            else -> {

                items(
                    items = recentRecords,
                    key = { record -> record.id }
                ) { record ->

                    WellbeingRecordRow(
                        record = record
                    )
                }
            }
        }

        item(key = "history") {

            VitaOutlinedButton(
                text = "Ver historial",
                enabled = !uiState.isBusy,
                onClick = onOpenHistory,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "privacy") {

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

                Row(
                    modifier = Modifier.padding(
                        VitaDimensions.spaceMedium
                    ),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
                ) {

                    VitaIcon(
                        imageVector = VitaIcons.Shield,
                        contentDescription = null,
                        tint = colors.blue,
                        size = VitaDimensions.iconSmall
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceExtraSmall
                        )
                    ) {

                        Text(
                            text = "Tu información personal",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )

                        Text(
                            text = "Los registros se almacenan localmente. Esta sección no realiza diagnósticos ni evaluaciones de salud.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WellbeingRecordRow(
    record: WellbeingRecord
) {

    val title = record.mood?.label
        ?: record.restQuality?.label
        ?: "Registro de bienestar"

    val subtitle = listOfNotNull(
        record.restQuality?.label?.takeIf {
            record.mood != null
        },
        relativeDayLabel(record.recordedAtMillis)
    ).joinToString(" · ")

    VitaListRow(
        title = title,
        subtitle = subtitle,
        leadingIcon = moodIcon(record.mood),
        trailingIcon = null
    )
}

@Preview(
    name = "Bienestar - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun WellbeingStartLightPreview() {

    WellbeingStartPreview(darkTheme = false)
}

@Preview(
    name = "Bienestar - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun WellbeingStartDarkPreview() {

    WellbeingStartPreview(darkTheme = true)
}

@Composable
private fun WellbeingStartPreview(
    darkTheme: Boolean
) {

    val now = remember {
        System.currentTimeMillis()
    }

    val previewState = remember(now) {

        WellbeingUiState(
            records = listOf(
                WellbeingRecord(
                    id = 1L,
                    mood = MoodType.CALM,
                    restQuality = RestQuality.RESTED,
                    recordedAtMillis = now
                ),
                WellbeingRecord(
                    id = 2L,
                    mood = MoodType.NEUTRAL,
                    restQuality = RestQuality.MIXED,
                    recordedAtMillis = now - 86_400_000L * 3
                )
            ),
            isLoading = false
        )
    }

    VitaTrackTheme(darkTheme = darkTheme) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            WellbeingStartScreen(
                uiState = previewState,
                onCreate = {},
                onRetry = {},
                onClearSuccessMessage = {},
                onOpenHistory = {}
            )
        }
    }
}
