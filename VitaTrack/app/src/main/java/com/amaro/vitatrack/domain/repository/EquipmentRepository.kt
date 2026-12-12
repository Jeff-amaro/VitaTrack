package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseEquipment

interface EquipmentRepository {

    fun getAll(): List<EquipmentInfo>

    fun getByEquipment(
        equipment: ExerciseEquipment
    ): EquipmentInfo?

    fun getByCategory(
        category: EquipmentCategory
    ): List<EquipmentInfo>

    fun getRelatedExercises(
        equipment: ExerciseEquipment
    ): List<Exercise>

    fun getExercisesWithoutEquipment():
            List<Exercise>

    fun getRelatedExerciseCount(
        equipment: ExerciseEquipment
    ): Int
}