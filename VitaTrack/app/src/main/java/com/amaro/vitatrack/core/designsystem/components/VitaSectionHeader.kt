package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val fontScale = LocalDensity.current.fontScale
    val hasAction = actionText != null && onActionClick != null

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val useVerticalLayout =
            maxWidth < 280.dp || fontScale >= 1.3f

        if (hasAction && useVerticalLayout) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceExtraSmall
                )
            ) {
                SectionTitle(title = title)
                SectionAction(
                    text = requireNotNull(actionText),
                    onClick = requireNotNull(onActionClick)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle(
                    title = title,
                    modifier = Modifier.weight(1f)
                )
                if (hasAction) {
                    SectionAction(
                        text = requireNotNull(actionText),
                        onClick = requireNotNull(onActionClick)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title.uppercase(),
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = VitaTheme.colors.textPrimary
    )
}

@Composable
private fun SectionAction(
    text: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 40.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = VitaTheme.colors.blue
        )
    }
}
