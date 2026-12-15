package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = VitaTheme.colors.textPrimary,
    contentAlignment: Alignment.Horizontal = Alignment.Start
) {
    val colors = VitaTheme.colors

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(VitaDimensions.radiusLarge),
        color = colors.card,
        border = BorderStroke(VitaDimensions.hairline, colors.line)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = VitaDimensions.spaceMedium,
                vertical = VitaDimensions.spaceMedium
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = contentAlignment
        ) {
            Text(
                text = value,
                style = VitaTextStyles.metricNumber,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VitaSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar"
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(VitaDimensions.radiusMedium)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.card,
        border = BorderStroke(VitaDimensions.hairline, colors.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = VitaDimensions.inputHeight)
                .padding(horizontal = VitaDimensions.spaceMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
        ) {
            VitaIcon(
                imageVector = VitaIcons.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                size = VitaDimensions.iconMedium
            )
            Box(
                modifier = Modifier.weight(1f)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textPrimary
                    ),
                    cursorBrush = SolidColor(colors.blue)
                )
            }
            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    VitaIcon(
                        imageVector = VitaIcons.Close,
                        contentDescription = "Limpiar búsqueda",
                        tint = colors.textSecondary,
                        size = VitaDimensions.iconSmall
                    )
                }
            }
        }
    }
}

@Composable
fun VitaSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingText: String? = null
) {
    val colors = VitaTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
    ) {
        if (leadingIcon != null) {
            VitaIconBadge(
                icon = leadingIcon,
                tint = colors.blue,
                background = colors.blueSoft
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            } else if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onBlue,
                checkedTrackColor = colors.blue,
                checkedBorderColor = colors.blue,
                uncheckedThumbColor = colors.background,
                uncheckedTrackColor = colors.card,
                uncheckedBorderColor = colors.textSecondary,
                disabledCheckedTrackColor = colors.blue.copy(alpha = 0.4f),
                disabledUncheckedTrackColor = colors.card
            )
        )
    }
}

@Composable
fun VitaEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector = VitaIcons.Info,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = VitaTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(VitaDimensions.spaceExtraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(colors.blueSoft, RoundedCornerShape(VitaDimensions.radiusLarge)),
            contentAlignment = Alignment.Center
        ) {
            VitaIcon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.blue,
                size = VitaDimensions.iconHero
            )
        }
        Text(
            text = title,
            style = VitaTextStyles.sectionTitle,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (actionText != null && onActionClick != null) {
            VitaButton(
                text = actionText,
                onClick = onActionClick,
                modifier = Modifier.padding(top = VitaDimensions.spaceSmall)
            )
        }
    }
}
