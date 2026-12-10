package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.entity.ActivityEntity
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityMapperTest {

    @Test
    fun mapper_convertsDomainAndEntityCorrectly() {

        val activity = ActivityRecord(
            id = 1L,
            title = "Caminata de prueba",
            type = ActivityType.WALKING,
            recordedAtMillis = 1700000000000L,
            durationMinutes = 20,
            notes = "Registro de prueba"
        )

        val entity = activity.toEntity()

        assertEquals("WALKING", entity.type)
        assertEquals(activity.title, entity.title)
        assertEquals(activity.id, entity.id)

        val result = entity.toDomain()

        assertEquals(activity, result)
    }

    @Test
    fun mapper_unknownTypeReturnsOther() {

        val entity = ActivityEntity(
            id = 1L,
            title = "Actividad de prueba",
            type = "UNKNOWN",
            recordedAtMillis = 1700000000000L
        )

        val result = entity.toDomain()

        assertEquals(
            ActivityType.OTHER,
            result.type
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun activity_rejectsBlankTitle() {

        ActivityRecord(
            title = "   ",
            type = ActivityType.OTHER
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun activity_rejectsInvalidDuration() {

        ActivityRecord(
            title = "Actividad de prueba",
            type = ActivityType.OTHER,
            durationMinutes = -5
        )
    }
}