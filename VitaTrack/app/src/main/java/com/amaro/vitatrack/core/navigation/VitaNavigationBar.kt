package com.amaro.vitatrack.core.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun VitaNavigationBar(
    currentRoute: String?,
    onDestinationClick: (VitaDestination) -> Unit
) {
    Column {

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant
        )

        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            VitaDestination.entries.forEach { destination ->

                val selected =
                    currentRoute == destination.route

                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        onDestinationClick(destination)
                    },
                    icon = {
                        VitaNavigationIcon(
                            destination = destination
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor =
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor =
                            MaterialTheme.colorScheme.primary,
                        indicatorColor =
                            MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor =
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun VitaNavigationIcon(
    destination: VitaDestination
) {
    val color = LocalContentColor.current

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {
        val unit = size.minDimension / 24f

        val stroke = Stroke(
            width = 1.8f * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        fun trace(vararg points: Pair<Int, Int>) {
            val path = Path().apply {

                moveTo(
                    points.first().first * unit,
                    points.first().second * unit
                )

                points.drop(1).forEach { point ->
                    lineTo(
                        point.first * unit,
                        point.second * unit
                    )
                }
            }

            drawPath(
                path = path,
                color = color,
                style = stroke
            )
        }

        when (destination) {

            VitaDestination.HOME -> {
                trace(
                    3 to 11, 12 to 3, 21 to 11
                )
                trace(
                    5 to 10, 5 to 21,
                    10 to 21, 10 to 15,
                    14 to 15, 14 to 21,
                    19 to 21, 19 to 10
                )
            }

            VitaDestination.TRAINING -> {
                trace(2 to 10, 2 to 14)
                trace(5 to 7, 5 to 17)
                trace(8 to 12, 16 to 12)
                trace(8 to 7, 8 to 17)
                trace(16 to 7, 16 to 17)
                trace(19 to 7, 19 to 17)
                trace(22 to 10, 22 to 14)
                trace(5 to 7, 8 to 7)
                trace(5 to 17, 8 to 17)
                trace(16 to 7, 19 to 7)
                trace(16 to 17, 19 to 17)
            }

            VitaDestination.RECORDS -> {
                trace(
                    8 to 4, 5 to 4,
                    5 to 21, 19 to 21,
                    19 to 4, 16 to 4
                )
                trace(
                    8 to 2, 16 to 2,
                    16 to 6, 8 to 6,
                    8 to 2
                )
                trace(8 to 10, 16 to 10)
                trace(8 to 14, 16 to 14)
                trace(8 to 18, 13 to 18)
            }

            VitaDestination.ANALYTICS -> {
                trace(
                    3 to 3, 3 to 21, 22 to 21
                )
                trace(7 to 17, 7 to 12)
                trace(12 to 17, 12 to 8)
                trace(17 to 17, 17 to 4)
            }

            VitaDestination.PROFILE -> {
                drawCircle(
                    color = color,
                    radius = 4 * unit,
                    center = Offset(
                        12 * unit,
                        7 * unit
                    ),
                    style = stroke
                )

                val path = Path().apply {
                    moveTo(4 * unit, 21 * unit)

                    cubicTo(
                        4 * unit, 12 * unit,
                        20 * unit, 12 * unit,
                        20 * unit, 21 * unit
                    )
                }

                drawPath(
                    path = path,
                    color = color,
                    style = stroke
                )
            }
        }
    }
}