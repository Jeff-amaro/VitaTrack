package com.amaro.vitatrack.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    val MIGRATION_1_2 =
        object : Migration(1, 2) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `exercise_routines` (

                        `id` INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,

                        `name` TEXT NOT NULL,

                        `description` TEXT NOT NULL,

                        `created_at` INTEGER NOT NULL,

                        `updated_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `routine_exercises` (

                        `routine_id` INTEGER NOT NULL,

                        `exercise_id` TEXT NOT NULL,

                        `position` INTEGER NOT NULL,

                        PRIMARY KEY(
                            `routine_id`,
                            `exercise_id`
                        ),

                        FOREIGN KEY(`routine_id`)
                            REFERENCES
                            `exercise_routines`(`id`)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    `index_routine_exercises_routine_id_position`

                    ON `routine_exercises` (
                        `routine_id`,
                        `position`
                    )
                    """.trimIndent()
                )
            }
        }
}