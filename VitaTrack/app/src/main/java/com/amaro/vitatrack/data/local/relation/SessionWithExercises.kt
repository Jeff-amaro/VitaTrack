package com.amaro.vitatrack.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.entity.SessionExerciseEntity

data class SessionWithExercises(

    @Embedded
    val session: SessionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "session_id"
    )
    val exercises: List<SessionExerciseEntity>

) {

    val orderedExerciseIds: List<String>
        get() = exercises
            .sortedBy { it.position }
            .map { it.exerciseId }
}