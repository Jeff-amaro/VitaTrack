package com.amaro.vitatrack.data.mapper

import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.relation.SessionWithExercises
import com.amaro.vitatrack.domain.model.ExerciseSession

fun SessionWithExercises.toDomain():
        ExerciseSession {

    return ExerciseSession(

        id = session.id,

        title = session.title,

        sourceRoutineId =
            session.sourceRoutineId,

        exerciseIds =
            orderedExerciseIds,

        recordedAtMillis =
            session.recordedAtMillis,

        durationMinutes =
            session.durationMinutes,

        notes = session.notes
    )
}

fun ExerciseSession.toEntity():
        SessionEntity {

    return SessionEntity(

        id = id,

        title = title,

        sourceRoutineId =
            sourceRoutineId,

        recordedAtMillis =
            recordedAtMillis,

        durationMinutes =
            durationMinutes,

        notes = notes
    )
}