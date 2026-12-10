package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity
import com.amaro.vitatrack.data.local.relation.RoutineWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RoutineDao {

    @Transaction
    @Query(
        """
        SELECT * FROM exercise_routines
        ORDER BY updated_at DESC, id DESC
        """
    )
    abstract fun observeAll():
            Flow<List<RoutineWithExercises>>

    @Transaction
    @Query(
        """
        SELECT * FROM exercise_routines
        WHERE id = :id
        LIMIT 1
        """
    )
    abstract fun observeById(
        id: Long
    ): Flow<RoutineWithExercises?>

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    abstract suspend fun insertRoutine(
        routine: RoutineEntity
    ): Long

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    abstract suspend fun insertExercises(
        exercises: List<RoutineExerciseEntity>
    )

    @Update
    abstract suspend fun updateRoutine(
        routine: RoutineEntity
    ): Int

    @Query(
        """
        DELETE FROM routine_exercises
        WHERE routine_id = :routineId
        """
    )
    abstract suspend fun deleteExercises(
        routineId: Long
    )

    @Query(
        """
        DELETE FROM exercise_routines
        WHERE id = :id
        """
    )
    abstract suspend fun deleteById(
        id: Long
    ): Int

    @Transaction
    open suspend fun insertWithExercises(
        routine: RoutineEntity,

        exerciseIds: List<String>
    ): Long {

        require(routine.id == 0L)

        validateExerciseIds(exerciseIds)

        val routineId =
            insertRoutine(routine)

        val exercises =
            createExerciseEntities(
                routineId,
                exerciseIds
            )

        insertExercises(exercises)

        return routineId
    }

    @Transaction
    open suspend fun updateWithExercises(
        routine: RoutineEntity,

        exerciseIds: List<String>
    ) {

        require(routine.id > 0L)

        validateExerciseIds(exerciseIds)

        val updatedRows =
            updateRoutine(routine)

        check(updatedRows == 1) {
            "La rutina no existe"
        }

        deleteExercises(routine.id)

        val exercises =
            createExerciseEntities(
                routine.id,
                exerciseIds
            )

        insertExercises(exercises)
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
        routineId: Long,

        exerciseIds: List<String>
    ): List<RoutineExerciseEntity> {

        return exerciseIds.mapIndexed {
                index, exerciseId ->

            RoutineExerciseEntity(

                routineId = routineId,

                exerciseId = exerciseId,

                position = index
            )
        }
    }
}