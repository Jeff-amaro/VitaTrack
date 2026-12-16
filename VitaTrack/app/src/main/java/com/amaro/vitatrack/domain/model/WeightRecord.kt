package com.amaro.vitatrack.domain.model

data class WeightRecord(

    val id: Long = 0,

    val weightKg: Double,

    val recordedAtMillis: Long =
        System.currentTimeMillis(),

    val notes: String = ""

) {

    init {

        require(weightKg.isFinite()) {
            "El peso no es válido"
        }

        require(weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG) {
            "El peso debe estar entre 20 y 300 kilogramos"
        }

        require(recordedAtMillis > 0L) {
            "La fecha del registro no es válida"
        }

        require(notes.length <= MAX_NOTES_LENGTH) {
            "Las notas no pueden superar los 200 caracteres"
        }
    }

    companion object {

        const val MIN_WEIGHT_KG = 20.0

        const val MAX_WEIGHT_KG = 300.0

        const val WEIGHT_STEP_KG = 0.1

        const val MAX_NOTES_LENGTH = 200
    }
}
