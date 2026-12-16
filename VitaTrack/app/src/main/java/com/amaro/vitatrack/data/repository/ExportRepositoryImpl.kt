package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.domain.model.ExportActivity
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportRequest
import com.amaro.vitatrack.domain.model.ExportRoutine
import com.amaro.vitatrack.domain.model.ExportSession
import com.amaro.vitatrack.domain.model.ExportSnapshot
import com.amaro.vitatrack.domain.model.ExportWeight
import com.amaro.vitatrack.domain.model.ExportWellbeing
import com.amaro.vitatrack.domain.repository.ActivityRepository
import com.amaro.vitatrack.domain.repository.ExportRepository
import com.amaro.vitatrack.domain.repository.RoutineRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import com.amaro.vitatrack.domain.repository.WeightRepository
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import kotlinx.coroutines.flow.first

class ExportRepositoryImpl(

    private val activityRepository:
    ActivityRepository,

    private val sessionRepository:
    SessionRepository,

    private val wellbeingRepository:
    WellbeingRepository,

    private val weightRepository:
    WeightRepository,

    private val routineRepository:
    RoutineRepository,

    private val nowProvider: () -> Long = {
        System.currentTimeMillis()
    }

) : ExportRepository {

    override suspend fun collectRecords(
        request: ExportRequest
    ): ExportSnapshot {

        require(request.isValid) {
            request.validationError
                ?: "Configuración de exportación no válida"
        }

        val selectedRequest = request.copy(
            categories = request.categories.toSet()
        )

        val includeNotes =
            selectedRequest.includeNotes

        val activities =
            if (
                selectedRequest.isSelected(
                    ExportCategory.ACTIVITIES
                )
            ) {

                collectActivities(includeNotes)

            } else {

                emptyList()
            }

        val sessions =
            if (
                selectedRequest.isSelected(
                    ExportCategory.SESSIONS
                )
            ) {

                collectSessions(includeNotes)

            } else {

                emptyList()
            }

        val wellbeing =
            if (
                selectedRequest.isSelected(
                    ExportCategory.WELLBEING
                )
            ) {

                collectWellbeing(includeNotes)

            } else {

                emptyList()
            }

        val weights =
            if (
                selectedRequest.isSelected(
                    ExportCategory.WEIGHT
                )
            ) {

                collectWeight(includeNotes)

            } else {

                emptyList()
            }

        val routines =
            if (
                selectedRequest.isSelected(
                    ExportCategory.ROUTINES
                )
            ) {

                collectRoutines(includeNotes)

            } else {

                emptyList()
            }

        return ExportSnapshot(

            request = selectedRequest,

            exportedAtMillis = nowProvider(),

            activities = activities,

            sessions = sessions,

            wellbeing = wellbeing,

            weights = weights,

            routines = routines
        )
    }

    private suspend fun collectActivities(
        includeNotes: Boolean
    ): List<ExportActivity> {

        return activityRepository
            .observeAll()
            .first()
            .map { activity ->

                ExportActivity(

                    id = activity.id,

                    title = activity.title,

                    type = activity.type.name,

                    recordedAtMillis =
                        activity.recordedAtMillis,

                    durationMinutes =
                        activity.durationMinutes,

                    notes = if (includeNotes) {
                        activity.notes
                    } else {
                        null
                    }
                )
            }
            .sortedWith(
                compareByDescending<ExportActivity> {
                    it.recordedAtMillis
                }.thenByDescending {
                    it.id
                }
            )
    }

    private suspend fun collectSessions(
        includeNotes: Boolean
    ): List<ExportSession> {

        return sessionRepository
            .observeAll()
            .first()
            .map { session ->

                ExportSession(

                    id = session.id,

                    title = session.title,

                    sourceRoutineId =
                        session.sourceRoutineId,

                    exerciseIds =
                        session.exerciseIds.toList(),

                    recordedAtMillis =
                        session.recordedAtMillis,

                    durationMinutes =
                        session.durationMinutes,

                    notes = if (includeNotes) {
                        session.notes
                    } else {
                        null
                    }
                )
            }
            .sortedWith(
                compareByDescending<ExportSession> {
                    it.recordedAtMillis
                }.thenByDescending {
                    it.id
                }
            )
    }

    private suspend fun collectWellbeing(
        includeNotes: Boolean
    ): List<ExportWellbeing> {

        return wellbeingRepository
            .observeAll()
            .first()
            .map { record ->

                ExportWellbeing(

                    id = record.id,

                    mood = record.mood?.name,

                    restQuality =
                        record.restQuality?.name,

                    recordedAtMillis =
                        record.recordedAtMillis,

                    notes = if (includeNotes) {
                        record.notes
                    } else {
                        null
                    }
                )
            }
            .sortedWith(
                compareByDescending<ExportWellbeing> {
                    it.recordedAtMillis
                }.thenByDescending {
                    it.id
                }
            )
    }

    private suspend fun collectWeight(
        includeNotes: Boolean
    ): List<ExportWeight> {

        return weightRepository
            .observeAll()
            .first()
            .map { record ->

                ExportWeight(

                    id = record.id,

                    weightKg = record.weightKg,

                    recordedAtMillis =
                        record.recordedAtMillis,

                    notes = if (includeNotes) {
                        record.notes
                    } else {
                        null
                    }
                )
            }
            .sortedWith(
                compareByDescending<ExportWeight> {
                    it.recordedAtMillis
                }.thenByDescending {
                    it.id
                }
            )
    }

    private suspend fun collectRoutines(
        includeNotes: Boolean
    ): List<ExportRoutine> {

        return routineRepository
            .observeAll()
            .first()
            .map { routine ->

                ExportRoutine(

                    id = routine.id,

                    name = routine.name,

                    description = if (includeNotes) {
                        routine.description
                    } else {
                        null
                    },

                    exerciseIds =
                        routine.exerciseIds.toList(),

                    createdAtMillis =
                        routine.createdAtMillis,

                    updatedAtMillis =
                        routine.updatedAtMillis
                )
            }
            .sortedWith(
                compareByDescending<ExportRoutine> {
                    it.updatedAtMillis
                }.thenByDescending {
                    it.id
                }
            )
    }
}