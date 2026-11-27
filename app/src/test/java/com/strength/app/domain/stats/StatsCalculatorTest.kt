package com.strength.app.domain.stats

import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.local.relation.WorkoutSetWithExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsCalculatorTest {

    @Test
    fun estimate1RM_epleyFormula_verifiesBoundaryCases() {
        // 1 rep returns exact weight
        assertEquals(100.0, StatsCalculator.estimate1RM(100.0, 1)!!, 0.001)

        // 5 reps: 100 * (1 + 5/30) = 116.6666...
        val expected5Reps = 100.0 * (1.0 + 5.0 / 30.0)
        assertEquals(expected5Reps, StatsCalculator.estimate1RM(100.0, 5)!!, 0.001)

        // 12 reps: 100 * (1 + 12/30) = 140.0
        val expected12Reps = 100.0 * (1.0 + 12.0 / 30.0)
        assertEquals(expected12Reps, StatsCalculator.estimate1RM(100.0, 12)!!, 0.001)

        // > 12 reps returns null (avoid curve distortion on high-rep endurance sets)
        assertNull(StatsCalculator.estimate1RM(100.0, 13))
        assertNull(StatsCalculator.estimate1RM(100.0, 20))

        // Non-positive reps or weight returns null
        assertNull(StatsCalculator.estimate1RM(100.0, 0))
        assertNull(StatsCalculator.estimate1RM(100.0, -2))
        assertNull(StatsCalculator.estimate1RM(0.0, 5))
        assertNull(StatsCalculator.estimate1RM(-50.0, 5))
    }

    @Test
    fun sessionTonnage_filtersIncompleteAndWarmupSets() {
        val sets = listOf(
            WorkoutSetEntity(
                sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 1,
                weightKg = 50.0, reps = 10, isWarmup = true, isCompleted = true // Warmup: ignored
            ),
            WorkoutSetEntity(
                sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 2,
                weightKg = 100.0, reps = 5, isWarmup = false, isCompleted = true // Effective: 500 kg
            ),
            WorkoutSetEntity(
                sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 3,
                weightKg = 80.0, reps = 10, isWarmup = false, isCompleted = true // Effective: 800 kg
            ),
            WorkoutSetEntity(
                sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 4,
                weightKg = 90.0, reps = 8, isWarmup = false, isCompleted = false // Incomplete: ignored
            )
        )

        val tonnage = StatsCalculator.sessionTonnage(sets)
        assertEquals(1300.0, tonnage, 0.001)
    }

    @Test
    fun sessionDensity_calculatesCorrectlyAndSafeguardsZeroDuration() {
        val tonnage = 1200.0
        val duration30Min = 30.0
        assertEquals(40.0, StatsCalculator.sessionDensity(tonnage, duration30Min), 0.001)

        // Duration <= 1.0 clamped to 1.0 to avoid division by zero
        assertEquals(1200.0, StatsCalculator.sessionDensity(tonnage, 0.5), 0.001)
        assertEquals(1200.0, StatsCalculator.sessionDensity(tonnage, 0.0), 0.001)
    }

    @Test
    fun calculateMuscleGroupSets_countsOnlyEffectiveSetsByMuscleGroup() {
        val chestEx = ExerciseEntity(id = 1, name = "Press Banca", muscleGroup = MuscleGroup.CHEST)
        val backEx = ExerciseEntity(id = 2, name = "Dominadas", muscleGroup = MuscleGroup.BACK)

        val items = listOf(
            WorkoutSetWithExercise(
                set = WorkoutSetEntity(sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 80.0, reps = 8, isWarmup = false, isCompleted = true),
                exercise = chestEx
            ),
            WorkoutSetWithExercise(
                set = WorkoutSetEntity(sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 2, weightKg = 80.0, reps = 8, isWarmup = false, isCompleted = true),
                exercise = chestEx
            ),
            WorkoutSetWithExercise(
                set = WorkoutSetEntity(sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 3, weightKg = 50.0, reps = 10, isWarmup = true, isCompleted = true), // Warmup
                exercise = chestEx
            ),
            WorkoutSetWithExercise(
                set = WorkoutSetEntity(sessionId = 1, exerciseId = 2, exerciseOrder = 1, setOrder = 1, weightKg = 20.0, reps = 6, isWarmup = false, isCompleted = true),
                exercise = backEx
            )
        )

        val counts = StatsCalculator.calculateMuscleGroupSets(items)
        assertEquals(2, counts[MuscleGroup.CHEST])
        assertEquals(1, counts[MuscleGroup.BACK])
        assertNull(counts[MuscleGroup.QUADS])
    }

    @Test
    fun isNewPR_detectsWeightAndEpleyRecordsCorrectly() {
        val priorSets = listOf(
            WorkoutSetEntity(sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 100.0, reps = 5, isWarmup = false, isCompleted = true)
        )
        // Prior: weight 100.0, 1RM = 100 * (1 + 5/30) = 116.666

        // 1. Warmup is never a PR
        val warmupSet = WorkoutSetEntity(sessionId = 2, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 120.0, reps = 5, isWarmup = true, isCompleted = true)
        assertFalse(StatsCalculator.isNewPR(warmupSet, priorSets))

        // 2. Absolute weight record: 105 kg x 1 rep (Weight PR even if 1RM 105 < 116.66)
        val weightRecordSet = WorkoutSetEntity(sessionId = 2, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 105.0, reps = 1, isWarmup = false, isCompleted = true)
        assertTrue(StatsCalculator.isNewPR(weightRecordSet, priorSets))

        // 3. Epley 1RM record: 100 kg x 8 reps -> 100 * (1 + 8/30) = 126.66 > 116.66
        val epleyRecordSet = WorkoutSetEntity(sessionId = 2, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 100.0, reps = 8, isWarmup = false, isCompleted = true)
        assertTrue(StatsCalculator.isNewPR(epleyRecordSet, priorSets))

        // 4. Inferior set: 90 kg x 5 reps -> Not a PR
        val inferiorSet = WorkoutSetEntity(sessionId = 2, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 90.0, reps = 5, isWarmup = false, isCompleted = true)
        assertFalse(StatsCalculator.isNewPR(inferiorSet, priorSets))

        // 5. First set ever (empty prior sets) is always a PR
        assertTrue(StatsCalculator.isNewPR(priorSets[0], emptyList()))
    }

    @Test
    fun calculateSessionDelta_evaluatesProgressionBetweenSessions() {
        val prevSession = listOf(
            WorkoutSetEntity(sessionId = 1, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 80.0, reps = 8, isWarmup = false, isCompleted = true)
        )
        // 80 * (1 + 8/30) = 101.33

        // Session with higher 1RM
        val upSession = listOf(
            WorkoutSetEntity(sessionId = 2, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 82.5, reps = 8, isWarmup = false, isCompleted = true)
        )
        assertEquals(DeltaTrend.UP, StatsCalculator.calculateSessionDelta(upSession, prevSession))

        // Session with lower 1RM
        val downSession = listOf(
            WorkoutSetEntity(sessionId = 3, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 75.0, reps = 8, isWarmup = false, isCompleted = true)
        )
        assertEquals(DeltaTrend.DOWN, StatsCalculator.calculateSessionDelta(downSession, prevSession))

        // Session with identical 1RM
        val equalSession = listOf(
            WorkoutSetEntity(sessionId = 4, exerciseId = 1, exerciseOrder = 0, setOrder = 1, weightKg = 80.0, reps = 8, isWarmup = false, isCompleted = true)
        )
        assertEquals(DeltaTrend.EQUAL, StatsCalculator.calculateSessionDelta(equalSession, prevSession))
    }
}
