package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.dao.RoutineDao
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutineRepositoryImpl(

    private val routineDao: RoutineDao,

    private val exerciseRepository:
    ExerciseRepository

) : RoutineRepository {

    override fun observeAll():
            Flow<List<ExerciseRoutine>> {

        return routineDao
            .observeAll()
            .map { routines ->

                routines.map { routine ->

                    routine.toDomain()
                }
            }
    }

    override fun observeById(
        id: Long
    ): Flow<ExerciseRoutine?> {

        return routineDao
            .observeById(id)
            .map { routine ->

                routine?.toDomain()
            }
    }

    override suspend fun insert(
        routine: ExerciseRoutine
    ): Long {

        require(routine.id == 0L) {
            "La rutina ya tiene un identificador"
        }

        validateExercises(
            routine.exerciseIds
        )

        return routineDao.insertWithExercises(

            routine = routine.toEntity(),

            exerciseIds = routine.exerciseIds
        )
    }

    override suspend fun update(
        routine: ExerciseRoutine
    ) {

        require(routine.id > 0L) {
            "El identificador de la rutina no es válido"
        }

        validateExercises(
            routine.exerciseIds
        )

        routineDao.updateWithExercises(

            routine = routine.toEntity(),

            exerciseIds = routine.exerciseIds
        )
    }

    override suspend fun deleteById(
        id: Long
    ) {

        require(id > 0L) {
            "El identificador de la rutina no es válido"
        }

        val deletedRows =
            routineDao.deleteById(id)

        check(deletedRows == 1) {
            "La rutina no existe"
        }
    }

    private fun validateExercises(
        exerciseIds: List<String>
    ) {

        val availableIds =
            exerciseRepository.getAll()
                .map { exercise ->

                    exercise.id
                }
                .toSet()

        require(
            exerciseIds.all { exerciseId ->

                exerciseId in availableIds
            }
        ) {
            "La rutina contiene ejercicios que no existen en el catálogo"
        }
    }
}