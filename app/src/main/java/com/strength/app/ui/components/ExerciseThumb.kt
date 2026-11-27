package com.strength.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.ui.components.exercise.ExerciseAnimation
import com.strength.app.ui.components.exercise.ExerciseMotionMapping
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.Radius

/** Miniatura animada de un ejercicio sobre un fondo redondeado. */
@Composable
fun ExerciseThumb(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val motion = remember(exercise.id, exercise.name, exercise.muscleGroup) { ExerciseMotionMapping.motionFor(exercise) }
    Box(
        modifier = modifier
            .size(size)
            .background(AmoledElevated, RoundedCornerShape(Radius.md)),
        contentAlignment = Alignment.Center
    ) {
        ExerciseAnimation(
            motion = motion,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.08f)
        )
    }
}
