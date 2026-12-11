package com.amaro.vitatrack.domain.model

enum class BodyMapView(
    val label: String
) {

    FRONT("Vista anterior"),

    BACK("Vista posterior")
}

data class BodyRegionInfo(

    val region: BodyRegion,

    val description: String,

    val muscleNames: List<String>,

    val generalFunction: String,

    val availableViews: Set<BodyMapView>

) {

    init {

        require(description.isNotBlank()) {

            "La descripción es obligatoria"
        }

        require(generalFunction.isNotBlank()) {

            "La función general es obligatoria"
        }

        require(availableViews.isNotEmpty()) {

            "Debe existir al menos una vista"
        }

        require(
            muscleNames.all {
                it.isNotBlank()
            }
        ) {

            "Los nombres musculares no pueden estar vacíos"
        }

        require(
            muscleNames.distinct().size ==
                    muscleNames.size
        ) {

            "No se permiten nombres musculares duplicados"
        }

        require(
            region == BodyRegion.FULL_BODY ||
                    muscleNames.isNotEmpty()
        ) {

            "La región debe tener información muscular"
        }
    }

    val title: String
        get() = region.label

    val hasMuscleInformation: Boolean
        get() = muscleNames.isNotEmpty()

    val muscleCount: Int
        get() = muscleNames.size

    fun isVisibleIn(
        view: BodyMapView
    ): Boolean {

        return view in availableViews
    }
}