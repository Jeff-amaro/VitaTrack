package com.amaro.vitatrack.domain.model

data class Exercise(

    val id: String,

    val name: String,

    val category: ExerciseCategory,

    val description: String,

    val equipment: Set<ExerciseEquipment> =
        emptySet(),

    val bodyRegions: Set<BodyRegion> =
        emptySet(),

    val safetyNote: String = ""

) {

    init {

        require(id.isNotBlank()) {
            "El identificador del ejercicio es obligatorio"
        }

        require(name.isNotBlank()) {
            "El nombre del ejercicio es obligatorio"
        }

        require(description.isNotBlank()) {
            "La descripcion del ejercicio es obligatoria"
        }
    }

    val requiresEquipment: Boolean
        get() = equipment.isNotEmpty()

    val equipmentLabel: String
        get() = if (equipment.isEmpty()) {

            "Sin equipo"

        } else {

            equipment.joinToString(", ") {
                it.label
            }
        }
}