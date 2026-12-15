package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = VitaTheme.colors.blue,
    background: Color = VitaTheme.colors.blueSoft,
    size: Int = 44
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        VitaIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            size = if (size >= 40) VitaDimensions.iconMedium else VitaDimensions.iconSmall
        )
    }
}

@Composable
fun VitaListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = VitaTheme.colors.blue,
    leadingBackground: Color = VitaTheme.colors.blueSoft,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingText: String? = null,
    trailingTextColor: Color = VitaTheme.colors.textSecondary,
    trailingIcon: ImageVector? = VitaIcons.ChevronRight,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    containerColor: Color = VitaTheme.colors.card
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(VitaDimensions.radiusLarge)
    val rowModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = rowModifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(VitaDimensions.hairline, colors.line)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = VitaDimensions.spaceMedium,
                vertical = VitaDimensions.spaceMedium
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
        ) {
            when {
                leadingContent != null -> leadingContent()
                leadingIcon != null -> VitaIconBadge(
                    icon = leadingIcon,
                    tint = leadingTint,
                    background = leadingBackground
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = trailingTextColor,
                    maxLines = 1
                )
            }

            if (trailingContent != null) {
                trailingContent()
            } else if (trailingIcon != null && onClick != null) {
                VitaIcon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    size = VitaDimensions.iconMedium
                )
            }
        }
    }
}
