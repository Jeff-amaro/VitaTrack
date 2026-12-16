package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.amaro.vitatrack.data.local.entity.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightRecordDao {

    @Query(
        """
        SELECT * FROM weight_records
        ORDER BY recorded_at DESC, id DESC
        """
    )
    fun observeAll(): Flow<List<WeightRecordEntity>>

    @Query(
        """
        SELECT * FROM weight_records
        WHERE id = :id
        LIMIT 1
        """
    )
    fun observeById(
        id: Long
    ): Flow<WeightRecordEntity?>

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    suspend fun insert(
        record: WeightRecordEntity
    ): Long

    @Update
    suspend fun update(
        record: WeightRecordEntity
    ): Int

    @Query(
        """
        DELETE FROM weight_records
        WHERE id = :id
        """
    )
    suspend fun deleteById(
        id: Long
    ): Int
}
