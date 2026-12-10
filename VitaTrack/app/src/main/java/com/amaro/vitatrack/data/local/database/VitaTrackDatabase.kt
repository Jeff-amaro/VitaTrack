package com.amaro.vitatrack.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.amaro.vitatrack.data.local.dao.ActivityDao
import com.amaro.vitatrack.data.local.dao.RoutineDao
import com.amaro.vitatrack.data.local.entity.ActivityEntity
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity

@Database(

    entities = [

        ActivityEntity::class,

        RoutineEntity::class,

        RoutineExerciseEntity::class
    ],

    version = 2,

    exportSchema = true
)
abstract class VitaTrackDatabase :
    RoomDatabase() {

    abstract fun activityDao():
            ActivityDao

    abstract fun routineDao():
            RoutineDao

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
                        DatabaseMigrations.MIGRATION_1_2
                    )
                    .build()

                    .also { database ->

                        INSTANCE = database
                    }
            }
        }
    }
}