package com.amaro.vitatrack.feature.bodymap.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion

private const val MAP_WIDTH = 240f

private const val MAP_HEIGHT = 330f

private data class BodyMapShape(

    val region: BodyRegion,

    val points: List<Offset>
)

@Composable
fun BodyMapCanvas(

    view: BodyMapView,

    selectedRegion: BodyRegion?,

    availableRegions: Set<BodyRegion>,

    onRegionSelected: (BodyRegion) -> Unit,

    modifier: Modifier = Modifier

) {

    val shapes = remember(view) {

        buildBodyShapes(view)
    }

    val currentOnRegionSelected by
    rememberUpdatedState(
        onRegionSelected
    )

    val selectedColor =
        MaterialTheme.colorScheme.primary

    val neutralColor =
        MaterialTheme.colorScheme.surfaceVariant

    val outlineColor =
        MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(
                MAP_WIDTH / MAP_HEIGHT
            )
            .semantics {

                contentDescription =
                    "Mapa anatómico. ${view.label}. " +
                            "Región seleccionada: " +
                            (
                                    selectedRegion?.label
                                        ?: "Ninguna"
                                    ) +
                            ". También puedes utilizar los botones de regiones."
            }
            .pointerInput(
                view,
                availableRegions
            ) {

                detectTapGestures { position ->

                    if (
                        size.width == 0 ||
                        size.height == 0
                    ) {

                        return@detectTapGestures
                    }

                    val normalizedPoint =
                        Offset(
                            x = position.x /
                                    size.width *
                                    MAP_WIDTH,

                            y = position.y /
                                    size.height *
                                    MAP_HEIGHT
                        )

                    val selectedShape =
                        shapes.lastOrNull { shape ->

                            shape.region in
                                    availableRegions &&
                                    containsPoint(
                                        points =
                                            shape.points,
                                        point =
                                            normalizedPoint
                                    )
                        }

                    selectedShape?.let {

                        currentOnRegionSelected(
                            it.region
                        )
                    }
                }
            }
    ) {

        val scaleX =
            size.width / MAP_WIDTH

        val scaleY =
            size.height / MAP_HEIGHT

        fun scaledPoint(
            x: Float,
            y: Float
        ): Offset {

            return Offset(
                x * scaleX,
                y * scaleY
            )
        }

        // Cabeza: elemento de orientación.

        drawOval(

            color = neutralColor,

            topLeft =
                scaledPoint(97f, 7f),

            size = Size(
                46f * scaleX,
                52f * scaleY
            )
        )

        drawOval(

            color = outlineColor,

            topLeft =
                scaledPoint(97f, 7f),

            size = Size(
                46f * scaleX,
                52f * scaleY
            ),

            style = Stroke(
                width = 1.dp.toPx()
            )
        )

        // Cuello: elemento de orientación.

        drawRect(

            color = neutralColor,

            topLeft =
                scaledPoint(108f, 59f),

            size = Size(
                24f * scaleX,
                13f * scaleY
            )
        )

        // Regiones anatómicas.

        shapes.forEach { shape ->

            val highlighted =
                shape.region in availableRegions &&
                        (
                                selectedRegion ==
                                        shape.region ||
                                        selectedRegion ==
                                        BodyRegion.FULL_BODY
                                )

            val path = Path().apply {

                val first =
                    shape.points.first()

                moveTo(
                    first.x * scaleX,
                    first.y * scaleY
                )

                shape.points.drop(1)
                    .forEach { point ->

                        lineTo(
                            point.x * scaleX,
                            point.y * scaleY
                        )
                    }

                close()
            }

            drawPath(

                path = path,

                color = if (highlighted) {

                    selectedColor

                } else {

                    neutralColor
                }
            )

            drawPath(

                path = path,

                color = if (highlighted) {

                    selectedColor

                } else {

                    outlineColor
                },

                style = Stroke(
                    width = 1.dp.toPx()
                )
            )
        }
    }
}

private fun polygon(
    region: BodyRegion,
    vararg coordinates: Float
): BodyMapShape {

    require(
        coordinates.size >= 6 &&
                coordinates.size % 2 == 0
    )

    val points =
        coordinates.toList()
            .chunked(2)
            .map { pair ->

                Offset(
                    x = pair[0],
                    y = pair[1]
                )
            }

    return BodyMapShape(
        region = region,
        points = points
    )
}

private fun buildBodyShapes(
    view: BodyMapView
): List<BodyMapShape> {

    return buildList {

        // Hombro izquierdo.

        add(
            polygon(
                BodyRegion.SHOULDERS,
                104f, 74f,
                84f, 74f,
                70f, 80f,
                64f, 94f,
                69f, 105f,
                88f, 101f,
                96f, 85f
            )
        )

        // Hombro derecho.

        add(
            polygon(
                BodyRegion.SHOULDERS,
                136f, 74f,
                156f, 74f,
                170f, 80f,
                176f, 94f,
                171f, 105f,
                152f, 101f,
                144f, 85f
            )
        )

        // Brazo izquierdo.

        add(
            polygon(
                BodyRegion.ARMS,
                68f, 109f,
                88f, 105f,
                78f, 151f,
                68f, 190f,
                64f, 201f,
                49f, 198f,
                45f, 190f,
                55f, 149f
            )
        )

        // Brazo derecho.

        add(
            polygon(
                BodyRegion.ARMS,
                172f, 109f,
                152f, 105f,
                162f, 151f,
                172f, 190f,
                176f, 201f,
                191f, 198f,
                195f, 190f,
                185f, 149f
            )
        )

        if (view == BodyMapView.FRONT) {

            // Pecho.

            add(
                polygon(
                    BodyRegion.CHEST,
                    100f, 77f,
                    140f, 77f,
                    150f, 105f,
                    142f, 126f,
                    98f, 126f,
                    90f, 105f
                )
            )

            // Zona central.

            add(
                polygon(
                    BodyRegion.CORE,
                    98f, 130f,
                    142f, 130f,
                    148f, 171f,
                    92f, 171f
                )
            )

        } else {

            // Espalda.

            add(
                polygon(
                    BodyRegion.BACK,
                    100f, 77f,
                    140f, 77f,
                    150f, 105f,
                    142f, 130f,
                    148f, 171f,
                    92f, 171f,
                    98f, 130f,
                    90f, 105f
                )
            )
        }

        // Caderas.

        add(
            polygon(
                BodyRegion.HIPS,
                92f, 176f,
                148f, 176f,
                156f, 208f,
                125f, 218f,
                120f, 207f,
                115f, 218f,
                84f, 208f
            )
        )

        // Pierna izquierda.

        add(
            polygon(
                BodyRegion.LEGS,
                84f, 212f,
                114f, 222f,
                116f, 266f,
                110f, 305f,
                84f, 305f,
                81f, 266f
            )
        )

        // Pierna derecha.

        add(
            polygon(
                BodyRegion.LEGS,
                156f, 212f,
                126f, 222f,
                124f, 266f,
                130f, 305f,
                156f, 305f,
                159f, 266f
            )
        )

        // Pie izquierdo.

        add(
            polygon(
                BodyRegion.LEGS,
                84f, 309f,
                110f, 309f,
                110f, 320f,
                75f, 320f
            )
        )

        // Pie derecho.

        add(
            polygon(
                BodyRegion.LEGS,
                130f, 309f,
                156f, 309f,
                165f, 320f,
                130f, 320f
            )
        )
    }
}

private fun containsPoint(
    points: List<Offset>,
    point: Offset
): Boolean {

    var inside = false

    var previousIndex =
        points.lastIndex

    for (index in points.indices) {

        val current =
            points[index]

        val previous =
            points[previousIndex]

        val crossesY =
            (current.y > point.y) !=
                    (previous.y > point.y)

        if (crossesY) {

            val intersectionX =
                (
                        previous.x - current.x
                        ) *
                        (
                                point.y - current.y
                                ) /
                        (
                                previous.y - current.y
                                ) + current.x

            if (point.x < intersectionX) {

                inside = !inside
            }
        }

        previousIndex = index
    }

    return inside
}