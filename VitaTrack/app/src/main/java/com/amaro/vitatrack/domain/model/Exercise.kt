package com.amaro.vitatrack.domain.model

data class Exercise(

    val id: String,

    val name: String,

    val material: ExerciseMaterial,

    val muscleGroup: MuscleGroup,

    val level: ExerciseLevel,

    val description: String,

    val steps: List<String>,

    val safetyNote: String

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

        require(
            steps.isNotEmpty() &&
                    steps.all { step ->
                        step.isNotBlank()
                    }
        ) {
            "Los pasos del ejercicio son obligatorios"
        }

        require(safetyNote.isNotBlank()) {
            "La nota de seguridad del ejercicio es obligatoria"
        }
    }

    val category: ExerciseCategory
        get() = if (muscleGroup == MuscleGroup.FULL_BODY) {

            ExerciseCategory.CARDIO

        } else {

            ExerciseCategory.STRENGTH
        }

    val bodyRegions: Set<BodyRegion>
        get() = muscleGroup.bodyRegions

    val requiresEquipment: Boolean
        get() = material != ExerciseMaterial.NONE

    val equipmentLabel: String
        get() = material.label

    val initialImageName: String
        get() = "ex_${id}_1"

    val finalImageName: String
        get() = "ex_${id}_2"
}
