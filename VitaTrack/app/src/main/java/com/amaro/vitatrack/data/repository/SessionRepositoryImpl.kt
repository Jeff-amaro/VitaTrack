package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.dao.SessionDao
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull

class SessionRepositoryImpl(

    private val sessionDao: SessionDao,

    private val exerciseRepository:
    ExerciseRepository

) : SessionRepository {

    override fun observeAll():
            Flow<List<ExerciseSession>> {

        return sessionDao
            .observeAll()
            .map { sessions ->

                sessions.map { session ->

                    session.toDomain()
                }
            }
    }

    override fun observeById(
        id: Long
    ): Flow<ExerciseSession?> {

        return sessionDao
            .observeById(id)
            .map { session ->

                session?.toDomain()
            }
    }

    override suspend fun insert(
        session: ExerciseSession
    ): Long {

        require(session.id == 0L) {
            "La sesión ya tiene un identificador"
        }

        validateExercises(
            session.exerciseIds
        )

        return sessionDao.insertWithExercises(

            session = session.toEntity(),

            exerciseIds = session.exerciseIds
        )
    }

    override suspend fun update(
        session: ExerciseSession
    ) {

        require(session.id > 0L) {
            "El identificador de la sesión no es válido"
        }

        val previousSession =
            sessionDao.observeById(session.id)
                .firstOrNull()
                ?: error("La sesión no existe")

        val previousExerciseIds =
            previousSession.orderedExerciseIds.toSet()

        val newExerciseIds =
            session.exerciseIds.filterNot {

                it in previousExerciseIds
            }

        validateExercises(
            newExerciseIds
        )

        sessionDao.updateWithExercises(

            session = session.toEntity(),

            exerciseIds = session.exerciseIds
        )
    }

    override suspend fun deleteById(
        id: Long
    ) {

        require(id > 0L) {
            "El identificador de la sesión no es válido"
        }

        val deletedRows =
            sessionDao.deleteById(id)

        check(deletedRows == 1) {
            "La sesión no existe"
        }
    }

    private fun validateExercises(
        exerciseIds: List<String>
    ) {

        if (exerciseIds.isEmpty()) return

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
            "La sesión contiene ejercicios que no existen en el catálogo"
        }
    }
}