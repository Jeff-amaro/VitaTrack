package com.amaro.vitatrack.data.mapper

import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord

fun WellbeingEntity.toDomain():
        WellbeingRecord {

    val moodType = mood?.let { value ->

        MoodType.entries.firstOrNull {

            it.name == value

        } ?: error(
            "Estado de ánimo almacenado no reconocido"
        )
    }

    val restType = restQuality?.let { value ->

        RestQuality.entries.firstOrNull {

            it.name == value

        } ?: error(
            "Tipo de descanso almacenado no reconocido"
        )
    }

    return WellbeingRecord(

        id = id,

        mood = moodType,

        restQuality = restType,

        notes = notes,

        recordedAtMillis =
            recordedAtMillis
    )
}

fun WellbeingRecord.toEntity():
        WellbeingEntity {

    return WellbeingEntity(

        id = id,

        mood = mood?.name,

        restQuality = restQuality?.name,

        notes = notes,

        recordedAtMillis =
            recordedAtMillis
    )
}