package com.amaro.vitatrack.feature.wellbeing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.ui.theme.VitaTheme

fun wellbeingMoodIcon(mood: MoodType?): ImageVector = when (mood) {

    MoodType.HAPPY -> com.amaro.vitatrack.core.designsystem.icons.VitaIcons.Smile

    MoodType.CALM -> com.amaro.vitatrack.core.designsystem.icons.VitaIcons.Heart

    MoodType.NEUTRAL -> com.amaro.vitatrack.core.designsystem.icons.VitaIcons.Smile

    MoodType.SAD -> com.amaro.vitatrack.core.designsystem.icons.VitaIcons.Droplet

    MoodType.WORRIED -> com.amaro.vitatrack.core.designsystem.icons.VitaIcons.Activity

    MoodType.OTHER, null ->
        com.amaro.vitatrack.core.designsystem.icons.VitaIcons.StickyNote
}

@Composable
fun WellbeingOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(
            VitaDimensions.radiusMedium
        ),
        color = if (selected) colors.blueSoft else colors.card,
        contentColor = colors.textPrimary,
        border = BorderStroke(
            width = VitaDimensions.hairline,
            color = if (selected) colors.blue else colors.line
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                    horizontal = VitaDimensions.spaceSmall,
                    vertical = VitaDimensions.spaceSmall
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {

            RadioButton(
                selected = selected,
                enabled = enabled,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.blue,
                    unselectedColor = colors.textSecondary,
                    disabledSelectedColor = colors.blue.copy(alpha = 0.38f),
                    disabledUnselectedColor = colors.textSecondary.copy(alpha = 0.38f)
                )
            )

            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    colors.textPrimary
                } else {
                    colors.textSecondary
                }
            )
        }
    }
}

@Composable
fun WellbeingMoodTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val colors = VitaTheme.colors
    val contentColor = if (selected) colors.blue else colors.textPrimary

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = if (selected) colors.blueSoft else colors.card,
        contentColor = contentColor,
        border = BorderStroke(
            width = VitaDimensions.hairline,
            color = if (selected) colors.blue else colors.line
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 69.dp)
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick
                )
                .padding(
                    horizontal = VitaDimensions.spaceExtraSmall,
                    vertical = VitaDimensions.spaceSmall
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceExtraSmall,
                Alignment.CenterVertically
            )
        ) {

            VitaIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    colors.blue
                } else {
                    colors.textSecondary
                },
                size = VitaDimensions.iconMedium
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (enabled) {
                    contentColor
                } else {
                    contentColor.copy(alpha = 0.38f)
                },
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
