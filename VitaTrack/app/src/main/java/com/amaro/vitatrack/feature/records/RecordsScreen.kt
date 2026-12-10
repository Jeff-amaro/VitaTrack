package com.amaro.vitatrack.feature.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton

@Composable
fun RecordsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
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
            text = "Mis registros",
            style = MaterialTheme.typography.headlineLarge
        )

        VitaCard {
            Text(
                text = "Bienestar personal",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Descanso, hidratación, diario y registros personales.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        VitaOutlinedButton(
            text = "Volver al inicio",
            onClick = onBack
        )
    }
}