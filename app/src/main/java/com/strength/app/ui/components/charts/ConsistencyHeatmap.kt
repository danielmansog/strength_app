package com.strength.app.ui.components.charts

import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.util.Fmt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class DayActivity(
    val date: LocalDate,
    val tonnage: Double
)

@Composable
fun ConsistencyHeatmap(
    activityData: Map<LocalDate, Double>,
    modifier: Modifier = Modifier,
    weeksCount: Int = 16
) {
    val today = remember { LocalDate.now() }
    val maxTonnage = remember(activityData) {
        val nonZero = activityData.values.filter { it > 0.0 }
        if (nonZero.isNotEmpty()) nonZero.max() else 1000.0
    }

    // Determine the start date: (weeksCount - 1) weeks ago from current Monday
    val dayOfWeekValue = today.dayOfWeek.value // 1 = Monday, 7 = Sunday
    val currentWeekMonday = today.minusDays((dayOfWeekValue - 1).toLong())
    val startMonday = currentWeekMonday.minusWeeks((weeksCount - 1).toLong())

    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Consistencia · $weeksCount semanas",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = "Menos", fontSize = 10.sp, color = TextDisabled)
                val legendColors = listOf(
                    AmoledElevated,
                    AccentSuccess.copy(alpha = 0.28f),
                    AccentSuccess.copy(alpha = 0.5f),
                    AccentSuccess.copy(alpha = 0.75f),
                    AccentSuccess
                )
                legendColors.forEach { col ->
                    Canvas(modifier = Modifier.width(10.dp).height(10.dp)) {
                        drawRoundRect(
                            color = col,
                            size = size,
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                }
                Text(text = "Más", fontSize = 10.sp, color = TextDisabled)
            }
        }

        Row(
            modifier = Modifier
                .padding(top = 10.dp)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.Top
        ) {
            // Day of week labels (L, M, X, J, V, S, D)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                val labels = listOf("L", "M", "X", "J", "V", "S", "D")
                labels.forEach { dayLetter ->
                    Text(
                        text = dayLetter,
                        fontSize = 9.sp,
                        color = TextDisabled,
                        modifier = Modifier.height(13.dp)
                    )
                }
            }

            // Canvas drawing weeks and days
            val cellSize = 13.dp
            val cellSpacing = 4.dp
            val totalWidth = (cellSize + cellSpacing) * weeksCount
            val totalHeight = (cellSize + cellSpacing) * 7

            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .height(totalHeight)
            ) {
                val cellPx = cellSize.toPx()
                val spacingPx = cellSpacing.toPx()
                val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())

                for (w in 0 until weeksCount) {
                    val weekStart = startMonday.plusWeeks(w.toLong())
                    for (d in 0 until 7) {
                        val cellDate = weekStart.plusDays(d.toLong())
                        if (cellDate.isAfter(today)) {
                            continue
                        }

                        val tonnage = activityData[cellDate] ?: 0.0
                        val color = when {
                            tonnage <= 0.0 -> AmoledElevated
                            tonnage < maxTonnage * 0.25 -> AccentSuccess.copy(alpha = 0.28f)
                            tonnage < maxTonnage * 0.50 -> AccentSuccess.copy(alpha = 0.5f)
                            tonnage < maxTonnage * 0.75 -> AccentSuccess.copy(alpha = 0.75f)
                            else -> AccentSuccess
                        }

                        val left = w * (cellPx + spacingPx)
                        val top = d * (cellPx + spacingPx)

                        drawRoundRect(
                            color = color,
                            topLeft = Offset(left, top),
                            size = Size(cellPx, cellPx),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }
    }
}
