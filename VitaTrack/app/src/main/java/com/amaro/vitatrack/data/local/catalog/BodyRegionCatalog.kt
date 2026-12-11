package com.amaro.vitatrack.data.local.catalog

import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.BodyRegionInfo

object BodyRegionCatalog {

    private val bothViews = setOf(

        BodyMapView.FRONT,

        BodyMapView.BACK
    )

    private val regions: List<BodyRegionInfo> =
        listOf(

            // HOMBROS

            BodyRegionInfo(

                region = BodyRegion.SHOULDERS,

                description =
                    "Región que conecta los brazos con el tronco.",

                muscleNames = listOf(
                    "Deltoides",
                    "Supraespinoso",
                    "Infraespinoso",
                    "Redondo menor",
                    "Subescapular"
                ),

                generalFunction =
                    "Participa en la movilidad y estabilidad de la articulación del hombro.",

                availableViews = bothViews
            ),

            // BRAZOS

            BodyRegionInfo(

                region = BodyRegion.ARMS,

                description =
                    "Región de las extremidades superiores que comprende los brazos y antebrazos.",

                muscleNames = listOf(
                    "Bíceps braquial",
                    "Tríceps braquial",
                    "Braquial",
                    "Flexores del antebrazo",
                    "Extensores del antebrazo"
                ),

                generalFunction =
                    "Participa en los movimientos del codo, la muñeca y las manos.",

                availableViews = bothViews
            ),

            // PECHO

            BodyRegionInfo(

                region = BodyRegion.CHEST,

                description =
                    "Región anterior del tórax.",

                muscleNames = listOf(
                    "Pectoral mayor",
                    "Pectoral menor"
                ),

                generalFunction =
                    "Sus músculos intervienen en diversos movimientos del brazo y la cintura escapular.",

                availableViews = setOf(
                    BodyMapView.FRONT
                )
            ),

            // ESPALDA

            BodyRegionInfo(

                region = BodyRegion.BACK,

                description =
                    "Región posterior del tronco.",

                muscleNames = listOf(
                    "Trapecio",
                    "Dorsal ancho",
                    "Romboides",
                    "Erectores espinales"
                ),

                generalFunction =
                    "Participa en los movimientos de los hombros, el tronco y el mantenimiento de la postura.",

                availableViews = setOf(
                    BodyMapView.BACK
                )
            ),

            // ZONA CENTRAL

            BodyRegionInfo(

                region = BodyRegion.CORE,

                description =
                    "Conjunto de estructuras musculares que participan en la estabilidad del tronco. El mapa representa de forma simplificada su zona anterior.",

                muscleNames = listOf(
                    "Recto abdominal",
                    "Oblicuo externo",
                    "Oblicuo interno",
                    "Transverso abdominal",
                    "Multífidos"
                ),

                generalFunction =
                    "Participa en la estabilidad del tronco, la respiración y diferentes movimientos corporales.",

                availableViews = setOf(
                    BodyMapView.FRONT
                )
            ),

            // CADERAS

            BodyRegionInfo(

                region = BodyRegion.HIPS,

                description =
                    "Región que relaciona la pelvis con las extremidades inferiores.",

                muscleNames = listOf(
                    "Glúteo mayor",
                    "Glúteo medio",
                    "Glúteo menor",
                    "Iliopsoas"
                ),

                generalFunction =
                    "Participa en la movilidad de la cadera y la estabilidad de la pelvis.",

                availableViews = bothViews
            ),

            // PIERNAS

            BodyRegionInfo(

                region = BodyRegion.LEGS,

                description =
                    "Región de las extremidades inferiores que incluye los muslos y la parte inferior de las piernas.",

                muscleNames = listOf(
                    "Cuádriceps",
                    "Isquiotibiales",
                    "Gastrocnemios",
                    "Sóleo",
                    "Tibial anterior"
                ),

                generalFunction =
                    "Participa en los desplazamientos, el equilibrio y los movimientos de las extremidades inferiores.",

                availableViews = bothViews
            ),

            // CUERPO COMPLETO

            BodyRegionInfo(

                region = BodyRegion.FULL_BODY,

                description =
                    "Representación general de la coordinación entre diferentes regiones corporales.",

                muscleNames = emptyList(),

                generalFunction =
                    "Integra la participación de distintos músculos y articulaciones en los movimientos cotidianos.",

                availableViews = bothViews
            )
        )

    fun getAll(): List<BodyRegionInfo> {

        return regions.toList()
    }

    fun getByRegion(
        region: BodyRegion
    ): BodyRegionInfo? {

        return regions.firstOrNull {

            it.region == region
        }
    }

    fun getByView(
        view: BodyMapView
    ): List<BodyRegionInfo> {

        return regions.filter {

            it.isVisibleIn(view)
        }
    }
}