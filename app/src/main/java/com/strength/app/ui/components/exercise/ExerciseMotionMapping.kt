package com.strength.app.ui.components.exercise

import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import java.text.Normalizer

/**
 * Patrón de movimiento y material con el que se dibuja un ejercicio.
 * [muscle] resalta en el muñeco la zona que trabaja (null = sin resaltar).
 */
internal data class ExerciseMotion(
    val pattern: MotionPattern,
    val equipment: MotionEquipment,
    val muscle: MuscleGroup? = null
)

/**
 * Asigna cada ejercicio a su animación. Los ejercicios de SeedData tienen una entrada explícita
 * (clave = nombre normalizado). Los creados por el usuario caen en un patrón genérico por grupo muscular.
 */
internal object ExerciseMotionMapping {

    private fun e(name: String, pattern: MotionPattern, equipment: MotionEquipment) =
        ExerciseEntity.normalize(name) to ExerciseMotion(pattern, equipment)

    private val explicit: Map<String, ExerciseMotion> = mapOf(
        // Pecho
        e("Press de Banca con Barra", MotionPattern.BENCH_PRESS, MotionEquipment.BARBELL),
        e("Press Inclinado con Mancuernas", MotionPattern.INCLINE_PRESS, MotionEquipment.DUMBBELL),
        e("Press Inclinado con Barra", MotionPattern.INCLINE_PRESS, MotionEquipment.BARBELL),
        e("Press Declinado", MotionPattern.DECLINE_PRESS, MotionEquipment.BARBELL),
        e("Aperturas con Mancuernas", MotionPattern.FLY, MotionEquipment.DUMBBELL),
        e("Cruces en Polea", MotionPattern.CABLE_FLY, MotionEquipment.CABLE),
        e("Fondos en Paralelas", MotionPattern.DIP_BARS, MotionEquipment.BODYWEIGHT),
        // Cuádriceps
        e("Sentadilla con Barra", MotionPattern.SQUAT, MotionEquipment.BARBELL),
        e("Prensa de Piernas", MotionPattern.LEG_PRESS, MotionEquipment.MACHINE),
        e("Sentadilla Hack", MotionPattern.SQUAT_MACHINE, MotionEquipment.MACHINE),
        e("Extensión de Cuádriceps en Máquina", MotionPattern.LEG_EXTENSION, MotionEquipment.MACHINE),
        e("Zancadas con Mancuernas", MotionPattern.LUNGE, MotionEquipment.DUMBBELL),
        // Isquiosurales y glúteos
        e("Peso Muerto Rumano", MotionPattern.RDL, MotionEquipment.BARBELL),
        e("Curl Femoral Tumbado", MotionPattern.LEG_CURL_LYING, MotionEquipment.MACHINE),
        e("Curl Femoral Sentado", MotionPattern.LEG_CURL_SEATED, MotionEquipment.MACHINE),
        e("Hip Thrust con Barra", MotionPattern.HIP_THRUST, MotionEquipment.BARBELL),
        e("Abductor en Máquina", MotionPattern.ABDUCTOR, MotionEquipment.MACHINE),
        // Espalda
        e("Peso Muerto Convencional", MotionPattern.DEADLIFT, MotionEquipment.BARBELL),
        e("Dominadas", MotionPattern.PULLUP, MotionEquipment.BODYWEIGHT),
        e("Remo con Barra", MotionPattern.ROW_BENT, MotionEquipment.BARBELL),
        e("Remo Gironda en Polea", MotionPattern.ROW_SEATED_CABLE, MotionEquipment.CABLE),
        e("Jalón al Pecho en Polea", MotionPattern.PULLDOWN, MotionEquipment.CABLE),
        e("Remo con Mancuerna a una Mano", MotionPattern.ROW_ONE_ARM, MotionEquipment.DUMBBELL),
        e("Pullover en Polea Alta", MotionPattern.STRAIGHT_ARM_PULLDOWN, MotionEquipment.CABLE),
        // Hombros
        e("Press Militar con Barra", MotionPattern.OVERHEAD_PRESS, MotionEquipment.BARBELL),
        e("Press de Hombros con Mancuernas", MotionPattern.OVERHEAD_PRESS, MotionEquipment.DUMBBELL),
        e("Elevaciones Laterales con Mancuernas", MotionPattern.LATERAL_RAISE, MotionEquipment.DUMBBELL),
        e("Elevaciones Laterales en Polea", MotionPattern.LATERAL_RAISE_CABLE, MotionEquipment.CABLE),
        e("Pájaros con Mancuernas (Deltoides Posterior)", MotionPattern.REAR_DELT_FLY, MotionEquipment.DUMBBELL),
        e("Face Pull en Polea", MotionPattern.FACE_PULL, MotionEquipment.CABLE),
        // Bíceps
        e("Curl de Bíceps con Barra", MotionPattern.CURL, MotionEquipment.BARBELL),
        e("Curl Martillo con Mancuernas", MotionPattern.CURL, MotionEquipment.DUMBBELL),
        e("Curl en Banco Inclinado", MotionPattern.INCLINE_CURL, MotionEquipment.DUMBBELL),
        e("Curl Predicador en Banco Scott", MotionPattern.PREACHER_CURL, MotionEquipment.BARBELL),
        // Tríceps
        e("Extensión de Tríceps en Polea Alta", MotionPattern.TRICEP_PUSHDOWN, MotionEquipment.CABLE),
        e("Press Francés con Barra Z", MotionPattern.SKULL_CRUSHER, MotionEquipment.BARBELL),
        e("Extensión de Tríceps sobre la Cabeza con Cuerda", MotionPattern.OVERHEAD_TRICEP, MotionEquipment.CABLE),
        e("Fondos entre Bancos", MotionPattern.DIP_BENCH, MotionEquipment.BODYWEIGHT),
        // Gemelos
        e("Elevación de Talones de Pie", MotionPattern.CALF_RAISE, MotionEquipment.NONE),
        e("Elevación de Talones Sentado", MotionPattern.CALF_RAISE_SEATED, MotionEquipment.MACHINE),
        // Core
        e("Crunch Abdominal en Polea", MotionPattern.CABLE_CRUNCH, MotionEquipment.CABLE),
        e("Elevación de Piernas Colgado", MotionPattern.HANGING_LEG_RAISE, MotionEquipment.BODYWEIGHT),
        e("Rueda Abdominal", MotionPattern.AB_WHEEL, MotionEquipment.WHEEL),
        e("Plancha Abdominal", MotionPattern.PLANK, MotionEquipment.BODYWEIGHT)
    )

    /** true si el ejercicio tiene animación propia (no el patrón genérico). */
    fun hasExplicitMotion(exercise: ExerciseEntity): Boolean =
        explicit.containsKey(exercise.normalizedName)

    fun motionFor(exercise: ExerciseEntity): ExerciseMotion =
        (explicit[exercise.normalizedName]
            ?: inferFromName(exercise.normalizedName, exercise.muscleGroup)
            ?: fallbackFor(exercise.muscleGroup))
            .copy(muscle = exercise.muscleGroup)

    private fun stripAccents(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()

    private fun inferEquipment(clean: String, default: MotionEquipment): MotionEquipment = when {
        "polea" in clean || "cable" in clean || "cuerda" in clean -> MotionEquipment.CABLE
        "mancuerna" in clean || "dumbbell" in clean -> MotionEquipment.DUMBBELL
        "barra" in clean || "barbell" in clean -> MotionEquipment.BARBELL
        "maquina" in clean || "machine" in clean || "multipower" in clean || "smith" in clean -> MotionEquipment.MACHINE
        "rueda" in clean -> MotionEquipment.WHEEL
        "corporal" in clean || "bodyweight" in clean -> MotionEquipment.BODYWEIGHT
        else -> default
    }

    /**
     * Infiere el patrón y equipamiento para ejercicios personalizados o renombrados a partir de su nombre.
     */
    private fun inferFromName(normalizedName: String, group: MuscleGroup): ExerciseMotion? {
        val c = stripAccents(normalizedName)
        return when {
            // Core
            "plancha" in c || "plank" in c -> ExerciseMotion(MotionPattern.PLANK, MotionEquipment.BODYWEIGHT)
            "rueda" in c || "ab wheel" in c -> ExerciseMotion(MotionPattern.AB_WHEEL, MotionEquipment.WHEEL)
            "colgado" in c || "hanging" in c -> ExerciseMotion(MotionPattern.HANGING_LEG_RAISE, MotionEquipment.BODYWEIGHT)
            "crunch" in c && ("polea" in c || "cable" in c) ->
                ExerciseMotion(MotionPattern.CABLE_CRUNCH, MotionEquipment.CABLE)
            "crunch" in c || "abdominal" in c || "sit up" in c || "situp" in c || "encogimiento abdominal" in c ->
                ExerciseMotion(MotionPattern.FLOOR_CRUNCH, MotionEquipment.BODYWEIGHT)

            // Pecho
            "flexion" in c || "lagartija" in c || "push up" in c || "pushup" in c ->
                ExerciseMotion(MotionPattern.PUSHUP, MotionEquipment.BODYWEIGHT)
            "pec deck" in c || "peck deck" in c || "contractor" in c || "mariposa" in c ||
                ("apertura" in c && "maquina" in c) ->
                ExerciseMotion(MotionPattern.PEC_DECK, MotionEquipment.MACHINE)
            "cruce" in c || ("apertura" in c && ("polea" in c || "cable" in c)) ->
                ExerciseMotion(MotionPattern.CABLE_FLY, MotionEquipment.CABLE)
            "apertura" in c || "fly" in c ->
                ExerciseMotion(MotionPattern.FLY, inferEquipment(c, MotionEquipment.DUMBBELL))
            "fondo" in c || "dip" in c ->
                if ("banco" in c) ExerciseMotion(MotionPattern.DIP_BENCH, MotionEquipment.BODYWEIGHT)
                else ExerciseMotion(MotionPattern.DIP_BARS, MotionEquipment.BODYWEIGHT)
            "declinado" in c -> ExerciseMotion(MotionPattern.DECLINE_PRESS, inferEquipment(c, MotionEquipment.BARBELL))
            "inclinado" in c && ("press" in c || group == MuscleGroup.CHEST) ->
                ExerciseMotion(MotionPattern.INCLINE_PRESS, inferEquipment(c, MotionEquipment.DUMBBELL))
            ("press" in c && ("pecho" in c || "chest" in c || "convergente" in c || group == MuscleGroup.CHEST)) &&
                ("maquina" in c || "machine" in c || "sentado" in c || "convergente" in c) ->
                ExerciseMotion(MotionPattern.CHEST_PRESS_MACHINE, MotionEquipment.MACHINE)
            "banca" in c || "bench" in c -> ExerciseMotion(MotionPattern.BENCH_PRESS, inferEquipment(c, MotionEquipment.BARBELL))

            // Piernas y glúteos
            "patada" in c && ("gluteo" in c || "polea" in c || "cadera" in c || group == MuscleGroup.GLUTES) ->
                ExerciseMotion(MotionPattern.GLUTE_KICKBACK, MotionEquipment.NONE)
            "hip thrust" in c || "puente" in c || "glute bridge" in c ->
                ExerciseMotion(MotionPattern.HIP_THRUST, inferEquipment(c, MotionEquipment.BARBELL))
            "abductor" in c || "aductor" in c -> ExerciseMotion(MotionPattern.ABDUCTOR, MotionEquipment.MACHINE)
            "hack" in c -> ExerciseMotion(MotionPattern.SQUAT_MACHINE, MotionEquipment.MACHINE)
            "prensa" in c || "leg press" in c -> ExerciseMotion(MotionPattern.LEG_PRESS, MotionEquipment.MACHINE)
            "bulgar" in c || "split squat" in c ->
                ExerciseMotion(MotionPattern.BULGARIAN_SPLIT_SQUAT, inferEquipment(c, MotionEquipment.DUMBBELL))
            "zancada" in c || "lunge" in c ->
                ExerciseMotion(MotionPattern.LUNGE, inferEquipment(c, MotionEquipment.DUMBBELL))
            "extension" in c && ("cuadriceps" in c || "pierna" in c || group == MuscleGroup.QUADS) ->
                ExerciseMotion(MotionPattern.LEG_EXTENSION, MotionEquipment.MACHINE)
            "femoral" in c || "isquio" in c || "leg curl" in c ->
                if ("tumbado" in c || "lying" in c) ExerciseMotion(MotionPattern.LEG_CURL_LYING, MotionEquipment.MACHINE)
                else ExerciseMotion(MotionPattern.LEG_CURL_SEATED, MotionEquipment.MACHINE)
            "sentadilla" in c || "squat" in c ->
                ExerciseMotion(MotionPattern.SQUAT, inferEquipment(c, MotionEquipment.BARBELL))
            "rumano" in c || "rdl" in c || "piernas rigidas" in c || "buenos dias" in c || "good morning" in c ->
                ExerciseMotion(MotionPattern.RDL, inferEquipment(c, MotionEquipment.BARBELL))
            "peso muerto" in c || "deadlift" in c ->
                ExerciseMotion(MotionPattern.DEADLIFT, inferEquipment(c, MotionEquipment.BARBELL))
            "talon" in c || "gemelo" in c || "calf" in c ->
                if ("sentado" in c || "seated" in c) ExerciseMotion(MotionPattern.CALF_RAISE_SEATED, MotionEquipment.MACHINE)
                else ExerciseMotion(MotionPattern.CALF_RAISE, MotionEquipment.NONE)

            // Espalda y trapecio
            "hiperextension" in c || "lumbar" in c || "back extension" in c ->
                ExerciseMotion(MotionPattern.BACK_EXTENSION, MotionEquipment.BODYWEIGHT)
            "encogimiento" in c || "trapecio" in c || "shrug" in c ->
                ExerciseMotion(MotionPattern.SHRUG, inferEquipment(c, MotionEquipment.DUMBBELL))
            "dominada" in c || "pull up" in c || "pullup" in c || "chin up" in c ->
                ExerciseMotion(MotionPattern.PULLUP, MotionEquipment.BODYWEIGHT)
            "pullover" in c ->
                if ("mancuerna" in c || "banco" in c) ExerciseMotion(MotionPattern.DB_PULLOVER, MotionEquipment.DUMBBELL)
                else ExerciseMotion(MotionPattern.STRAIGHT_ARM_PULLDOWN, MotionEquipment.CABLE)
            "brazo recto" in c ->
                ExerciseMotion(MotionPattern.STRAIGHT_ARM_PULLDOWN, MotionEquipment.CABLE)
            "jalon" in c || "pulldown" in c ->
                ExerciseMotion(MotionPattern.PULLDOWN, MotionEquipment.CABLE)
            "face pull" in c || "facepull" in c ->
                ExerciseMotion(MotionPattern.FACE_PULL, MotionEquipment.CABLE)
            "remo al menton" in c || "remo al cuello" in c || "upright row" in c ->
                ExerciseMotion(MotionPattern.UPRIGHT_ROW, inferEquipment(c, MotionEquipment.BARBELL))
            "remo" in c || "row" in c -> when {
                "apoyado" in c || "pecho apoyado" in c || "seal" in c || "banco inclinado" in c || "chest supported" in c ->
                    ExerciseMotion(MotionPattern.ROW_CHEST_SUPPORTED, inferEquipment(c, MotionEquipment.DUMBBELL))
                "una mano" in c || "unilateral" in c || "serrucho" in c ->
                    ExerciseMotion(MotionPattern.ROW_ONE_ARM, MotionEquipment.DUMBBELL)
                "gironda" in c || "polea" in c || "cable" in c || "sentado" in c || "maquina" in c ->
                    ExerciseMotion(MotionPattern.ROW_SEATED_CABLE, inferEquipment(c, MotionEquipment.CABLE))
                "mancuerna" in c ->
                    ExerciseMotion(MotionPattern.ROW_ONE_ARM, MotionEquipment.DUMBBELL)
                else -> ExerciseMotion(MotionPattern.ROW_BENT, inferEquipment(c, MotionEquipment.BARBELL))
            }

            // Hombros
            "pajaro" in c || "posterior" in c || "rear delt" in c ->
                ExerciseMotion(MotionPattern.REAR_DELT_FLY, inferEquipment(c, MotionEquipment.DUMBBELL))
            "frontal" in c && ("elevacion" in c || "hombro" in c || "raise" in c || group == MuscleGroup.SHOULDERS) ->
                ExerciseMotion(MotionPattern.FRONT_RAISE, inferEquipment(c, MotionEquipment.DUMBBELL))
            "lateral" in c ->
                if ("polea" in c || "cable" in c) ExerciseMotion(MotionPattern.LATERAL_RAISE_CABLE, MotionEquipment.CABLE)
                else ExerciseMotion(MotionPattern.LATERAL_RAISE, MotionEquipment.DUMBBELL)
            "militar" in c || "hombro" in c || "overhead" in c || "arnold" in c ->
                ExerciseMotion(MotionPattern.OVERHEAD_PRESS, inferEquipment(c, MotionEquipment.DUMBBELL))

            // Bíceps
            "predicador" in c || "scott" in c || "preacher" in c || "arana" in c || "spider" in c ->
                ExerciseMotion(MotionPattern.PREACHER_CURL, inferEquipment(c, MotionEquipment.BARBELL))
            "curl" in c && "inclinado" in c ->
                ExerciseMotion(MotionPattern.INCLINE_CURL, MotionEquipment.DUMBBELL)
            "curl" in c || "martillo" in c || "biceps" in c ->
                ExerciseMotion(MotionPattern.CURL, inferEquipment(c, MotionEquipment.DUMBBELL))

            // Tríceps
            "patada" in c && ("triceps" in c || "mancuerna" in c || group == MuscleGroup.TRICEPS) || "kickback" in c ->
                ExerciseMotion(MotionPattern.TRICEP_KICKBACK, inferEquipment(c, MotionEquipment.DUMBBELL))
            "frances" in c || "rompecraneos" in c || "skull" in c ->
                ExerciseMotion(MotionPattern.SKULL_CRUSHER, inferEquipment(c, MotionEquipment.BARBELL))
            "sobre la cabeza" in c || "tras nuca" in c || "katana" in c ->
                ExerciseMotion(MotionPattern.OVERHEAD_TRICEP, inferEquipment(c, MotionEquipment.CABLE))
            "triceps" in c || "pushdown" in c ->
                ExerciseMotion(MotionPattern.TRICEP_PUSHDOWN, inferEquipment(c, MotionEquipment.CABLE))

            else -> null
        }
    }

    private fun fallbackFor(group: MuscleGroup): ExerciseMotion = when (group) {
        MuscleGroup.CHEST -> ExerciseMotion(MotionPattern.BENCH_PRESS, MotionEquipment.BARBELL)
        MuscleGroup.QUADS -> ExerciseMotion(MotionPattern.SQUAT, MotionEquipment.BARBELL)
        MuscleGroup.HAMSTRINGS -> ExerciseMotion(MotionPattern.RDL, MotionEquipment.BARBELL)
        MuscleGroup.GLUTES -> ExerciseMotion(MotionPattern.HIP_THRUST, MotionEquipment.BARBELL)
        MuscleGroup.BACK -> ExerciseMotion(MotionPattern.ROW_BENT, MotionEquipment.BARBELL)
        MuscleGroup.SHOULDERS -> ExerciseMotion(MotionPattern.OVERHEAD_PRESS, MotionEquipment.DUMBBELL)
        MuscleGroup.BICEPS -> ExerciseMotion(MotionPattern.CURL, MotionEquipment.DUMBBELL)
        MuscleGroup.TRICEPS -> ExerciseMotion(MotionPattern.TRICEP_PUSHDOWN, MotionEquipment.CABLE)
        MuscleGroup.CALVES -> ExerciseMotion(MotionPattern.CALF_RAISE, MotionEquipment.NONE)
        MuscleGroup.CORE -> ExerciseMotion(MotionPattern.PLANK, MotionEquipment.BODYWEIGHT)
        MuscleGroup.FULL_BODY -> ExerciseMotion(MotionPattern.DEADLIFT, MotionEquipment.BARBELL)
        MuscleGroup.OTHER -> ExerciseMotion(MotionPattern.IDLE, MotionEquipment.NONE)
    }
}
