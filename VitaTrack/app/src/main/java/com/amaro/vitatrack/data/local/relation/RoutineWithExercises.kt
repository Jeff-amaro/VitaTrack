package com.amaro.vitatrack.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity

data class RoutineWithExercises(

    @Embedded
    val routine: RoutineEntity,

    @Relation(
        parentColumn = "id",

        entityColumn = "routine_id"
    )
    val exercises: List<RoutineExerciseEntity>

) {

    val orderedExercises: List<RoutineExerciseEntity>
        get() = exercises.sortedBy { it.position }

    val orderedExerciseIds: List<String>
        get() = orderedExercises.map { it.exerciseId }
}
