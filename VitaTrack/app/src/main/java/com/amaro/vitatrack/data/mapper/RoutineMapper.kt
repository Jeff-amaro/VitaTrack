package com.amaro.vitatrack.data.mapper

import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.relation.RoutineWithExercises
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.RoutineExercise

fun RoutineWithExercises.toDomain():
        ExerciseRoutine {

    return ExerciseRoutine(

        id = routine.id,

        name = routine.name,

        description = routine.description,

        exercises = orderedExercises.map { exercise ->

            RoutineExercise(
                exerciseId = exercise.exerciseId,
                sets = exercise.sets,
                reps = exercise.reps
            )
        },

        createdAtMillis =
            routine.createdAtMillis,

        updatedAtMillis =
            routine.updatedAtMillis
    )
}

fun ExerciseRoutine.toEntity():
        RoutineEntity {

    return RoutineEntity(

        id = id,

        name = name,

        description = description,

        createdAtMillis =
            createdAtMillis,

        updatedAtMillis =
            updatedAtMillis
    )
}
