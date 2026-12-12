package com.amaro.vitatrack.feature.equipment.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.domain.model.ExerciseEquipment

@Composable
fun EquipmentIcon(
    equipment: ExerciseEquipment,
    modifier: Modifier = Modifier.size(64.dp)
) {

    val colorScheme =
        MaterialTheme.colorScheme

    val lineColor =
        colorScheme.primary

    val fillColor =
        colorScheme.primary.copy(
            alpha = 0.18f
        )

    Canvas(
        modifier = modifier.background(
            color = colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp)
        )
    ) {

        val scale =
            minOf(size.width, size.height) / 80f

        val originX =
            (size.width - 80f * scale) / 2f

        val originY =
            (size.height - 80f * scale) / 2f

        fun point(
            x: Float,
            y: Float
        ): Offset {

            return Offset(
                originX + x * scale,
                originY + y * scale
            )
        }

        fun line(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float,
            thickness: Float = 2f
        ) {

            drawLine(
                color = lineColor,
                start = point(x1, y1),
                end = point(x2, y2),
                strokeWidth = thickness * scale,
                cap = StrokeCap.Round
            )
        }

        fun rectangle(
            x: Float,
            y: Float,
            width: Float,
            height: Float,
            radius: Float = 3f
        ) {

            drawRoundRect(
                color = fillColor,
                topLeft = point(x, y),
                size = Size(
                    width * scale,
                    height * scale
                ),
                cornerRadius = CornerRadius(
                    radius * scale
                )
            )

            drawRoundRect(
                color = lineColor,
                topLeft = point(x, y),
                size = Size(
                    width * scale,
                    height * scale
                ),
                cornerRadius = CornerRadius(
                    radius * scale
                ),
                style = Stroke(
                    width = 1.8f * scale
                )
            )
        }

        when (equipment) {

            ExerciseEquipment.WALL -> {

                rectangle(
                    x = 12f,
                    y = 12f,
                    width = 56f,
                    height = 56f
                )

                for (row in 1..3) {

                    val y =
                        12f + row * 14f

                    line(
                        12f, y,
                        68f, y
                    )
                }

                for (row in 0..3) {

                    val startY =
                        12f + row * 14f

                    val endY =
                        startY + 14f

                    if (row % 2 == 0) {

                        line(
                            30f, startY,
                            30f, endY
                        )

                        line(
                            50f, startY,
                            50f, endY
                        )

                    } else {

                        line(
                            40f, startY,
                            40f, endY
                        )
                    }
                }
            }

            ExerciseEquipment.CHAIR -> {

                rectangle(
                    x = 24f,
                    y = 10f,
                    width = 32f,
                    height = 27f,
                    radius = 5f
                )

                line(
                    26f, 37f,
                    26f, 46f,
                    3.5f
                )

                line(
                    54f, 37f,
                    54f, 46f,
                    3.5f
                )

                rectangle(
                    x = 18f,
                    y = 44f,
                    width = 44f,
                    height = 10f
                )

                line(
                    25f, 54f,
                    22f, 70f,
                    4f
                )

                line(
                    55f, 54f,
                    58f, 70f,
                    4f
                )
            }

            ExerciseEquipment.MAT -> {

                val matPath =
                    Path().apply {

                        val first =
                            point(12f, 47f)

                        moveTo(
                            first.x,
                            first.y
                        )

                        listOf(
                            point(49f, 15f),
                            point(68f, 31f),
                            point(31f, 63f)
                        ).forEach { position ->

                            lineTo(
                                position.x,
                                position.y
                            )
                        }

                        close()
                    }

                drawPath(
                    path = matPath,
                    color = fillColor
                )

                drawPath(
                    path = matPath,
                    color = lineColor,
                    style = Stroke(
                        width = 2f * scale
                    )
                )

                line(
                    12f, 47f,
                    12f, 53f
                )

                line(
                    12f, 53f,
                    31f, 69f
                )

                line(
                    31f, 63f,
                    31f, 69f
                )

                line(
                    31f, 69f,
                    68f, 37f
                )

                line(
                    68f, 31f,
                    68f, 37f
                )

                line(
                    20f, 49f,
                    51f, 22f,
                    1f
                )

                line(
                    26f, 55f,
                    57f, 28f,
                    1f
                )
            }
        }
    }
}