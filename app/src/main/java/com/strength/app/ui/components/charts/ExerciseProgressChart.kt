package com.strength.app.ui.components.charts

import com.strength.app.ui.util.Fmt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.ui.theme.AccentSobrio
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import java.util.Locale

enum class ExerciseChartMetric(val label: String, val unit: String) {
    ESTIMATED_1RM("1RM est.", "kg"),
    MAX_WEIGHT("Peso máx.", "kg"),
    SESSION_VOLUME("Volumen", "kg")
}

data class ExerciseMetricPoint(
    val dateLabel: String,
    val epochMillis: Long,
    val value: Double
)

@Composable
fun ExerciseProgressChart(
    points: List<ExerciseMetricPoint>,
    selectedMetric: ExerciseChartMetric,
    onMetricSelect: (ExerciseChartMetric) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPointIndex by remember(points, selectedMetric) {
        mutableStateOf<Int?>(points.indices.lastOrNull())
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Selector de métrica
        com.strength.app.ui.components.SegmentedControl(
            options = ExerciseChartMetric.entries.toList(),
            selected = selectedMetric,
            onSelect = onMetricSelect,
            label = { it.label }
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (points.isEmpty()) {
            Text(
                text = "Sin registros para graficar",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(vertical = 24.dp)
            )
            return
        }

        val minValue = remember(points) {
            val min = points.minOfOrNull { it.value } ?: 0.0
            (min * 0.9).coerceAtLeast(0.0)
        }

        val maxValue = remember(points) {
            val max = points.maxOfOrNull { it.value } ?: 0.0
            if (max > 0.0) max * 1.1 else 100.0
        }

        // Active selection display
        val activePoint = selectedPointIndex?.let { points.getOrNull(it) } ?: points.last()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activePoint.dateLabel}: ${Fmt.oneDecimal(activePoint.value)} ${selectedMetric.unit}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AccentSuccess
            )

            Text(
                text = "Mín. ${Fmt.integer(minValue)} · Máx. ${Fmt.integer(maxValue)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextDisabled
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(points) {
                    detectTapGestures { tapOffset ->
                        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                        val tappedIndex = (tapOffset.x / stepX).toInt().coerceIn(0, points.lastIndex)
                        selectedPointIndex = tappedIndex
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val pointCount = points.size

            // Gridlines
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

            val valueRange = (maxValue - minValue).coerceAtLeast(1.0)

            if (pointCount == 1) {
                val y = height - (((points[0].value - minValue) / valueRange) * height).toFloat()
                drawCircle(
                    color = AccentSuccess,
                    radius = 6.dp.toPx(),
                    center = Offset(width / 2f, y)
                )
                return@Canvas
            }

            val stepX = width / (pointCount - 1)
            val chartPoints = points.mapIndexed { index, p ->
                val x = index * stepX
                val normalizedY = ((p.value - minValue) / valueRange).toFloat().coerceIn(0f, 1f)
                val y = height - (normalizedY * height)
                Offset(x, y)
            }

            val path = Path()
            chartPoints.forEachIndexed { i, pt ->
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
            chartPoints.forEachIndexed { i, pt ->
                val isSelected = i == selectedPointIndex
                if (isSelected) {
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = AccentSuccess,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                } else {
                    drawCircle(
                        color = AccentSuccess,
                        radius = 3.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}
