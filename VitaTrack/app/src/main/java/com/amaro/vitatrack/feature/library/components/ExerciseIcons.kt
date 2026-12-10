package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.domain.model.ExerciseCategory

@Composable
fun ExerciseCategoryIcon(
    category: ExerciseCategory,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme

    val containerColor = when (category) {

        ExerciseCategory.CARDIO,
        ExerciseCategory.BALANCE ->
            colors.secondaryContainer

        else ->
            colors.primaryContainer
    }

    val iconColor = when (category) {

        ExerciseCategory.CARDIO,
        ExerciseCategory.BALANCE ->
            colors.onSecondaryContainer

        else ->
            colors.onPrimaryContainer
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .background(
                color = containerColor,
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.size(28.dp)
        ) {

            val unit = size.minDimension / 24f

            val stroke = Stroke(
                width = 1.8f * unit,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            fun trace(
                vararg points: Pair<Int, Int>
            ) {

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

            when (category) {

                ExerciseCategory.STRENGTH -> {

                    trace(2 to 9, 2 to 15)

                    trace(
                        5 to 6,
                        8 to 6,
                        8 to 18,
                        5 to 18,
                        5 to 6
                    )

                    trace(8 to 12, 16 to 12)

                    trace(
                        16 to 6,
                        19 to 6,
                        19 to 18,
                        16 to 18,
                        16 to 6
                    )

                    trace(22 to 9, 22 to 15)
                }

                ExerciseCategory.CARDIO -> {

                    val heart = Path().apply {

                        moveTo(
                            12 * unit,
                            21 * unit
                        )

                        cubicTo(
                            2 * unit, 14 * unit,
                            0f, 8 * unit,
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
                            24 * unit, 8 * unit,
                            22 * unit, 14 * unit,
                            12 * unit, 21 * unit
                        )

                        close()
                    }

                    drawPath(
                        path = heart,
                        color = iconColor,
                        style = stroke
                    )
                }

                ExerciseCategory.MOBILITY -> {

                    circle(12, 4, 2f)

                    trace(
                        3 to 9,
                        12 to 11,
                        21 to 9
                    )

                    trace(
                        12 to 7,
                        12 to 16
                    )

                    trace(
                        6 to 22,
                        12 to 16,
                        18 to 22
                    )
                }

                ExerciseCategory.STRETCHING -> {

                    circle(12, 4, 2f)

                    trace(
                        3 to 4,
                        12 to 9,
                        21 to 4
                    )

                    trace(
                        12 to 7,
                        12 to 15
                    )

                    trace(
                        3 to 21,
                        12 to 15,
                        21 to 21
                    )
                }

                ExerciseCategory.BALANCE -> {

                    trace(
                        12 to 3,
                        12 to 21
                    )

                    trace(
                        3 to 7,
                        21 to 7
                    )

                    trace(
                        7 to 21,
                        17 to 21
                    )

                    trace(
                        3 to 7,
                        1 to 15,
                        7 to 15,
                        3 to 7
                    )

                    trace(
                        21 to 7,
                        17 to 15,
                        23 to 15,
                        21 to 7
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseFavoriteButton(
    isFavorite: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val iconColor = if (enabled) {

        MaterialTheme.colorScheme.primary

    } else {

        MaterialTheme.colorScheme.onSurface
            .copy(alpha = 0.38f)
    }

    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = {
            onClick()
        },
        enabled = enabled,
        modifier = modifier.semantics {

            contentDescription =
                if (isFavorite) {

                    "Quitar de favoritos"

                } else {

                    "Guardar en favoritos"
                }
        }
    ) {

        Canvas(
            modifier = Modifier.size(24.dp)
        ) {

            val unit = size.minDimension / 24f

            val heart = Path().apply {

                moveTo(
                    12 * unit,
                    21 * unit
                )

                cubicTo(
                    2 * unit, 14 * unit,
                    0f, 8 * unit,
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
                    24 * unit, 8 * unit,
                    22 * unit, 14 * unit,
                    12 * unit, 21 * unit
                )

                close()
            }

            if (isFavorite) {

                drawPath(
                    path = heart,
                    color = iconColor
                )

            } else {

                drawPath(
                    path = heart,
                    color = iconColor,
                    style = Stroke(
                        width = 1.8f * unit,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}