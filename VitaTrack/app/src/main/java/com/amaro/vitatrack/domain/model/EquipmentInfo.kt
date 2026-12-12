package com.amaro.vitatrack.domain.model

enum class EquipmentCategory(
    val label: String
) {

    FIXED_SUPPORT("Apoyo fijo"),

    HOUSEHOLD("Material doméstico"),

    ACCESSORY("Accesorio")
}

data class EquipmentInfo(

    val equipment: ExerciseEquipment,

    val category: EquipmentCategory,

    val description: String,

    val characteristics: List<String>,

    val safetyNote: String,

    val careNote: String

) {

    init {

        require(description.isNotBlank()) {

            "La descripción es obligatoria"
        }

        require(characteristics.isNotEmpty()) {

            "Debe existir al menos una característica"
        }

        require(
            characteristics.all {

                it.isNotBlank()
            }
        ) {

            "Las características no pueden estar vacías"
        }

        require(
            characteristics.distinct().size ==
                    characteristics.size
        ) {

            "No se permiten características duplicadas"
        }

        require(safetyNote.isNotBlank()) {

            "La información de seguridad es obligatoria"
        }

        require(careNote.isNotBlank()) {

            "La información de cuidado es obligatoria"
        }
    }

    val title: String
        get() = equipment.label

    val categoryLabel: String
        get() = category.label

    val characteristicCount: Int
        get() = characteristics.size
}