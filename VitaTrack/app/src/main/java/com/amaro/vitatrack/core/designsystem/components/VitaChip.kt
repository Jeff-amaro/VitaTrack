package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = VitaTheme.colors

    Surface(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 36.dp),
        shape = RoundedCornerShape(VitaDimensions.radiusChip),
        color = if (selected) colors.blue else colors.card,
        contentColor = if (selected) colors.onBlue else colors.textPrimary,
        border = BorderStroke(
            width = VitaDimensions.hairline,
            color = if (selected) colors.blue else colors.line
        )
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = VitaDimensions.spaceMedium,
                vertical = VitaDimensions.spaceSmall
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VitaTag(
    text: String,
    modifier: Modifier = Modifier,
    tint: Color = VitaTheme.colors.blue,
    background: Color = VitaTheme.colors.blueSoft
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(VitaDimensions.radiusSmall))
            .background(background)
            .padding(
                horizontal = VitaDimensions.spaceSmall,
                vertical = 4.dp
            )
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
fun VitaSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(VitaDimensions.radiusLarge)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(VitaDimensions.hairline, colors.line, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            val contentAlpha = if (enabled) 1f else 0.5f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) colors.blue.copy(alpha = if (enabled) 1f else 0.5f) else Color.Transparent
                    )
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.Tab,
                        onClick = { onSelected(index) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.onBlue.copy(alpha = contentAlpha) else colors.textPrimary.copy(alpha = contentAlpha),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(
                        horizontal = VitaDimensions.spaceExtraSmall,
                        vertical = VitaDimensions.spaceSmall
                    )
                )
            }
        }
    }
}
