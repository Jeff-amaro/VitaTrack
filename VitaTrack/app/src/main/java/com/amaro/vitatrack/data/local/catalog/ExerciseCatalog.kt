package com.amaro.vitatrack.data.local.catalog

import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.model.ExerciseLevel
import com.amaro.vitatrack.domain.model.ExerciseMaterial
import com.amaro.vitatrack.domain.model.MuscleGroup

object ExerciseCatalog {

    private val exercises: List<Exercise> = listOf(

        // SIN EQUIPO

        Exercise(
            id = "pushups",
            name = "Flexiones",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.CHEST,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de empuje con el propio peso corporal que fortalece el pecho, los hombros y los brazos.",
            steps = listOf(
                "Colócate boca abajo con las manos en el suelo, un poco más separadas que los hombros.",
                "Extiende las piernas y mantén el cuerpo alineado desde la cabeza hasta los talones.",
                "Baja el pecho hacia el suelo flexionando los codos sin abrirlos en exceso.",
                "Empuja el suelo para volver a la posición inicial manteniendo el abdomen firme."
            ),
            safetyNote = "Evita que la cadera se hunda o se eleve y detente si sientes dolor en los hombros o las muñecas."
        ),

        Exercise(
            id = "incline_push_up",
            name = "Flexiones inclinadas",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.CHEST,
            level = ExerciseLevel.BEGINNER,
            description = "Variante de flexión con las manos elevadas que reduce la carga y facilita el control del movimiento.",
            steps = listOf(
                "Apoya las manos en una superficie firme y estable, como el borde de una mesa.",
                "Coloca los pies hacia atrás y alinea la cabeza, el tronco y las piernas.",
                "Flexiona los codos para acercar el pecho a la superficie de apoyo.",
                "Empuja para volver a la posición inicial sin perder la alineación del cuerpo."
            ),
            safetyNote = "Comprueba que la superficie de apoyo sea firme y no se desplace durante el ejercicio."
        ),

        Exercise(
            id = "bodyweight_squat",
            name = "Sentadillas con peso corporal",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.BEGINNER,
            description = "Movimiento básico de piernas que trabaja cuádriceps, glúteos y cadera utilizando el propio peso corporal.",
            steps = listOf(
                "Colócate de pie con los pies a la anchura de los hombros y la espalda recta.",
                "Lleva la cadera hacia atrás y flexiona las rodillas como si fueras a sentarte.",
                "Desciende hasta donde puedas mantener el control y los talones apoyados.",
                "Empuja con los pies para volver a la posición inicial."
            ),
            safetyNote = "Mantén las rodillas alineadas con la punta de los pies y evita bajar más allá de tu comodidad."
        ),

        Exercise(
            id = "bodyweight_walking_lunge",
            name = "Zancadas caminando",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de piernas y equilibrio en el que se avanza alternando las piernas mientras se flexiona la rodilla delantera.",
            steps = listOf(
                "De pie, da un paso largo hacia delante y apoya el pie con firmeza.",
                "Flexiona ambas rodillas hasta que la de atrás quede cerca del suelo.",
                "Mantén el tronco erguido y la rodilla delantera alineada con el pie.",
                "Empuja con la pierna delantera y repite el movimiento con la otra pierna."
            ),
            safetyNote = "Realiza el ejercicio en un espacio despejado y detente si notas inestabilidad o molestias en las rodillas."
        ),

        Exercise(
            id = "butt_lift_bridge",
            name = "Puente de glúteos",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.GLUTES,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de suelo que fortalece glúteos y zona lumbar elevando la cadera.",
            steps = listOf(
                "Túmbate boca arriba con las rodillas flexionadas y los pies apoyados en el suelo.",
                "Coloca los brazos a los lados y apoya la cabeza y los hombros.",
                "Aprieta los glúteos y eleva la cadera hasta alinear hombros, cadera y rodillas.",
                "Baja lentamente la cadera hasta volver a la posición inicial."
            ),
            safetyNote = "Evita arquear la zona lumbar en exceso y sube solo hasta donde puedas mantener el control."
        ),

        Exercise(
            id = "plank",
            name = "Plancha",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.CORE,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio isométrico que fortalece la zona central del cuerpo y mejora la estabilidad del tronco.",
            steps = listOf(
                "Apóyate sobre los antebrazos y la punta de los pies.",
                "Mantén los codos debajo de los hombros y el cuerpo en línea recta.",
                "Aprieta el abdomen y los glúteos sin contener la respiración.",
                "Sostén la posición durante el tiempo previsto y baja con control."
            ),
            safetyNote = "Interrumpe la plancha si la zona lumbar se hunde o si aparecen molestias."
        ),

        Exercise(
            id = "crunches",
            name = "Abdominales",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.CORE,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de zona central que trabaja el abdomen mediante la flexión controlada del tronco.",
            steps = listOf(
                "Túmbate boca arriba con las rodillas flexionadas y los pies apoyados.",
                "Coloca las manos en las sienes o cruza los brazos sobre el pecho.",
                "Eleva los hombros y la parte alta de la espalda manteniendo la mirada al frente.",
                "Baja lentamente hasta apoyar la espalda sin empujar con el cuello."
            ),
            safetyNote = "Evita tirar de la cabeza con las manos y realiza el movimiento de forma lenta y controlada."
        ),

        Exercise(
            id = "bench_dips",
            name = "Fondos en banco",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.ARMS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de empuje que trabaja principalmente los tríceps y los hombros usando un banco o superficie estable.",
            steps = listOf(
                "Siéntate en el borde de un banco firme y apoya las manos a los lados.",
                "Desliza la cadera fuera del banco y extiende los brazos con las rodillas flexionadas.",
                "Flexiona los codos para bajar el cuerpo hasta donde puedas mantener el control.",
                "Empuja con las manos para volver a la posición inicial."
            ),
            safetyNote = "Mantén la espalda cerca del banco y evita bajar en exceso si sientes tensión en los hombros."
        ),

        Exercise(
            id = "mountain_climbers",
            name = "Escaladores",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.FULL_BODY,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio dinámico que combina plancha y movimiento de piernas para trabajar el cuerpo completo y elevar la frecuencia cardíaca.",
            steps = listOf(
                "Comienza en posición de plancha alta con las manos bajo los hombros.",
                "Lleva una rodilla hacia el pecho manteniendo la cadera estable.",
                "Vuelve a extender la pierna y alterna con la otra.",
                "Mantén un ritmo constante y controlado durante el tiempo previsto."
            ),
            safetyNote = "Controla la velocidad para evitar perder la alineación y detente si te falta el aire."
        ),

        Exercise(
            id = "dead_bug",
            name = "Bicho muerto",
            material = ExerciseMaterial.NONE,
            muscleGroup = MuscleGroup.CORE,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de estabilidad que trabaja el abdomen coordinando brazos y piernas sin mover la zona lumbar.",
            steps = listOf(
                "Túmbate boca arriba con los brazos extendidos hacia el techo y las rodillas flexionadas.",
                "Aprieta el abdomen y mantén la zona lumbar pegada al suelo.",
                "Extiende lentamente un brazo y la pierna opuesta sin tocar el suelo.",
                "Vuelve al centro y repite con el lado contrario."
            ),
            safetyNote = "Reduce el rango de movimiento si la espalda baja se despega del suelo."
        ),

        // MANCUERNAS

        Exercise(
            id = "dumbbell_bicep_curl",
            name = "Curl de bíceps con mancuernas",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.ARMS,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio clásico para fortalecer los bíceps que se realiza sujetando una mancuerna en cada mano.",
            steps = listOf(
                "De pie o sentado, sujeta una mancuerna en cada mano con los brazos extendidos.",
                "Mantén los codos cerca del tronco y las palmas hacia delante.",
                "Flexiona los codos elevando las mancuernas hacia los hombros.",
                "Baja lentamente hasta la posición inicial sin balancear el cuerpo."
            ),
            safetyNote = "Usa un peso que te permita mantener la espalda recta y evita balancear el tronco."
        ),

        Exercise(
            id = "hammer_curls",
            name = "Curl martillo",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.ARMS,
            level = ExerciseLevel.BEGINNER,
            description = "Variante del curl con mancuernas en la que las palmas se mantienen enfrentadas para trabajar el bíceps y el antebrazo.",
            steps = listOf(
                "Sujeta una mancuerna en cada mano con las palmas enfrentadas y los brazos extendidos.",
                "Mantén los codos pegados al costado y el tronco estable.",
                "Flexiona los codos elevando las mancuernas sin girar las muñecas.",
                "Baja con control hasta volver a la posición inicial."
            ),
            safetyNote = "Evita usar impulso con la espalda y elige un peso que permita un movimiento fluido."
        ),

        Exercise(
            id = "bent_over_two_dumbbell_row",
            name = "Remo con dos mancuernas",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.BACK,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de tracción que fortalece la espalda y los brazos inclinando el tronco con una mancuerna en cada mano.",
            steps = listOf(
                "Sujeta una mancuerna en cada mano y flexiona ligeramente las rodillas.",
                "Inclina la cadera hacia atrás manteniendo la espalda recta y la mirada al suelo.",
                "Tira de las mancuernas hacia la cadera llevando los codos hacia atrás.",
                "Baja lentamente hasta extender los brazos sin perder la postura."
            ),
            safetyNote = "Mantén la espalda neutra y evita redondear la zona lumbar durante el movimiento."
        ),

        Exercise(
            id = "dumbbell_squat",
            name = "Sentadillas con mancuernas",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.BEGINNER,
            description = "Sentadilla con carga que fortalece piernas y glúteos sosteniendo una mancuerna en cada mano.",
            steps = listOf(
                "De pie con los pies a la anchura de los hombros, sujeta una mancuerna en cada mano.",
                "Lleva la cadera hacia atrás y flexiona las rodillas manteniendo el pecho erguido.",
                "Desciende hasta donde puedas mantener la espalda recta y los talones apoyados.",
                "Empuja con los pies para volver a la posición inicial."
            ),
            safetyNote = "Mantén las mancuernas cerca del cuerpo y las rodillas alineadas con los pies."
        ),

        Exercise(
            id = "dumbbell_lunges",
            name = "Zancadas con mancuernas",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de piernas que añade carga a la zancada con una mancuerna en cada mano.",
            steps = listOf(
                "De pie con una mancuerna en cada mano y los brazos relajados a los lados.",
                "Da un paso al frente y flexiona las rodillas hasta descender con control.",
                "Mantén el tronco erguido y la rodilla delantera alineada con el pie.",
                "Empuja con la pierna delantera para volver y cambia de lado."
            ),
            safetyNote = "Trabaja en un espacio despejado y reduce la carga si pierdes el equilibrio."
        ),

        Exercise(
            id = "side_lateral_raise",
            name = "Elevaciones laterales",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.SHOULDERS,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de hombros que trabaja el deltoides lateral elevando mancuernas hacia los lados.",
            steps = listOf(
                "De pie con una mancuerna en cada mano y los brazos junto al cuerpo.",
                "Mantén una ligera flexión en los codos y el abdomen firme.",
                "Eleva los brazos hacia los lados hasta la altura de los hombros.",
                "Baja lentamente las mancuernas hasta la posición inicial."
            ),
            safetyNote = "Evita encoger los hombros y usa un peso ligero que te permita controlar el movimiento."
        ),

        Exercise(
            id = "seated_dumbbell_press",
            name = "Press de hombros sentado con mancuernas",
            material = ExerciseMaterial.DUMBBELLS,
            muscleGroup = MuscleGroup.SHOULDERS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de empuje vertical que fortalece los hombros y los brazos sentado con respaldo.",
            steps = listOf(
                "Siéntate con la espalda apoyada y sujeta una mancuerna en cada mano a la altura de los hombros.",
                "Aprieta el abdomen y mantén las muñecas alineadas con los antebrazos.",
                "Empuja las mancuernas hacia arriba hasta extender los brazos sin bloquear los codos.",
                "Baja con control hasta la altura de los hombros."
            ),
            safetyNote = "Evita arquear la espalda baja y no empujes más allá de lo que puedas controlar."
        ),

        // BARRA

        Exercise(
            id = "barbell_curl",
            name = "Curl con barra",
            material = ExerciseMaterial.BARBELL,
            muscleGroup = MuscleGroup.ARMS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de bíceps con barra que permite añadir carga de forma progresiva manteniendo una postura estable.",
            steps = listOf(
                "De pie, sujeta la barra con las palmas hacia arriba y los brazos extendidos.",
                "Mantén los codos cerca del tronco y el abdomen firme.",
                "Flexiona los codos para elevar la barra hacia el pecho.",
                "Baja lentamente hasta extender los brazos sin balancear el cuerpo."
            ),
            safetyNote = "Empieza con una carga ligera y evita usar el impulso de la espalda para subir la barra."
        ),

        Exercise(
            id = "bent_over_barbell_row",
            name = "Remo con barra",
            material = ExerciseMaterial.BARBELL,
            muscleGroup = MuscleGroup.BACK,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Ejercicio de tracción con barra que trabaja la espalda, los brazos y la musculatura estabilizadora del tronco.",
            steps = listOf(
                "Sujeta la barra con las palmas hacia abajo y separa un poco los pies.",
                "Flexiona las rodillas e inclina el tronco manteniendo la espalda recta.",
                "Tira de la barra hacia el abdomen llevando los codos hacia atrás.",
                "Baja la barra con control hasta extender los brazos."
            ),
            safetyNote = "Mantén la zona lumbar neutra y comienza con un peso que permita controlar la trayectoria."
        ),

        Exercise(
            id = "barbell_squat",
            name = "Sentadillas con barra",
            material = ExerciseMaterial.BARBELL,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.ADVANCED,
            description = "Ejercicio avanzado de piernas que fortalece glúteos, cuádriceps y espalda con la barra apoyada en los hombros.",
            steps = listOf(
                "Coloca la barra sobre la parte alta de la espalda y sujétala con firmeza.",
                "De pie con los pies a la anchura de los hombros, activa el abdomen.",
                "Flexiona las rodillas y la cadera para descender manteniendo el pecho erguido.",
                "Empuja con los pies para subir y volver a la posición inicial."
            ),
            safetyNote = "Practica primero la técnica sin carga o con ayuda y utiliza siempre un soporte seguro para la barra."
        ),

        Exercise(
            id = "standing_military_press",
            name = "Press militar de pie",
            material = ExerciseMaterial.BARBELL,
            muscleGroup = MuscleGroup.SHOULDERS,
            level = ExerciseLevel.ADVANCED,
            description = "Ejercicio avanzado de empuje vertical con barra que fortalece hombros, brazos y tronco de pie.",
            steps = listOf(
                "De pie con la barra apoyada sobre la parte alta del pecho y las manos un poco más separadas que los hombros.",
                "Aprieta el abdomen y los glúteos para estabilizar el cuerpo.",
                "Empuja la barra verticalmente hasta extender los brazos sobre la cabeza.",
                "Baja la barra con control hasta la altura del pecho."
            ),
            safetyNote = "Evita arquear la espalda y utiliza una carga que puedas controlar sin impulso."
        ),

        // BANDAS

        Exercise(
            id = "band_pull_apart",
            name = "Aperturas con banda",
            material = ExerciseMaterial.BANDS,
            muscleGroup = MuscleGroup.BACK,
            level = ExerciseLevel.BEGINNER,
            description = "Ejercicio de tracción con banda elástica que fortalece la parte alta de la espalda y los hombros.",
            steps = listOf(
                "Sujeta la banda con ambas manos frente al pecho y los brazos extendidos.",
                "Mantén los hombros lejos de las orejas y el abdomen firme.",
                "Separa las manos tensionando la banda hasta abrir el pecho.",
                "Regresa lentamente a la posición inicial manteniendo la tensión."
            ),
            safetyNote = "Revisa que la banda esté en buen estado y sujétala con firmeza para evitar que se suelte."
        ),

        Exercise(
            id = "squats_with_bands",
            name = "Sentadillas con banda",
            material = ExerciseMaterial.BANDS,
            muscleGroup = MuscleGroup.GLUTES,
            level = ExerciseLevel.BEGINNER,
            description = "Sentadilla con banda elástica que añade resistencia en glúteos y piernas durante todo el movimiento.",
            steps = listOf(
                "Coloca la banda por encima de las rodillas o alrededor de los muslos.",
                "De pie con los pies a la anchura de los hombros, mantén el pecho erguido.",
                "Flexiona las rodillas y lleva la cadera hacia atrás empujando suavemente contra la banda.",
                "Sube empujando con los pies y mantén la tensión de la banda."
            ),
            safetyNote = "Evita que las rodillas se vayan hacia dentro y comprueba que la banda no se deslice."
        ),

        // PESA RUSA

        Exercise(
            id = "goblet_squat",
            name = "Sentadilla goblet",
            material = ExerciseMaterial.KETTLEBELL,
            muscleGroup = MuscleGroup.LEGS,
            level = ExerciseLevel.INTERMEDIATE,
            description = "Sentadilla con pesa rusa sostenida frente al pecho que trabaja piernas, glúteos y zona central.",
            steps = listOf(
                "Sujeta la pesa rusa con ambas manos junto al pecho.",
                "Colócate de pie con los pies a la anchura de los hombros y el abdomen firme.",
                "Flexiona las rodillas y la cadera para descender manteniendo la pesa cerca del pecho.",
                "Empuja con los pies para volver a la posición inicial."
            ),
            safetyNote = "Mantén la espalda recta y sujeta la pesa con firmeza durante todo el movimiento."
        ),

        // BARRA DE DOMINADAS

        Exercise(
            id = "pullups",
            name = "Dominadas",
            material = ExerciseMaterial.PULL_UP_BAR,
            muscleGroup = MuscleGroup.BACK,
            level = ExerciseLevel.ADVANCED,
            description = "Ejercicio avanzado de tracción que fortalece la espalda y los brazos elevando el cuerpo desde una barra fija.",
            steps = listOf(
                "Cuelga de la barra con las palmas mirando hacia delante y los brazos extendidos.",
                "Activa los hombros y el abdomen para estabilizar el cuerpo.",
                "Tira de los codos hacia abajo hasta llevar la barbilla cerca de la barra.",
                "Baja lentamente hasta extender los brazos por completo."
            ),
            safetyNote = "Comprueba que la barra esté bien fijada y evita balancearte o forzar los hombros."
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
