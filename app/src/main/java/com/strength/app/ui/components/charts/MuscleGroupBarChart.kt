package com.strength.app.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary

@Composable
fun MuscleGroupBarChart(
    data: Map<MuscleGroup, Int>,
    modifier: Modifier = Modifier
) {
    val sortedData = remember(data) {
        data.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
    }

    val maxCount = remember(sortedData) {
        maxOf(1, sortedData.maxOfOrNull { it.value } ?: 1)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (sortedData.isEmpty()) {
            Text(
                text = "Sin series registradas en el período",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            sortedData.forEach { (muscle, count) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = muscle.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(110.dp)
                    )

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        val barWidth = size.width * (count.toFloat() / maxCount.toFloat())
                        // Background track
                        drawRoundRect(
                            color = AmoledElevated,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        // Filled bar
                        drawRoundRect(
                            color = AccentSuccess,
                            topLeft = Offset.Zero,
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }

                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AccentSuccess,
                        modifier = Modifier.width(28.dp)
                    )
                }
            }
        }
    }
}
