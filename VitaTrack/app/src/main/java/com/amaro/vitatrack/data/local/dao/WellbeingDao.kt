package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WellbeingDao {

    @Query(
        """
        SELECT * FROM wellbeing_records
        ORDER BY recorded_at DESC, id DESC
        """
    )
    fun observeAll():
            Flow<List<WellbeingEntity>>

    @Query(
        """
        SELECT * FROM wellbeing_records
        WHERE id = :id
        LIMIT 1
        """
    )
    fun observeById(
        id: Long
    ): Flow<WellbeingEntity?>

    @Insert(
        onConflict = OnConflictStrategy.ABORT
    )
    suspend fun insert(
        record: WellbeingEntity
    ): Long

    @Update
    suspend fun update(
        record: WellbeingEntity
    ): Int

    @Query(
        """
        DELETE FROM wellbeing_records
        WHERE id = :id
        """
    )
    suspend fun deleteById(
        id: Long
    ): Int
}