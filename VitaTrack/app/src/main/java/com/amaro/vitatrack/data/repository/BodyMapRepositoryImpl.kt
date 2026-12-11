package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.catalog.BodyRegionCatalog
import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.BodyRegionInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.repository.BodyMapRepository
import com.amaro.vitatrack.domain.repository.ExerciseRepository

class BodyMapRepositoryImpl(

    private val exerciseRepository:
    ExerciseRepository

) : BodyMapRepository {

    override fun getAll():
            List<BodyRegionInfo> {

        return BodyRegionCatalog.getAll()
    }

    override fun getByRegion(
        region: BodyRegion
    ): BodyRegionInfo? {

        return BodyRegionCatalog.getByRegion(
            region
        )
    }

    override fun getByView(
        view: BodyMapView
    ): List<BodyRegionInfo> {

        return BodyRegionCatalog.getByView(
            view
        )
    }

    override fun getRelatedExercises(
        region: BodyRegion
    ): List<Exercise> {

        return exerciseRepository.getAll()

            .filter { exercise ->

                region in exercise.bodyRegions
            }

            .distinctBy { exercise ->

                exercise.id
            }

            .sortedBy { exercise ->

                exercise.name
            }
    }
}