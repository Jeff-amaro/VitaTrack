package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaHeroCard(
    modifier: Modifier = Modifier,
    contentPadding: Int = 20,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(VitaDimensions.radiusExtraLarge)
    val paddingDp = contentPadding.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.hero)
    ) {
        Canvas(
            modifier = Modifier.matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val stripeWidth = w * 0.105f
            val start = w * 0.58f

            clipRect(left = w * 0.52f) {
                drawPath(
                    path = Path().apply {
                        moveTo(start + h * 0.25f, 0f)
                        lineTo(start + h * 0.25f + stripeWidth, 0f)
                        lineTo(start - h * 0.75f + stripeWidth, h)
                        lineTo(start - h * 0.75f, h)
                        close()
                    },
                    color = colors.heroStripeBlue
                )
                drawPath(
                    path = Path().apply {
                        val x = start + stripeWidth + w * 0.035f
                        moveTo(x + h * 0.25f, 0f)
                        lineTo(x + h * 0.25f + stripeWidth, 0f)
                        lineTo(x - h * 0.75f + stripeWidth, h)
                        lineTo(x - h * 0.75f, h)
                        close()
                    },
                    color = colors.heroStripeGrana
                )
                drawPath(
                    path = Path().apply {
                        val x = start + (stripeWidth + w * 0.035f) * 2f
                        moveTo(x + h * 0.25f, 0f)
                        lineTo(x + h * 0.25f + stripeWidth * 0.55f, 0f)
                        lineTo(x - h * 0.75f + stripeWidth * 0.55f, h)
                        lineTo(x - h * 0.75f, h)
                        close()
                    },
                    color = colors.heroStripeBlue.copy(alpha = 0.55f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = VitaDimensions.heroMinHeight)
                .padding(paddingDp),
            content = content
        )
    }
}
