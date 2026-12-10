package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.amaro.vitatrack.data.local.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {

    @Query(
        """
        SELECT * FROM activity_records
        ORDER BY recorded_at DESC, id DESC
        """
    )
    fun observeAll(): Flow<List<ActivityEntity>>

    @Query(
        """
        SELECT * FROM activity_records
        WHERE id = :id
        LIMIT 1
        """
    )
    fun observeById(
        id: Long
    ): Flow<ActivityEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(
        activity: ActivityEntity
    ): Long

    @Update
    suspend fun update(
        activity: ActivityEntity
    )

    @Query(
        """
        DELETE FROM activity_records
        WHERE id = :id
        """
    )
    suspend fun deleteById(
        id: Long
    )
}