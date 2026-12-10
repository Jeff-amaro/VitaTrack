package com.amaro.vitatrack.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.amaro.vitatrack.data.local.dao.ActivityDao
import com.amaro.vitatrack.data.local.entity.ActivityEntity

@Database(
    entities = [
        ActivityEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VitaTrackDatabase : RoomDatabase() {

    abstract fun activityDao(): ActivityDao

    companion object {

        private const val DATABASE_NAME =
            "vitatrack.db"

        @Volatile
        private var INSTANCE: VitaTrackDatabase? = null

        fun getInstance(
            context: Context
        ): VitaTrackDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitaTrackDatabase::class.java,
                    DATABASE_NAME
                )
                    .build()
                    .also { database ->
                        INSTANCE = database
                    }
            }
        }
    }
}