package com.strength.app.ui.components.charts

import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.util.Fmt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.domain.stats.DensityPoint
import com.strength.app.ui.theme.AccentSobrio
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun DensityTrendChart(
    data: List<DensityPoint>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Text(
            text = "Sin datos de densidad de sesión",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        return
    }

    val maxDensity = remember(data) {
        val max = data.maxOfOrNull { it.density } ?: 0.0
        if (max > 0.0) max * 1.2 else 100.0
    }

    val minDensity = remember(data) {
        val min = data.minOfOrNull { it.density } ?: 0.0
        (min * 0.8).coerceAtLeast(0.0)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Densidad (kg / min)",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            val avg = if (data.isNotEmpty()) data.map { it.density }.average() else 0.0
            Text(
                text = "Media: ${Fmt.oneDecimal(avg)} kg/min",
                style = MaterialTheme.typography.labelMedium,
                color = AccentSuccess
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(top = 16.dp, bottom = 8.dp)
        ) {
            val width = size.width
            val height = size.height
            val pointCount = data.size

            // Horizontal reference lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            drawLine(
                color = AmoledBorder,
                start = Offset(0f, height * 0.5f),
                end = Offset(width, height * 0.5f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )

            drawLine(
                color = AmoledBorder,
                start = Offset(0f, height),
                end = Offset(width, height),
                strokeWidth = 1.dp.toPx()
            )

            if (pointCount == 1) {
                val y = height - (((data[0].density - minDensity) / (maxDensity - minDensity).coerceAtLeast(1.0)) * height).toFloat()
                drawCircle(
                    color = AccentSuccess,
                    radius = 5.dp.toPx(),
                    center = Offset(width / 2f, y)
                )
                return@Canvas
            }

            val stepX = width / (pointCount - 1).coerceAtLeast(1)
            val path = Path()

            val points = data.mapIndexed { index, item ->
                val x = index * stepX
                val normalizedY = ((item.density - minDensity) / (maxDensity - minDensity).coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                val y = height - (normalizedY * height)
                Offset(x, y)
            }

            points.forEachIndexed { i, pt ->
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }

            // Draw line
            drawPath(
                path = path,
                color = AccentSuccess,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Draw points
            points.forEachIndexed { i, pt ->
                val isLast = i == points.lastIndex
                drawCircle(
                    color = if (isLast) AccentSuccess else AccentSobrio,
                    radius = if (isLast) 5.dp.toPx() else 3.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Sesiones anteriores", fontSize = 10.sp, color = TextDisabled)
            Text(text = "Reciente", fontSize = 10.sp, color = TextDisabled)
        }
    }
}
