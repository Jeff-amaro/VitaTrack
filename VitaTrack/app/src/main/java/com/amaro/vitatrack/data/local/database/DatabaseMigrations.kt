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

    val MIGRATION_2_3 =
        object : Migration(2, 3) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `exercise_sessions` (
                        `id` INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `source_routine_id` INTEGER,
                        `recorded_at` INTEGER NOT NULL,
                        `duration_minutes` INTEGER,
                        `notes` TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    `index_exercise_sessions_recorded_at`
                    ON `exercise_sessions` (
                        `recorded_at`
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `session_exercises` (
                        `session_id` INTEGER NOT NULL,
                        `exercise_id` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,

                        PRIMARY KEY(
                            `session_id`,
                            `exercise_id`
                        ),

                        FOREIGN KEY(`session_id`)
                            REFERENCES
                            `exercise_sessions`(`id`)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    `index_session_exercises_session_id_position`
                    ON `session_exercises` (
                        `session_id`,
                        `position`
                    )
                    """.trimIndent()
                )
            }
        }

    val MIGRATION_3_4 =
        object : Migration(3, 4) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `wellbeing_records` (
                        `id` INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,
                        `mood` TEXT,
                        `rest_quality` TEXT,
                        `notes` TEXT NOT NULL,
                        `recorded_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    `index_wellbeing_records_recorded_at`
                    ON `wellbeing_records` (
                        `recorded_at`
                    )
                    """.trimIndent()
                )
            }
        }

    val MIGRATION_4_5 =
        object : Migration(4, 5) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    """
                    ALTER TABLE `routine_exercises`
                    ADD COLUMN `sets` INTEGER NOT NULL
                        DEFAULT 3
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    ALTER TABLE `routine_exercises`
                    ADD COLUMN `reps` INTEGER NOT NULL
                        DEFAULT 10
                    """.trimIndent()
                )
            }
        }

    val MIGRATION_5_6 =
        object : Migration(5, 6) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS
                    `weight_records` (
                        `id` INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,
                        `weight_kg` REAL NOT NULL,
                        `recorded_at` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    `index_weight_records_recorded_at`
                    ON `weight_records` (
                        `recorded_at`
                    )
                    """.trimIndent()
                )
            }
        }
}