package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.dao.ActivityDao
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActivityRepositoryImpl(
    private val activityDao: ActivityDao
) : ActivityRepository {

    override fun observeAll(): Flow<List<ActivityRecord>> {

        return activityDao.observeAll().map { entities ->

            entities.map { entity ->
                entity.toDomain()
            }
        }
    }

    override fun observeById(
        id: Long
    ): Flow<ActivityRecord?> {

        return activityDao.observeById(id).map { entity ->

            entity?.toDomain()
        }
    }

    override suspend fun insert(
        activity: ActivityRecord
    ): Long {

        return activityDao.insert(
            activity.toEntity()
        )
    }

    override suspend fun update(
        activity: ActivityRecord
    ) {

        activityDao.update(
            activity.toEntity()
        )
    }

    override suspend fun deleteById(
        id: Long
    ) {

        activityDao.deleteById(id)
    }
}