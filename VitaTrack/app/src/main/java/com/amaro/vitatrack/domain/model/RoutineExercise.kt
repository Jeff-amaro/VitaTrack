package com.amaro.vitatrack.domain.model

data class RoutineExercise(

    val exerciseId: String,

    val sets: Int = DEFAULT_SETS,

    val reps: Int = DEFAULT_REPS

) {

    init {

        require(exerciseId.isNotBlank()) {
            "El identificador del ejercicio no es válido"
        }

        require(sets in MIN_SETS..MAX_SETS) {
            "El número de series no es válido"
        }

        require(reps in MIN_REPS..MAX_REPS) {
            "El número de repeticiones no es válido"
        }
    }

    val summary: String
        get() = "$sets × $reps"

    companion object {

        const val DEFAULT_SETS = 3

        const val DEFAULT_REPS = 10

        const val MIN_SETS = 1

        const val MAX_SETS = 20

        const val MIN_REPS = 1

        const val MAX_REPS = 100
    }
}
