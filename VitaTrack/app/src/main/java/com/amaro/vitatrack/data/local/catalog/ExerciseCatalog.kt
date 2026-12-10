package com.amaro.vitatrack.data.local.catalog

import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.model.ExerciseEquipment

object ExerciseCatalog {

    private val exercises: List<Exercise> = listOf(

        // FUERZA

        Exercise(
            id = "strength_001",
            name = "Flexiones en pared",
            category = ExerciseCategory.STRENGTH,
            description = "Ejercicio de fuerza que utiliza una pared como apoyo.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.CHEST,
                BodyRegion.ARMS,
                BodyRegion.SHOULDERS
            ),
            safetyNote = "Utiliza una pared firme y evita movimientos que causen dolor."
        ),

        Exercise(
            id = "strength_002",
            name = "Sentarse y levantarse de una silla",
            category = ExerciseCategory.STRENGTH,
            description = "Movimiento funcional relacionado con las actividades cotidianas.",
            equipment = setOf(
                ExerciseEquipment.CHAIR
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS,
                BodyRegion.HIPS
            ),
            safetyNote = "Utiliza una silla estable que no tenga ruedas."
        ),

        Exercise(
            id = "strength_003",
            name = "Elevación de talones",
            category = ExerciseCategory.STRENGTH,
            description = "Actividad relacionada con la musculatura de las pantorrillas.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS
            ),
            safetyNote = "Utiliza un apoyo estable si lo necesitas."
        ),

        // CARDIO

        Exercise(
            id = "cardio_001",
            name = "Caminata",
            category = ExerciseCategory.CARDIO,
            description = "Actividad de desplazamiento que puede realizarse en espacios adecuados.",
            bodyRegions = setOf(
                BodyRegion.FULL_BODY
            ),
            safetyNote = "Elige un espacio seguro y un ritmo cómodo."
        ),

        Exercise(
            id = "cardio_002",
            name = "Marcha en el sitio",
            category = ExerciseCategory.CARDIO,
            description = "Actividad de movimiento sin desplazamiento por el espacio.",
            bodyRegions = setOf(
                BodyRegion.LEGS,
                BodyRegion.HIPS
            ),
            safetyNote = "Mantén el espacio libre de obstáculos."
        ),

        Exercise(
            id = "cardio_003",
            name = "Pasos laterales",
            category = ExerciseCategory.CARDIO,
            description = "Actividad de desplazamiento lateral y coordinación.",
            bodyRegions = setOf(
                BodyRegion.LEGS,
                BodyRegion.HIPS
            ),
            safetyNote = "Realiza la actividad en una superficie estable."
        ),

        // MOVILIDAD

        Exercise(
            id = "mobility_001",
            name = "Movilidad de hombros",
            category = ExerciseCategory.MOBILITY,
            description = "Actividad de movilidad articular de los hombros.",
            bodyRegions = setOf(
                BodyRegion.SHOULDERS,
                BodyRegion.ARMS
            ),
            safetyNote = "Evita movimientos que produzcan dolor."
        ),

        Exercise(
            id = "mobility_002",
            name = "Movilidad de muñecas",
            category = ExerciseCategory.MOBILITY,
            description = "Actividad relacionada con la movilidad de las muñecas.",
            bodyRegions = setOf(
                BodyRegion.ARMS
            ),
            safetyNote = "No fuerces el rango de movimiento."
        ),

        Exercise(
            id = "mobility_003",
            name = "Movilidad de tobillos",
            category = ExerciseCategory.MOBILITY,
            description = "Actividad relacionada con la movilidad articular de los tobillos.",
            equipment = setOf(
                ExerciseEquipment.CHAIR
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS
            ),
            safetyNote = "Utiliza una posición cómoda y estable."
        ),

        // ESTIRAMIENTO

        Exercise(
            id = "stretching_001",
            name = "Estiramiento de brazos",
            category = ExerciseCategory.STRETCHING,
            description = "Actividad de flexibilidad relacionada con los brazos y hombros.",
            bodyRegions = setOf(
                BodyRegion.ARMS,
                BodyRegion.SHOULDERS
            ),
            safetyNote = "Evita forzar las articulaciones."
        ),

        Exercise(
            id = "stretching_002",
            name = "Estiramiento de pantorrillas",
            category = ExerciseCategory.STRETCHING,
            description = "Actividad de flexibilidad de la parte inferior de las piernas.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS
            ),
            safetyNote = "Utiliza un apoyo firme y evita el dolor."
        ),

        Exercise(
            id = "stretching_003",
            name = "Estiramiento de espalda sentado",
            category = ExerciseCategory.STRETCHING,
            description = "Actividad de flexibilidad de la espalda en posición sentada.",
            equipment = setOf(
                ExerciseEquipment.CHAIR
            ),
            bodyRegions = setOf(
                BodyRegion.BACK
            ),
            safetyNote = "Evita movimientos bruscos o posiciones incómodas."
        ),

        // EQUILIBRIO

        Exercise(
            id = "balance_001",
            name = "Equilibrio con apoyo",
            category = ExerciseCategory.BALANCE,
            description = "Actividad relacionada con la estabilidad corporal mediante un apoyo.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS,
                BodyRegion.CORE
            ),
            safetyNote = "Mantén un apoyo firme y detente si sientes mareos."
        ),

        Exercise(
            id = "balance_002",
            name = "Transferencia lateral de peso",
            category = ExerciseCategory.BALANCE,
            description = "Actividad de coordinación y distribución del peso corporal.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.LEGS,
                BodyRegion.HIPS
            ),
            safetyNote = "Utiliza un apoyo estable y un espacio despejado."
        ),

        Exercise(
            id = "balance_003",
            name = "Equilibrio con pies juntos",
            category = ExerciseCategory.BALANCE,
            description = "Actividad relacionada con el control postural y la estabilidad.",
            equipment = setOf(
                ExerciseEquipment.WALL
            ),
            bodyRegions = setOf(
                BodyRegion.FULL_BODY
            ),
            safetyNote = "Mantén un apoyo al alcance y evita continuar si sientes inestabilidad."
        )
    )

    fun getAll(): List<Exercise> {

        return exercises.toList()
    }

    fun getById(id: String): Exercise? {

        return exercises.firstOrNull { exercise ->

            exercise.id == id
        }
    }

    fun getByCategory(
        category: ExerciseCategory
    ): List<Exercise> {

        return exercises.filter { exercise ->

            exercise.category == category
        }
    }
}