package com.amaro.vitatrack.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.amaro.vitatrack.data.local.dao.ActivityDao
import com.amaro.vitatrack.data.local.dao.DataManagementDao
import com.amaro.vitatrack.data.local.dao.RoutineDao
import com.amaro.vitatrack.data.local.dao.SessionDao
import com.amaro.vitatrack.data.local.dao.WeightRecordDao
import com.amaro.vitatrack.data.local.dao.WellbeingDao
import com.amaro.vitatrack.data.local.entity.ActivityEntity
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity
import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.entity.SessionExerciseEntity
import com.amaro.vitatrack.data.local.entity.WeightRecordEntity
import com.amaro.vitatrack.data.local.entity.WellbeingEntity

@Database(
    entities = [
        ActivityEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        SessionEntity::class,
        SessionExerciseEntity::class,
        WellbeingEntity::class,
        WeightRecordEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class VitaTrackDatabase : RoomDatabase() {

    abstract fun activityDao(): ActivityDao

    abstract fun routineDao(): RoutineDao

    abstract fun sessionDao(): SessionDao

    abstract fun wellbeingDao(): WellbeingDao

    abstract fun weightRecordDao(): WeightRecordDao

    abstract fun dataManagementDao(): DataManagementDao

    companion object {

        private const val DATABASE_NAME =
            "vitatrack.db"

        @Volatile
        private var INSTANCE:
                VitaTrackDatabase? = null

        fun getInstance(
            context: Context
        ): VitaTrackDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitaTrackDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(
                        DatabaseMigrations.MIGRATION_1_2,
                        DatabaseMigrations.MIGRATION_2_3,
                        DatabaseMigrations.MIGRATION_3_4,
                        DatabaseMigrations.MIGRATION_4_5,
                        DatabaseMigrations.MIGRATION_5_6
                    )
                    .build()
                    .also { database ->

                        INSTANCE = database
                    }
            }
        }
    }
}