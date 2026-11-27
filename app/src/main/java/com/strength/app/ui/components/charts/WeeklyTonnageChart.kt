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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.domain.stats.WeeklyTonnagePoint
import com.strength.app.ui.theme.AccentSobrio
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun WeeklyTonnageChart(
    data: List<WeeklyTonnagePoint>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Text(
            text = "Sin datos de volumen semanal",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        return
    }

    val maxTonnage = remember(data) {
        val max = data.maxOfOrNull { it.tonnage } ?: 0.0
        if (max > 0.0) max * 1.15 else 1000.0
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Volumen semanal",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            val latest = data.lastOrNull()?.tonnage ?: 0.0
            Text(
                text = "${Fmt.integer(latest)} kg esta semana",
                style = MaterialTheme.typography.labelMedium,
                color = AccentSuccess
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(top = 16.dp, bottom = 4.dp)
        ) {
            val width = size.width
            val height = size.height
            val barCount = data.size
            val barSpacing = 8.dp.toPx()
            val totalSpacing = barSpacing * (barCount + 1)
            val barWidth = ((width - totalSpacing) / barCount).coerceAtLeast(6.dp.toPx())

            // Gridline at 50% and 100%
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

            data.forEachIndexed { index, point ->
                val barHeight = ((point.tonnage / maxTonnage) * height).toFloat().coerceIn(2f, height)
                val left = barSpacing + index * (barWidth + barSpacing)
                val top = height - barHeight

                val isLatest = index == data.lastIndex
                val color = if (isLatest) AccentSuccess else AccentSobrio.copy(alpha = 0.8f)

                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }

        // Labels row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstLabel = data.firstOrNull()?.weekLabel ?: ""
            val lastLabel = data.lastOrNull()?.weekLabel ?: ""
            Text(text = firstLabel, fontSize = 10.sp, color = TextDisabled)
            Text(text = lastLabel, fontSize = 10.sp, color = TextDisabled)
        }
    }
}
