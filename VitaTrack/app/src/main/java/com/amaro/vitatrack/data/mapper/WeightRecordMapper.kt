package com.amaro.vitatrack.data.mapper

import com.amaro.vitatrack.data.local.entity.WeightRecordEntity
import com.amaro.vitatrack.domain.model.WeightRecord

fun WeightRecordEntity.toDomain(): WeightRecord {

    return WeightRecord(
        id = id,
        weightKg = weightKg,
        recordedAtMillis = recordedAtMillis,
        notes = notes
    )
}

fun WeightRecord.toEntity(): WeightRecordEntity {

    return WeightRecordEntity(
        id = id,
        weightKg = weightKg,
        recordedAtMillis = recordedAtMillis,
        notes = notes
    )
}
