package com.amaro.vitatrack.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader

@Composable
fun ProfileScreen(
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    themeError: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(VitaDimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {
        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineLarge
        )

        VitaSectionHeader(
            title = "Apariencia"
        )

        VitaCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Modo oscuro",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (darkMode) {
                            "Activado"
                        } else {
                            "Desactivado"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = darkMode,
                    onCheckedChange = onThemeChange
                )
            }
        }

        themeError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        VitaOutlinedButton(
            text = "Volver al inicio",
            onClick = onBack
        )
    }
}