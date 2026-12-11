package com.amaro.vitatrack

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.feature.bodymap.components.BodyMapCanvas
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BodyMapCanvasTest {

    @get:Rule
    val composeRule =
        createComposeRule()

    @Test
    fun canvas_detectsFrontRegionAndIgnoresOutsideTouches() {

        var selectedRegion: BodyRegion? =
            null

        var selectionCount = 0

        composeRule.setContent {

            VitaTrackTheme {

                Box(
                    modifier =
                        Modifier.width(240.dp)
                ) {

                    BodyMapCanvas(

                        view = BodyMapView.FRONT,

                        selectedRegion = null,

                        availableRegions =
                            BodyRegion.entries.toSet(),

                        onRegionSelected = { region ->

                            selectedRegion = region

                            selectionCount++
                        }
                    )
                }
            }
        }

        val canvas =
            composeRule.onNodeWithContentDescription(
                label = "Mapa anatómico.",
                substring = true
            )

        // Pulsación en la zona central del pecho.

        canvas.performTouchInput {

            click(
                Offset(
                    x = width * 0.5f,
                    y = height * (100f / 330f)
                )
            )
        }

        composeRule.runOnIdle {

            assertEquals(
                BodyRegion.CHEST,
                selectedRegion
            )

            assertEquals(
                1,
                selectionCount
            )
        }

        // Pulsación fuera de las regiones.

        canvas.performTouchInput {

            click(
                Offset(
                    x = width * 0.05f,
                    y = height * 0.05f
                )
            )
        }

        composeRule.runOnIdle {

            assertEquals(
                BodyRegion.CHEST,
                selectedRegion
            )

            assertEquals(
                1,
                selectionCount
            )
        }
    }

    @Test
    fun canvas_detectsBackAndRespectsAvailableRegions() {

        var selectedRegion: BodyRegion? =
            null

        var selectionCount = 0

        composeRule.setContent {

            VitaTrackTheme {

                Box(
                    modifier =
                        Modifier.width(240.dp)
                ) {

                    BodyMapCanvas(

                        view = BodyMapView.BACK,

                        selectedRegion = null,

                        availableRegions = setOf(
                            BodyRegion.BACK
                        ),

                        onRegionSelected = { region ->

                            selectedRegion = region

                            selectionCount++
                        }
                    )
                }
            }
        }

        val canvas =
            composeRule.onNodeWithContentDescription(
                label = "Mapa anatómico.",
                substring = true
            )

        // Pulsación sobre la espalda.

        canvas.performTouchInput {

            click(
                Offset(
                    x = width * 0.5f,
                    y = height * (135f / 330f)
                )
            )
        }

        composeRule.runOnIdle {

            assertEquals(
                BodyRegion.BACK,
                selectedRegion
            )

            assertEquals(
                1,
                selectionCount
            )
        }

        // Pulsación sobre una región no habilitada.

        canvas.performTouchInput {

            click(
                Offset(
                    x = width * (80f / 240f),
                    y = height * (88f / 330f)
                )
            )
        }

        composeRule.runOnIdle {

            assertEquals(
                BodyRegion.BACK,
                selectedRegion
            )

            assertEquals(
                1,
                selectionCount
            )
        }
    }
}