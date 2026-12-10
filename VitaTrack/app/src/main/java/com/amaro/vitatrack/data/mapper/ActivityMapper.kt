package com.amaro.vitatrack.data.mapper

import com.amaro.vitatrack.data.local.entity.ActivityEntity
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType

fun ActivityEntity.toDomain(): ActivityRecord {

    val activityType = ActivityType.entries
        .firstOrNull { it.name == type }
        ?: ActivityType.OTHER

    return ActivityRecord(
        id = id,
        title = title,
        type = activityType,
        recordedAtMillis = recordedAtMillis,
        durationMinutes = durationMinutes,
        notes = notes
    )
}

fun ActivityRecord.toEntity(): ActivityEntity {

    return ActivityEntity(
        id = id,
        title = title,
        type = type.name,
        recordedAtMillis = recordedAtMillis,
        durationMinutes = durationMinutes,
        notes = notes
    )
}