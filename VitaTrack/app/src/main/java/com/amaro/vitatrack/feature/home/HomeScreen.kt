package com.amaro.vitatrack.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    darkMode: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {},
    themeError: String? = null,
    viewModel: HomeViewModel = viewModel()
) {

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    var testText by rememberSaveable {
        mutableStateOf("")
    }

    var message by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(VitaDimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = uiState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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

        VitaSectionHeader(
            title = "Componentes UI"
        )

        VitaCard {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                VitaTextField(
                    value = testText,
                    onValueChange = {
                        testText = it
                    },
                    label = "Nombre",
                    placeholder = "Escribe una actividad"
                )

                VitaButton(
                    text = "Probar componente",
                    enabled = testText.isNotBlank(),
                    onClick = {
                        message = "Actividad: $testText"
                    }
                )

                VitaOutlinedButton(
                    text = "Limpiar",
                    onClick = {
                        testText = ""
                        message = ""
                    }
                )

                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}