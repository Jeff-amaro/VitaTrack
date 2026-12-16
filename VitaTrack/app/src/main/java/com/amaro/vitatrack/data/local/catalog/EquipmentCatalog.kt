package com.amaro.vitatrack.data.local.catalog

import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.ExerciseMaterial

object EquipmentCatalog {

    private val materials: List<EquipmentInfo> =
        listOf(

            // MANCUERNAS

            EquipmentInfo(

                equipment =
                    ExerciseMaterial.DUMBBELLS,

                category =
                    EquipmentCategory.FREE_WEIGHT,

                description =
                    "Pesas manuales que permiten añadir resistencia de forma gradual a ejercicios de tren superior e inferior.",

                characteristics = listOf(

                    "Peso ligero y fácil de sujetar",

                    "Permiten trabajar un lado a la vez",

                    "Versátiles para tren superior e inferior",

                    "Fáciles de almacenar"
                ),

                safetyNote =
                    "Asegúrate de que los discos y las tuercas estén bien fijados antes de usar la mancuerna.",

                careNote =
                    "Revisa periódicamente el estado de las agarraderas y guarda las mancuernas en un lugar seco."
            ),

            // BARRA

            EquipmentInfo(

                equipment =
                    ExerciseMaterial.BARBELL,

                category =
                    EquipmentCategory.FREE_WEIGHT,

                description =
                    "Barra con discos que permite trabajar con cargas mayores en ejercicios de fuerza de cuerpo completo.",

                characteristics = listOf(

                    "Carga progresiva con discos",

                    "Agarre firme con ambas manos",

                    "Requiere espacio para su manejo",

                    "Necesita almacenamiento adecuado"
                ),

                safetyNote =
                    "Coloca los seguros en la barra y utiliza un soporte estable antes de entrenar.",

                careNote =
                    "Limpia la barra después de cada uso y verifica el estado de los discos y los seguros."
            ),

            // PESA RUSA

            EquipmentInfo(

                equipment =
                    ExerciseMaterial.KETTLEBELL,

                category =
                    EquipmentCategory.FREE_WEIGHT,

                description =
                    "Peso con asa que facilita movimientos funcionales de fuerza y estabilidad.",

                characteristics = listOf(

                    "Asa integrada para un agarre cómodo",

                    "Forma compacta y resistente",

                    "Adecuada para movimientos funcionales"
                ),

                safetyNote =
                    "Comprueba que el asa esté firme y evita soltar la pesa desde una altura que pueda dañarla o causar lesiones.",

                careNote =
                    "Limpia la pesa con un paño y guárdala en una superficie estable."
            ),

            // BANDAS

            EquipmentInfo(

                equipment =
                    ExerciseMaterial.BANDS,

                category =
                    EquipmentCategory.ACCESSORY,

                description =
                    "Bandas elásticas que ofrecen resistencia ajustable para actividades de fuerza y movilidad.",

                characteristics = listOf(

                    "Resistencia ajustable según la banda",

                    "Ligeras y portables",

                    "Permiten distintos puntos de anclaje"
                ),

                safetyNote =
                    "Revisa que la banda no tenga cortes ni desgastes y anclaje correctamente antes de tensarla.",

                careNote =
                    "Guárdala en un lugar fresco y seco, lejos de objetos cortantes y de la luz solar directa."
            ),

            // BARRA DE DOMINADAS

            EquipmentInfo(

                equipment =
                    ExerciseMaterial.PULL_UP_BAR,

                category =
                    EquipmentCategory.FIXED_SUPPORT,

                description =
                    "Barra fija o instalada en una estructura segura que permite realizar dominadas y ejercicios de tracción.",

                characteristics = listOf(

                    "Soporte fijo y estable",

                    "Agarre firme para ambas manos",

                    "Requiere instalación segura"
                ),

                safetyNote =
                    "Verifica que la barra esté correctamente instalada y soporte tu peso antes de colgarte.",

                careNote =
                    "Revisa periódicamente los anclajes y mantén la barra limpia y seca."
            )
        )

    fun getAll(): List<EquipmentInfo> {

        return materials.toList()
    }

    fun getByEquipment(
        equipment: ExerciseMaterial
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
