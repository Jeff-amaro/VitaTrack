package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.dao.WeightRecordDao
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WeightRepositoryImpl(

    private val weightRecordDao: WeightRecordDao

) : WeightRepository {

    override fun observeAll():
            Flow<List<WeightRecord>> {

        return weightRecordDao
            .observeAll()
            .map { records ->

                records.map { record ->

                    record.toDomain()
                }
            }
    }

    override fun observeById(
        id: Long
    ): Flow<WeightRecord?> {

        return weightRecordDao
            .observeById(id)
            .map { record ->

                record?.toDomain()
            }
    }

    override suspend fun insert(
        record: WeightRecord
    ): Long {

        require(record.id == 0L) {

            "El registro ya tiene un identificador"
        }

        return weightRecordDao.insert(
            record.toEntity()
        )
    }

    override suspend fun update(
        record: WeightRecord
    ) {

        require(record.id > 0L) {

            "El identificador del registro no es válido"
        }

        val updatedRows =
            weightRecordDao.update(
                record.toEntity()
            )

        check(updatedRows == 1) {

            "El registro de peso no existe"
        }
    }

    override suspend fun deleteById(
        id: Long
    ) {

        require(id > 0L) {

            "El identificador del registro no es válido"
        }

        val deletedRows =
            weightRecordDao.deleteById(id)

        check(deletedRows == 1) {

            "El registro de peso no existe"
        }
    }
}
