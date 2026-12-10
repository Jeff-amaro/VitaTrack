package com.amaro.vitatrack.feature.records.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.ActivityRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityRecordCard(
    activity: ActivityRecord,
    isEditing: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formattedDate = remember(
        activity.recordedAtMillis
    ) {

        val formatter = SimpleDateFormat(
            "dd MMM yyyy · HH:mm",
            Locale.forLanguageTag("es-PE")
        )

        formatter.format(
            Date(activity.recordedAtMillis)
        )
    }

    VitaCard(
        modifier = modifier
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                ActivityTypeIcon(
                    type = activity.type
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceExtraSmall
                        )
                ) {

                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = activity.type.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (activity.notes.isNotBlank()) {

                Text(
                    text = activity.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onEdit,
                    enabled = canEdit
                ) {

                    Text(
                        text = if (isEditing) {
                            "Editando..."
                        } else {
                            "Editar"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                TextButton(
                    onClick = onDelete,
                    enabled = canDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {

                    Text(
                        text = "Eliminar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}