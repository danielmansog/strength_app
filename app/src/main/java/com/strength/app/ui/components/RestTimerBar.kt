package com.strength.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.service.RestTimerManager
import com.strength.app.service.RestTimerState
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.AmoledSurface
import com.strength.app.ui.theme.OverlineStyle
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt

/** Panel de descanso integrado en la sesión activa. */
@Composable
fun RestTimerBar(
    timerState: RestTimerState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    AnimatedVisibility(
        visible = timerState.isRunning,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        val total = maxOf(1, timerState.totalSeconds)
        val target = (timerState.remainingSeconds.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        val progress by animateFloatAsState(target, animationSpec = tween(900), label = "restProgress")

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            shape = RoundedCornerShape(Radius.lg),
            color = AmoledSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, AmoledBorder)
        ) {
            Column(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "DESCANSO", style = OverlineStyle, color = TextSecondary)
                        Text(
                            text = Fmt.clock(timerState.remainingSeconds.toLong()),
                            style = MaterialTheme.typography.headlineSmall,
                            color = AccentSuccess
                        )
                        if (timerState.exerciseName.isNotBlank()) {
                            Text(
                                text = timerState.exerciseName,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        TimerChip("−15") { RestTimerManager.subtractSeconds(context, 15) }
                        TimerChip("+15") { RestTimerManager.addSeconds(context, 15) }
                        Surface(
                            onClick = { RestTimerManager.skip(context) },
                            shape = RoundedCornerShape(Radius.sm),
                            color = AmoledElevated,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Saltar descanso", tint = TextPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.md))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = AccentSuccess,
                    trackColor = AmoledElevated,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }
    }
}

@Composable
private fun TimerChip(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.sm),
        color = AmoledElevated,
        modifier = Modifier.height(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(text = "${text}s", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        }
    }
}

