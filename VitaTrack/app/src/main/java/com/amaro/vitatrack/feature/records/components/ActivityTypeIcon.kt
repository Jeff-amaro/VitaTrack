package com.amaro.vitatrack.feature.records.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.domain.model.ActivityType

@Composable
fun ActivityTypeIcon(
    type: ActivityType,
    modifier: Modifier = Modifier
) {

    val containerColor =
        MaterialTheme.colorScheme.primaryContainer

    val iconColor =
        MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = modifier
            .size(48.dp)
            .background(
                color = containerColor,
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.size(26.dp)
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
                    color = iconColor,
                    style = stroke
                )
            }

            fun circle(
                x: Int,
                y: Int,
                radius: Float
            ) {

                drawCircle(
                    color = iconColor,
                    radius = radius * unit,
                    center = Offset(
                        x * unit,
                        y * unit
                    ),
                    style = stroke
                )
            }

            when (type) {

                ActivityType.STRENGTH -> {

                    trace(2 to 10, 2 to 14)

                    trace(
                        5 to 7, 8 to 7,
                        8 to 17, 5 to 17,
                        5 to 7
                    )

                    trace(8 to 12, 16 to 12)

                    trace(
                        16 to 7, 19 to 7,
                        19 to 17, 16 to 17,
                        16 to 7
                    )

                    trace(22 to 10, 22 to 14)
                }

                ActivityType.CARDIO -> {

                    val heart = Path().apply {

                        moveTo(
                            12 * unit,
                            20 * unit
                        )

                        cubicTo(
                            2 * unit, 13 * unit,
                            1 * unit, 8 * unit,
                            5 * unit, 5 * unit
                        )

                        cubicTo(
                            8 * unit, 3 * unit,
                            11 * unit, 5 * unit,
                            12 * unit, 8 * unit
                        )

                        cubicTo(
                            13 * unit, 5 * unit,
                            16 * unit, 3 * unit,
                            19 * unit, 5 * unit
                        )

                        cubicTo(
                            23 * unit, 8 * unit,
                            22 * unit, 13 * unit,
                            12 * unit, 20 * unit
                        )

                        close()
                    }

                    drawPath(
                        path = heart,
                        color = iconColor,
                        style = stroke
                    )
                }

                ActivityType.MOBILITY -> {

                    circle(12, 4, 2f)

                    trace(
                        4 to 8, 12 to 10,
                        20 to 8
                    )

                    trace(12 to 7, 12 to 15)

                    trace(
                        6 to 22, 12 to 15,
                        18 to 22
                    )
                }

                ActivityType.WALKING -> {

                    circle(14, 4, 2f)

                    trace(
                        7 to 12, 12 to 8,
                        15 to 13, 19 to 13
                    )

                    trace(12 to 8, 10 to 15)

                    trace(
                        5 to 22, 10 to 15,
                        16 to 18, 17 to 22
                    )
                }

                ActivityType.STRETCHING -> {

                    circle(12, 4, 2f)

                    trace(
                        3 to 5, 12 to 9,
                        21 to 5
                    )

                    trace(12 to 7, 12 to 15)

                    trace(
                        3 to 21, 12 to 15,
                        21 to 21
                    )
                }

                ActivityType.REST -> {

                    val moon = Path().apply {

                        moveTo(
                            13 * unit,
                            3 * unit
                        )

                        cubicTo(
                            3 * unit, 2 * unit,
                            0f, 15 * unit,
                            8 * unit, 20 * unit
                        )

                        cubicTo(
                            13 * unit, 24 * unit,
                            20 * unit, 19 * unit,
                            21 * unit, 13 * unit
                        )

                        cubicTo(
                            13 * unit, 16 * unit,
                            8 * unit, 8 * unit,
                            13 * unit, 3 * unit
                        )

                        close()
                    }

                    drawPath(
                        path = moon,
                        color = iconColor,
                        style = stroke
                    )
                }

                ActivityType.OTHER -> {

                    trace(
                        2 to 12, 6 to 12,
                        9 to 5, 14 to 19,
                        17 to 12, 22 to 12
                    )
                }
            }
        }
    }
}