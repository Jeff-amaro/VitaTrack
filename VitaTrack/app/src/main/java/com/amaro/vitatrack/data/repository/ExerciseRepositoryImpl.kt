package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.repository.ExerciseRepository

class ExerciseRepositoryImpl : ExerciseRepository {

    override fun getAll(): List<Exercise> {

        return ExerciseCatalog.getAll()
    }

    override fun getById(
        id: String
    ): Exercise? {

        return ExerciseCatalog.getById(id)
    }

    override fun getByCategory(
        category: ExerciseCategory
    ): List<Exercise> {

        return ExerciseCatalog.getByCategory(
            category
        )
    }
}