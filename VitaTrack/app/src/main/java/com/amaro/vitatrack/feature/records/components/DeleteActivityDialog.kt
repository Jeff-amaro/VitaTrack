package com.amaro.vitatrack.feature.records.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.ActivityRecord

@Composable
fun DeleteActivityDialog(
    activity: ActivityRecord,
    isDeleting: Boolean,
    errorMessage: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(

        onDismissRequest = {
            if (!isDeleting) {
                onDismiss()
            }
        },

        title = {
            Text(
                text = "¿Eliminar actividad?",
                style = MaterialTheme.typography.titleLarge
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                Text(
                    text = "Se eliminará la actividad \"${activity.title}\".",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                errorMessage?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onConfirm,
                enabled = !isDeleting
            ) {

                Text(
                    text = if (isDeleting) {
                        "Eliminando..."
                    } else {
                        "Eliminar"
                    },
                    color = if (isDeleting) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting
            ) {
                Text("Cancelar")
            }
        },

        containerColor =
            MaterialTheme.colorScheme.surface,

        properties = DialogProperties(
            dismissOnBackPress = !isDeleting,
            dismissOnClickOutside = !isDeleting
        )
    )
}