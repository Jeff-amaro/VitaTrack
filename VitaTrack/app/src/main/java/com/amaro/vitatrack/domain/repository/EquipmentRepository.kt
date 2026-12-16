package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseMaterial

interface EquipmentRepository {

    fun getAll(): List<EquipmentInfo>

    fun getByEquipment(
        equipment: ExerciseMaterial
    ): EquipmentInfo?

    fun getByCategory(
        category: EquipmentCategory
    ): List<EquipmentInfo>

    fun getRelatedExercises(
        equipment: ExerciseMaterial
    ): List<Exercise>

    fun getExercisesWithoutEquipment():
            List<Exercise>

    fun getRelatedExerciseCount(
        equipment: ExerciseMaterial
    ): Int
}