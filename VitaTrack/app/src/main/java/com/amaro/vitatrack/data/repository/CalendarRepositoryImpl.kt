package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.repository.ActivityRepository
import com.amaro.vitatrack.domain.repository.CalendarRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class CalendarRepositoryImpl(

    private val activityRepository:
    ActivityRepository,

    private val sessionRepository:
    SessionRepository,

    private val wellbeingRepository:
    WellbeingRepository

) : CalendarRepository {

    override fun observeAll():
            Flow<List<CalendarEntry>> {

        return combine(

            activityRepository.observeAll(),

            sessionRepository.observeAll(),

            wellbeingRepository.observeAll()

        ) { activities, sessions, wellbeingRecords ->

            val entries = buildList<CalendarEntry> {

                activities.forEach { activity ->

                    add(
                        CalendarEntry.Activity(
                            record = activity
                        )
                    )
                }

                sessions.forEach { session ->

                    add(
                        CalendarEntry.Session(
                            record = session
                        )
                    )
                }

                wellbeingRecords.forEach { record ->

                    add(
                        CalendarEntry.Wellbeing(
                            record = record
                        )
                    )
                }
            }

            entries.sortedWith(

                compareByDescending<CalendarEntry> {

                    it.recordedAtMillis

                }.thenBy {

                    it.type.ordinal

                }.thenByDescending {

                    it.id
                }
            )

        }.distinctUntilChanged()
    }
}