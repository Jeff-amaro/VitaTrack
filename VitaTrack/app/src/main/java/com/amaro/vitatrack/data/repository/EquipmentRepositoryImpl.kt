package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.catalog.EquipmentCatalog
import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseMaterial
import com.amaro.vitatrack.domain.repository.EquipmentRepository
import com.amaro.vitatrack.domain.repository.ExerciseRepository

class EquipmentRepositoryImpl(

    private val exerciseRepository:
    ExerciseRepository

) : EquipmentRepository {

    override fun getAll():
            List<EquipmentInfo> {

        return EquipmentCatalog.getAll()
    }

    override fun getByEquipment(
        equipment: ExerciseMaterial
    ): EquipmentInfo? {

        return EquipmentCatalog.getByEquipment(
            equipment
        )
    }

    override fun getByCategory(
        category: EquipmentCategory
    ): List<EquipmentInfo> {

        return EquipmentCatalog.getByCategory(
            category
        )
    }

    override fun getRelatedExercises(
        equipment: ExerciseMaterial
    ): List<Exercise> {

        return exerciseRepository.getAll()

            .filter { exercise ->

                exercise.material == equipment
            }

            .distinctBy { exercise ->

                exercise.id
            }

            .sortedBy { exercise ->

                exercise.name
            }
    }

    override fun getExercisesWithoutEquipment():
            List<Exercise> {

        return exerciseRepository.getAll()

            .filter { exercise ->

                !exercise.requiresEquipment
            }

            .distinctBy { exercise ->

                exercise.id
            }

            .sortedBy { exercise ->

                exercise.name
            }
    }

    override fun getRelatedExerciseCount(
        equipment: ExerciseMaterial
    ): Int {

        return getRelatedExercises(
            equipment
        ).size
    }
}