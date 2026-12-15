package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.ui.theme.InterFamily
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTextStyles

@Composable
fun VitaScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = VitaTheme.colors

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title.uppercase(),
            style = VitaTextStyles.screenTitle,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = colors.textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun VitaBackHeader(
    text: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VitaTheme.colors

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(VitaDimensions.radiusSmall))
            .clickable(onClick = onBack)
            .heightIn(min = 48.dp)
            .padding(end = VitaDimensions.spaceMedium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        VitaIcon(
            imageVector = VitaIcons.ArrowLeft,
            contentDescription = "Volver",
            tint = colors.blue,
            size = VitaDimensions.iconMedium
        )
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.blue
        )
    }
}
