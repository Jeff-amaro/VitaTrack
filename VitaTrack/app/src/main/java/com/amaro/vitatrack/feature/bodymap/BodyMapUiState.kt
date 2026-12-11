package com.amaro.vitatrack.feature.bodymap

import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.BodyRegionInfo
import com.amaro.vitatrack.domain.model.Exercise

data class BodyMapUiState(

    val regions: List<BodyRegionInfo> =
        emptyList(),

    val selectedView: BodyMapView =
        BodyMapView.FRONT,

    val selectedRegion: BodyRegion? =
        BodyRegion.SHOULDERS,

    val relatedExercises: List<Exercise> =
        emptyList(),

    val isLoading: Boolean = true,

    val loadError: String? = null

) {

    val availableRegions: List<BodyRegionInfo>
        get() {

            if (!isReady) {

                return emptyList()
            }

            return regions.filter { region ->

                region.isVisibleIn(
                    selectedView
                )
            }
        }

    val selectedRegionInfo: BodyRegionInfo?
        get() {

            return availableRegions
                .firstOrNull { info ->

                    info.region == selectedRegion
                }
        }

    val isReady: Boolean
        get() = !isLoading &&
                loadError == null

    val hasError: Boolean
        get() = loadError != null

    val isEmpty: Boolean
        get() = isReady &&
                availableRegions.isEmpty()

    val hasSelectedRegion: Boolean
        get() = selectedRegionInfo != null

    val hasRelatedExercises: Boolean
        get() = isReady &&
                hasSelectedRegion &&
                relatedExercises.isNotEmpty()

    val isRelatedExercisesEmpty: Boolean
        get() = isReady &&
                hasSelectedRegion &&
                relatedExercises.isEmpty()

    val canRetry: Boolean
        get() = !isLoading &&
                hasError

    fun isViewSelected(
        view: BodyMapView
    ): Boolean {

        return selectedView == view
    }

    fun isRegionSelected(
        region: BodyRegion
    ): Boolean {

        return selectedRegionInfo?.region ==
                region
    }

    fun isRegionAvailable(
        region: BodyRegion
    ): Boolean {

        return availableRegions.any { info ->

            info.region == region
        }
    }

    fun findRelatedExercise(
        exerciseId: String
    ): Exercise? {

        if (!isReady || !hasSelectedRegion) {

            return null
        }

        return relatedExercises.firstOrNull {

            it.id == exerciseId
        }
    }
}