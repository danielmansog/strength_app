package com.strength.app.ui.components.exercise

import androidx.compose.ui.geometry.Offset
import com.strength.app.data.local.SeedData
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseMotionMappingTest {

    @Test
    fun everySeededExercise_hasItsOwnAnimation() {
        val missing = SeedData.initialExercises
            .filterNot { ExerciseMotionMapping.hasExplicitMotion(it) }
            .map { it.name }
        assertTrue("Ejercicios sin animación propia: $missing", missing.isEmpty())
    }

    @Test
    fun userExercise_fallsBackToMuscleGroupAnimation() {
        val custom = ExerciseEntity(name = "Mi ejercicio raro", muscleGroup = MuscleGroup.BICEPS)
        assertTrue(!ExerciseMotionMapping.hasExplicitMotion(custom))
        assertTrue(ExerciseMotionMapping.motionFor(custom).pattern == MotionPattern.CURL)
    }

    @Test
    fun customNamedExercises_inferMatchingPattern() {
        val cases = listOf(
            ExerciseEntity(name = "Sentadilla Búlgara", muscleGroup = MuscleGroup.QUADS) to MotionPattern.BULGARIAN_SPLIT_SQUAT,
            ExerciseEntity(name = "Remo apoyado en banco", muscleGroup = MuscleGroup.BACK) to MotionPattern.ROW_CHEST_SUPPORTED,
            ExerciseEntity(name = "Remo con pecho apoyado con mancuernas", muscleGroup = MuscleGroup.BACK) to MotionPattern.ROW_CHEST_SUPPORTED,
            ExerciseEntity(name = "Flexiones", muscleGroup = MuscleGroup.CHEST) to MotionPattern.PUSHUP,
            ExerciseEntity(name = "Press de pecho en máquina", muscleGroup = MuscleGroup.CHEST) to MotionPattern.CHEST_PRESS_MACHINE,
            ExerciseEntity(name = "Pec Deck", muscleGroup = MuscleGroup.CHEST) to MotionPattern.PEC_DECK,
            ExerciseEntity(name = "Encogimientos de trapecio", muscleGroup = MuscleGroup.BACK) to MotionPattern.SHRUG,
            ExerciseEntity(name = "Hiperextensiones lumbares", muscleGroup = MuscleGroup.BACK) to MotionPattern.BACK_EXTENSION,
            ExerciseEntity(name = "Patada de glúteo en polea", muscleGroup = MuscleGroup.GLUTES) to MotionPattern.GLUTE_KICKBACK,
            ExerciseEntity(name = "Elevaciones frontales", muscleGroup = MuscleGroup.SHOULDERS) to MotionPattern.FRONT_RAISE,
            ExerciseEntity(name = "Remo al mentón", muscleGroup = MuscleGroup.SHOULDERS) to MotionPattern.UPRIGHT_ROW,
            ExerciseEntity(name = "Patada de tríceps", muscleGroup = MuscleGroup.TRICEPS) to MotionPattern.TRICEP_KICKBACK,
            ExerciseEntity(name = "Pullover con mancuerna", muscleGroup = MuscleGroup.BACK) to MotionPattern.DB_PULLOVER,
            ExerciseEntity(name = "Crunch abdominal en suelo", muscleGroup = MuscleGroup.CORE) to MotionPattern.FLOOR_CRUNCH
        )
        for ((exercise, expected) in cases) {
            assertEquals("Mapeo incorrecto para ${exercise.name}", expected, ExerciseMotionMapping.motionFor(exercise).pattern)
        }
    }

    @Test
    fun everyPattern_hasDefinitionWithPointsInsideTheBox() {
        val margin = -0.02f..1.02f
        for (pattern in MotionPattern.entries) {
            val def = motionDef(pattern)
            assertTrue("$pattern: duración", def.durationMillis > 0)
            for (pose in listOf(def.poseA, def.poseB)) {
                val points: List<Offset> = listOf(
                    pose.head, pose.neck, pose.hip,
                    pose.elbowN, pose.handN, pose.kneeN, pose.footN, pose.toeN,
                    pose.elbowF, pose.handF, pose.kneeF, pose.footF, pose.toeF
                )
                for (p in points) {
                    assertTrue("$pattern fuera de caja: $p", p.x in margin && p.y in margin)
                }
            }
        }
    }
}
