package com.strength.app.domain.stats

import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.local.relation.WorkoutSetWithExercise

enum class DeltaTrend {
    UP,
    EQUAL,
    DOWN
}

data class ExercisePRs(
    val bestEstimated1RM: Double?,
    val maxWeight: Double?,
    val bestSetVolume: Double?,
    val bestSessionVolume: Double?
)

data class WeeklyTonnagePoint(
    val weekStartEpochMillis: Long,
    val weekLabel: String,
    val tonnage: Double
)

data class DensityPoint(
    val sessionDateEpochMillis: Long,
    val sessionName: String,
    val density: Double
)

object StatsCalculator {

    fun isEffective(set: WorkoutSetEntity): Boolean {
        return set.isCompleted && !set.isWarmup
    }

    /**
     * Estimated 1RM via Epley formula:
     * - reps == 1 -> weightKg
     * - reps in 2..12 -> weightKg * (1.0 + reps / 30.0)
     * - reps > 12 or reps <= 0 or weightKg <= 0 -> null
     */
    fun estimate1RM(weightKg: Double, reps: Int): Double? {
        if (weightKg <= 0.0 || reps <= 0) return null
        return when (reps) {
            1 -> weightKg
            in 2..12 -> weightKg * (1.0 + reps / 30.0)
            else -> null
        }
    }

    fun setVolume(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        return weightKg * reps
    }

    fun sessionTonnage(sets: List<WorkoutSetEntity>): Double {
        return sets
            .filter { isEffective(it) }
            .sumOf { setVolume(it.weightKg, it.reps) }
    }

    fun sessionDensity(tonnage: Double, durationMinutes: Double): Double {
        val safeMinutes = maxOf(1.0, durationMinutes)
        return tonnage / safeMinutes
    }

    fun calculateMuscleGroupSets(setsWithExercise: List<WorkoutSetWithExercise>): Map<MuscleGroup, Int> {
        return setsWithExercise
            .filter { isEffective(it.set) }
            .groupBy { it.exercise.muscleGroup }
            .mapValues { it.value.size }
    }

    fun calculateExercisePRs(completedEffectiveSets: List<WorkoutSetEntity>): ExercisePRs {
        val effective = completedEffectiveSets.filter { isEffective(it) }
        if (effective.isEmpty()) {
            return ExercisePRs(
                bestEstimated1RM = null,
                maxWeight = null,
                bestSetVolume = null,
                bestSessionVolume = null
            )
        }

        val best1RM = effective.mapNotNull { estimate1RM(it.weightKg, it.reps) }.maxOrNull()
        val maxWeight = effective.maxOfOrNull { it.weightKg }
        val bestSetVol = effective.maxOfOrNull { setVolume(it.weightKg, it.reps) }
        val bestSessionVol = effective
            .groupBy { it.sessionId }
            .map { entry -> entry.value.sumOf { setVolume(it.weightKg, it.reps) } }
            .maxOrNull()

        return ExercisePRs(
            bestEstimated1RM = best1RM,
            maxWeight = maxWeight,
            bestSetVolume = bestSetVol,
            bestSessionVolume = bestSessionVol
        )
    }

    fun isNewPR(currentSet: WorkoutSetEntity, priorEffectiveSets: List<WorkoutSetEntity>): Boolean {
        if (!isEffective(currentSet)) return false
        val validPrior = priorEffectiveSets.filter { isEffective(it) }
        if (validPrior.isEmpty()) return true

        val priorMaxWeight = validPrior.maxOfOrNull { it.weightKg } ?: 0.0
        val weightPR = currentSet.weightKg > priorMaxWeight

        val current1RM = estimate1RM(currentSet.weightKg, currentSet.reps)
        val priorBest1RM = validPrior.mapNotNull { estimate1RM(it.weightKg, it.reps) }.maxOrNull()
        val epleyPR = current1RM != null && (priorBest1RM == null || current1RM > priorBest1RM)

        return weightPR || epleyPR
    }

    fun calculateSessionDelta(
        currentSessionSets: List<WorkoutSetEntity>,
        previousSessionSets: List<WorkoutSetEntity>
    ): DeltaTrend {
        val currEffective = currentSessionSets.filter { isEffective(it) }
        val prevEffective = previousSessionSets.filter { isEffective(it) }

        if (currEffective.isEmpty() && prevEffective.isEmpty()) return DeltaTrend.EQUAL
        if (prevEffective.isEmpty()) return DeltaTrend.UP
        if (currEffective.isEmpty()) return DeltaTrend.DOWN

        val curr1RM = currEffective.mapNotNull { estimate1RM(it.weightKg, it.reps) }.maxOrNull()
        val prev1RM = prevEffective.mapNotNull { estimate1RM(it.weightKg, it.reps) }.maxOrNull()

        return if (curr1RM != null && prev1RM != null) {
            when {
                curr1RM > prev1RM + 0.001 -> DeltaTrend.UP
                curr1RM < prev1RM - 0.001 -> DeltaTrend.DOWN
                else -> DeltaTrend.EQUAL
            }
        } else {
            val currVol = currEffective.sumOf { setVolume(it.weightKg, it.reps) }
            val prevVol = prevEffective.sumOf { setVolume(it.weightKg, it.reps) }
            when {
                currVol > prevVol + 0.001 -> DeltaTrend.UP
                currVol < prevVol - 0.001 -> DeltaTrend.DOWN
                else -> DeltaTrend.EQUAL
            }
        }
    }
}
