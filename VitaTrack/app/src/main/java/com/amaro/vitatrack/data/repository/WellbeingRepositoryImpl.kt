package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.dao.WellbeingDao
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WellbeingRepositoryImpl(

    private val wellbeingDao: WellbeingDao

) : WellbeingRepository {

    override fun observeAll():
            Flow<List<WellbeingRecord>> {

        return wellbeingDao
            .observeAll()
            .map { records ->

                records.map { record ->

                    record.toDomain()
                }
            }
    }

    override fun observeById(
        id: Long
    ): Flow<WellbeingRecord?> {

        return wellbeingDao
            .observeById(id)
            .map { record ->

                record?.toDomain()
            }
    }

    override suspend fun insert(
        record: WellbeingRecord
    ): Long {

        require(record.id == 0L) {

            "El registro ya tiene un identificador"
        }

        return wellbeingDao.insert(

            record.toEntity()
        )
    }

    override suspend fun update(
        record: WellbeingRecord
    ) {

        require(record.id > 0L) {

            "El identificador del registro no es válido"
        }

        val updatedRows =
            wellbeingDao.update(
                record.toEntity()
            )

        check(updatedRows == 1) {

            "El registro de bienestar no existe"
        }
    }

    override suspend fun deleteById(
        id: Long
    ) {

        require(id > 0L) {

            "El identificador del registro no es válido"
        }

        val deletedRows =
            wellbeingDao.deleteById(id)

        check(deletedRows == 1) {

            "El registro de bienestar no existe"
        }
    }
}