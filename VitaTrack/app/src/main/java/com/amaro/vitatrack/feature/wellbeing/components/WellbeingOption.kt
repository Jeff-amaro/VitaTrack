package com.amaro.vitatrack.feature.wellbeing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.amaro.vitatrack.core.designsystem.VitaDimensions

@Composable
fun WellbeingOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val containerColor = if (selected) {

        MaterialTheme.colorScheme.primaryContainer

    } else {

        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (selected) {

        MaterialTheme.colorScheme.onPrimaryContainer

    } else {

        MaterialTheme.colorScheme.onSurface
    }

    val borderColor = if (selected) {

        MaterialTheme.colorScheme.primary

    } else {

        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(
            VitaDimensions.radiusMedium
        ),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            width = VitaDimensions.spaceExtraSmall / 4,
            color = borderColor
        )
    ) {

        Row(
            modifier = Modifier
                .heightIn(
                    min = VitaDimensions.inputHeight
                )
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick
                )
                .padding(
                    horizontal =
                        VitaDimensions.spaceSmall,
                    vertical =
                        VitaDimensions.spaceSmall
                ),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            RadioButton(
                selected = selected,
                enabled = enabled,
                onClick = null
            )

            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style =
                    MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    contentColor
                } else {
                    contentColor.copy(alpha = 0.38f)
                }
            )
        }
    }
}