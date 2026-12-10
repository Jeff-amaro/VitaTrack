package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.entity.SessionExerciseEntity
import com.amaro.vitatrack.data.local.relation.SessionWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SessionDao {

    @Transaction
    @Query(
        """
        SELECT * FROM exercise_sessions
        ORDER BY recorded_at DESC, id DESC
        """
    )
    abstract fun observeAll():
            Flow<List<SessionWithExercises>>

    @Transaction
    @Query(
        """
        SELECT * FROM exercise_sessions
        WHERE id = :id
        LIMIT 1
        """
    )
    abstract fun observeById(
        id: Long
    ): Flow<SessionWithExercises?>

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    abstract suspend fun insertSession(
        session: SessionEntity
    ): Long

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    abstract suspend fun insertExercises(
        exercises: List<SessionExerciseEntity>
    )

    @Update
    abstract suspend fun updateSession(
        session: SessionEntity
    ): Int

    @Query(
        """
        DELETE FROM session_exercises
        WHERE session_id = :sessionId
        """
    )
    abstract suspend fun deleteExercises(
        sessionId: Long
    )

    @Query(
        """
        DELETE FROM exercise_sessions
        WHERE id = :id
        """
    )
    abstract suspend fun deleteById(
        id: Long
    ): Int

    @Transaction
    open suspend fun insertWithExercises(
        session: SessionEntity,
        exerciseIds: List<String>
    ): Long {

        require(session.id == 0L)

        validateExerciseIds(exerciseIds)

        val sessionId =
            insertSession(session)

        insertExercises(
            createExerciseEntities(
                sessionId,
                exerciseIds
            )
        )

        return sessionId
    }

    @Transaction
    open suspend fun updateWithExercises(
        session: SessionEntity,
        exerciseIds: List<String>
    ) {

        require(session.id > 0L)

        validateExerciseIds(exerciseIds)

        val updatedRows =
            updateSession(session)

        check(updatedRows == 1) {
            "La sesión no existe"
        }

        deleteExercises(session.id)

        insertExercises(
            createExerciseEntities(
                session.id,
                exerciseIds
            )
        )
    }

    private fun validateExerciseIds(
        exerciseIds: List<String>
    ) {

        require(exerciseIds.isNotEmpty())

        require(
            exerciseIds.none {
                it.isBlank()
            }
        )

        require(
            exerciseIds.size ==
                    exerciseIds.toSet().size
        )
    }

    private fun createExerciseEntities(
        sessionId: Long,
        exerciseIds: List<String>
    ): List<SessionExerciseEntity> {

        return exerciseIds.mapIndexed {
                index, exerciseId ->

            SessionExerciseEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                position = index
            )
        }
    }
}