package com.amaro.vitatrack.data.local.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface DataManagementDao {

    // CONSULTAS DE CANTIDAD

    @Query(
        "SELECT COUNT(*) FROM activity_records"
    )
    suspend fun countActivities(): Int

    @Query(
        "SELECT COUNT(*) FROM exercise_sessions"
    )
    suspend fun countSessions(): Int

    @Query(
        "SELECT COUNT(*) FROM wellbeing_records"
    )
    suspend fun countWellbeing(): Int

    @Query(
        "SELECT COUNT(*) FROM weight_records"
    )
    suspend fun countWeight(): Int

    @Query(
        "SELECT COUNT(*) FROM exercise_routines"
    )
    suspend fun countRoutines(): Int

    // ELIMINACIÓN POR CATEGORÍAS

    @Query(
        "DELETE FROM activity_records"
    )
    suspend fun deleteActivities(): Int

    @Query(
        "DELETE FROM exercise_sessions"
    )
    suspend fun deleteSessions(): Int

    @Query(
        "DELETE FROM wellbeing_records"
    )
    suspend fun deleteWellbeing(): Int

    @Query(
        "DELETE FROM weight_records"
    )
    suspend fun deleteWeight(): Int

    @Query(
        "DELETE FROM exercise_routines"
    )
    suspend fun deleteRoutines(): Int
}