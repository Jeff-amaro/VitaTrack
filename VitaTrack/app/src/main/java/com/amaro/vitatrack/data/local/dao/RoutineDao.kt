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
import com.amaro.vitatrack.domain.model.RoutineExercise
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

        exercises: List<RoutineExercise>
    ): Long {

        require(routine.id == 0L)

        validateExercises(exercises)

        val routineId =
            insertRoutine(routine)

        val exerciseEntities =
            createExerciseEntities(
                routineId,
                exercises
            )

        insertExercises(exerciseEntities)

        return routineId
    }

    @Transaction
    open suspend fun updateWithExercises(
        routine: RoutineEntity,

        exercises: List<RoutineExercise>
    ) {

        require(routine.id > 0L)

        validateExercises(exercises)

        val updatedRows =
            updateRoutine(routine)

        check(updatedRows == 1) {
            "La rutina no existe"
        }

        deleteExercises(routine.id)

        val exerciseEntities =
            createExerciseEntities(
                routine.id,
                exercises
            )

        insertExercises(exerciseEntities)
    }

    private fun validateExercises(
        exercises: List<RoutineExercise>
    ) {

        require(exercises.isNotEmpty())

        require(
            exercises.none {
                it.exerciseId.isBlank()
            }
        )

        require(
            exercises.size ==
                    exercises.map { it.exerciseId }
                        .toSet()
                        .size
        )
    }

    private fun createExerciseEntities(
        routineId: Long,

        exercises: List<RoutineExercise>
    ): List<RoutineExerciseEntity> {

        return exercises.mapIndexed {
                index, exercise ->

            RoutineExerciseEntity(

                routineId = routineId,

                exerciseId = exercise.exerciseId,

                position = index,

                sets = exercise.sets,

                reps = exercise.reps
            )
        }
    }
}
