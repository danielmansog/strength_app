package com.strength.app.data.local

import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup

object SeedData {
    val initialExercises: List<ExerciseEntity> = listOf(
        // Pecho (Chest)
        ExerciseEntity(name = "Press de Banca con Barra", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Press Inclinado con Mancuernas", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Press Inclinado con Barra", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Press Declinado", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Aperturas con Mancuernas", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Cruces en Polea", muscleGroup = MuscleGroup.CHEST),
        ExerciseEntity(name = "Fondos en Paralelas", muscleGroup = MuscleGroup.CHEST),

        // Pierna - Cuádriceps (Quads)
        ExerciseEntity(name = "Sentadilla con Barra", muscleGroup = MuscleGroup.QUADS),
        ExerciseEntity(name = "Prensa de Piernas", muscleGroup = MuscleGroup.QUADS),
        ExerciseEntity(name = "Sentadilla Hack", muscleGroup = MuscleGroup.QUADS),
        ExerciseEntity(name = "Extensión de Cuádriceps en Máquina", muscleGroup = MuscleGroup.QUADS),
        ExerciseEntity(name = "Zancadas con Mancuernas", muscleGroup = MuscleGroup.QUADS),

        // Pierna - Isquiosurales y Glúteos (Hamstrings & Glutes)
        ExerciseEntity(name = "Peso Muerto Rumano", muscleGroup = MuscleGroup.HAMSTRINGS),
        ExerciseEntity(name = "Curl Femoral Tumbado", muscleGroup = MuscleGroup.HAMSTRINGS),
        ExerciseEntity(name = "Curl Femoral Sentado", muscleGroup = MuscleGroup.HAMSTRINGS),
        ExerciseEntity(name = "Hip Thrust con Barra", muscleGroup = MuscleGroup.GLUTES),
        ExerciseEntity(name = "Abductor en Máquina", muscleGroup = MuscleGroup.GLUTES),

        // Espalda (Back)
        ExerciseEntity(name = "Peso Muerto Convencional", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Dominadas", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Remo con Barra", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Remo Gironda en Polea", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Jalón al Pecho en Polea", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Remo con Mancuerna a una Mano", muscleGroup = MuscleGroup.BACK),
        ExerciseEntity(name = "Pullover en Polea Alta", muscleGroup = MuscleGroup.BACK),

        // Hombros (Shoulders)
        ExerciseEntity(name = "Press Militar con Barra", muscleGroup = MuscleGroup.SHOULDERS),
        ExerciseEntity(name = "Press de Hombros con Mancuernas", muscleGroup = MuscleGroup.SHOULDERS),
        ExerciseEntity(name = "Elevaciones Laterales con Mancuernas", muscleGroup = MuscleGroup.SHOULDERS),
        ExerciseEntity(name = "Elevaciones Laterales en Polea", muscleGroup = MuscleGroup.SHOULDERS),
        ExerciseEntity(name = "Pájaros con Mancuernas (Deltoides Posterior)", muscleGroup = MuscleGroup.SHOULDERS),
        ExerciseEntity(name = "Face Pull en Polea", muscleGroup = MuscleGroup.SHOULDERS),

        // Brazos - Bíceps (Biceps)
        ExerciseEntity(name = "Curl de Bíceps con Barra", muscleGroup = MuscleGroup.BICEPS),
        ExerciseEntity(name = "Curl Martillo con Mancuernas", muscleGroup = MuscleGroup.BICEPS),
        ExerciseEntity(name = "Curl en Banco Inclinado", muscleGroup = MuscleGroup.BICEPS),
        ExerciseEntity(name = "Curl Predicador en Banco Scott", muscleGroup = MuscleGroup.BICEPS),

        // Brazos - Tríceps (Triceps)
        ExerciseEntity(name = "Extensión de Tríceps en Polea Alta", muscleGroup = MuscleGroup.TRICEPS),
        ExerciseEntity(name = "Press Francés con Barra Z", muscleGroup = MuscleGroup.TRICEPS),
        ExerciseEntity(name = "Extensión de Tríceps sobre la Cabeza con Cuerda", muscleGroup = MuscleGroup.TRICEPS),
        ExerciseEntity(name = "Fondos entre Bancos", muscleGroup = MuscleGroup.TRICEPS),

        // Gemelos (Calves)
        ExerciseEntity(name = "Elevación de Talones de Pie", muscleGroup = MuscleGroup.CALVES),
        ExerciseEntity(name = "Elevación de Talones Sentado", muscleGroup = MuscleGroup.CALVES),

        // Core / Abdomen
        ExerciseEntity(name = "Crunch Abdominal en Polea", muscleGroup = MuscleGroup.CORE),
        ExerciseEntity(name = "Elevación de Piernas Colgado", muscleGroup = MuscleGroup.CORE),
        ExerciseEntity(name = "Rueda Abdominal", muscleGroup = MuscleGroup.CORE),
        ExerciseEntity(name = "Plancha Abdominal", muscleGroup = MuscleGroup.CORE)
    )
}
