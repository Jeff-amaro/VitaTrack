package com.amaro.vitatrack.feature.routines.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.ExerciseRoutine

@Composable
fun DeleteRoutineDialog(
    routine: ExerciseRoutine,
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
                text = "¿Eliminar rutina?",
                style =
                    MaterialTheme.typography.titleLarge
            )
        },

        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                Text(
                    text = "Se eliminará la rutina \"${routine.name}\".",
                    style =
                        MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Los ejercicios del catálogo y tus favoritos no se eliminarán.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Esta acción no se puede deshacer.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                errorMessage?.let { error ->

                    Text(
                        text = error,
                        color =
                            MaterialTheme.colorScheme.error,
                        style =
                            MaterialTheme.typography.bodySmall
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