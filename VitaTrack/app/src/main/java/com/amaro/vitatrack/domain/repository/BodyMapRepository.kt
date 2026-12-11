package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.BodyRegionInfo
import com.amaro.vitatrack.domain.model.Exercise

interface BodyMapRepository {

    fun getAll(): List<BodyRegionInfo>

    fun getByRegion(
        region: BodyRegion
    ): BodyRegionInfo?

    fun getByView(
        view: BodyMapView
    ): List<BodyRegionInfo>

    fun getRelatedExercises(
        region: BodyRegion
    ): List<Exercise>
}