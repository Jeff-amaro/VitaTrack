package com.amaro.vitatrack.data.local.catalog

import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.ExerciseEquipment

object EquipmentCatalog {

    private val materials: List<EquipmentInfo> =
        listOf(

            // PARED

            EquipmentInfo(

                equipment =
                    ExerciseEquipment.WALL,

                category =
                    EquipmentCategory.FIXED_SUPPORT,

                description =
                    "Superficie vertical fija que puede servir como referencia o apoyo en diferentes actividades cotidianas.",

                characteristics = listOf(

                    "Superficie fija",

                    "Estructura firme",

                    "No requiere almacenamiento"
                ),

                safetyNote =
                    "Evita superficies dañadas, inestables o resbaladizas.",

                careNote =
                    "Mantén la superficie limpia y libre de objetos que puedan ocasionar accidentes."
            ),

            // SILLA ESTABLE

            EquipmentInfo(

                equipment =
                    ExerciseEquipment.CHAIR,

                category =
                    EquipmentCategory.HOUSEHOLD,

                description =
                    "Mueble doméstico utilizado para sentarse y como elemento de apoyo en actividades cotidianas.",

                characteristics = listOf(

                    "Estructura firme",

                    "Base estable",

                    "Asiento en buenas condiciones",

                    "Sin ruedas"
                ),

                safetyNote =
                    "Evita utilizar sillas deterioradas, plegables inestables o con piezas sueltas.",

                careNote =
                    "Revisa periódicamente el estado de las patas, el asiento y las uniones."
            ),

            // COLCHONETA

            EquipmentInfo(

                equipment =
                    ExerciseEquipment.MAT,

                category =
                    EquipmentCategory.ACCESSORY,

                description =
                    "Accesorio que proporciona una superficie acolchada entre el cuerpo y el suelo.",

                characteristics = listOf(

                    "Superficie acolchada",

                    "Material flexible",

                    "Fácil almacenamiento"
                ),

                safetyNote =
                    "Evita utilizarla si presenta daños o se desliza sobre la superficie.",

                careNote =
                    "Límpiala siguiendo las indicaciones del fabricante y guárdala cuando esté seca."
            )
        )

    fun getAll(): List<EquipmentInfo> {

        return materials.toList()
    }

    fun getByEquipment(
        equipment: ExerciseEquipment
    ): EquipmentInfo? {

        return materials.firstOrNull { info ->

            info.equipment == equipment
        }
    }

    fun getByCategory(
        category: EquipmentCategory
    ): List<EquipmentInfo> {

        return materials.filter { info ->

            info.category == category
        }
    }
}