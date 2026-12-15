package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = VitaTheme.colors

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = VitaDimensions.buttonHeight),
        shape = RoundedCornerShape(VitaDimensions.radiusMedium),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.buttonPrimary,
            contentColor = colors.onButtonPrimary,
            disabledContainerColor = colors.buttonPrimary.copy(alpha = 0.38f),
            disabledContentColor = colors.onButtonPrimary.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(
            horizontal = VitaDimensions.spaceLarge,
            vertical = VitaDimensions.spaceSmall
        )
    ) {
        ButtonContent(
            text = text,
            leadingIcon = leadingIcon
        )
    }
}

@Composable
fun VitaOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = VitaTheme.colors

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = VitaDimensions.buttonHeight),
        shape = RoundedCornerShape(VitaDimensions.radiusMedium),
        border = BorderStroke(
            width = VitaDimensions.hairline,
            color = if (enabled) colors.line else colors.line.copy(alpha = 0.6f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.card,
            contentColor = colors.textPrimary,
            disabledContainerColor = colors.card,
            disabledContentColor = colors.textSecondary.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(
            horizontal = VitaDimensions.spaceLarge,
            vertical = VitaDimensions.spaceSmall
        )
    ) {
        ButtonContent(
            text = text,
            leadingIcon = leadingIcon
        )
    }
}

@Composable
fun VitaDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = VitaTheme.colors

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = VitaDimensions.buttonHeight),
        shape = RoundedCornerShape(VitaDimensions.radiusMedium),
        border = BorderStroke(
            width = VitaDimensions.hairline,
            color = colors.grana.copy(alpha = if (enabled) 1f else 0.5f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.card,
            contentColor = colors.grana,
            disabledContentColor = colors.grana.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(
            horizontal = VitaDimensions.spaceLarge,
            vertical = VitaDimensions.spaceSmall
        )
    ) {
        ButtonContent(
            text = text,
            leadingIcon = null
        )
    }
}

@Composable
fun VitaSmallTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = VitaTheme.colors.blue
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 40.dp),
        contentPadding = PaddingValues(
            horizontal = VitaDimensions.spaceMedium,
            vertical = VitaDimensions.spaceExtraSmall
        ),
        colors = ButtonDefaults.textButtonColors(
            contentColor = color,
            disabledContentColor = color.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun VitaIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = VitaTheme.colors.textPrimary,
    icon: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled
    ) {
        CompositionLocalProvider(
            LocalContentColor provides tint,
            content = icon
        )
    }
}

@Composable
private fun ButtonContent(
    text: String,
    leadingIcon: (@Composable () -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
    ) {
        leadingIcon?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
