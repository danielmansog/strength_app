package com.strength.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.service.RestTimerState
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Mini‑reproductor de la sesión en curso, visible sobre la barra inferior. */
@Composable
fun ActiveWorkoutBanner(
    visible: Boolean,
    sessionName: String,
    startedAt: Long,
    timerState: RestTimerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    completedSets: Int = 0,
    totalSets: Int = 0
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(visible, startedAt) {
        if (visible) {
            while (isActive) {
                currentTime = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val pulse = rememberInfiniteTransition(label = "livePulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        val elapsed = Fmt.clock((currentTime - startedAt) / 1000L)

        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            shape = RoundedCornerShape(Radius.lg),
            color = AmoledElevated,
            border = BorderStroke(1.dp, AmoledBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(dotAlpha)
                        .background(AccentSuccess, CircleShape)
                )
                Spacer(modifier = Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sessionName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val progressText = if (totalSets > 0) " · $completedSets/$totalSets series" else ""
                    Text(
                        text = "$elapsed$progressText",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
                if (timerState.isRunning) {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(horizontal = Spacing.sm)) {
                        Text(text = "Descanso", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = Fmt.clock(timerState.remainingSeconds.toLong()),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AccentSuccess
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Abrir entrenamiento",
                    tint = TextSecondary
                )
            }
        }
    }
}
