package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory

interface ExerciseRepository {

    fun getAll(): List<Exercise>

    fun getById(
        id: String
    ): Exercise?

    fun getByCategory(
        category: ExerciseCategory
    ): List<Exercise>
}