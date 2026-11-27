package com.strength.app.ui.screens.progress

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.domain.stats.DeltaTrend
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.LargeHeader
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.components.SegmentedControl
import com.strength.app.ui.components.SelectableChip
import com.strength.app.ui.components.StatTile
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.components.charts.ConsistencyHeatmap
import com.strength.app.ui.components.charts.DensityTrendChart
import com.strength.app.ui.components.charts.ExerciseProgressChart
import com.strength.app.ui.components.charts.MuscleGroupBarChart
import com.strength.app.ui.components.charts.WeeklyTonnageChart
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.AmoledSurface
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val timeRange by viewModel.selectedTimeRange.collectAsState()
    val musclePeriod by viewModel.selectedMusclePeriod.collectAsState()
    val finishedSessions by viewModel.finishedSessions.collectAsState()
    val exercisesWithHistory by viewModel.exercisesWithHistory.collectAsState()
    val selectedExercise by viewModel.selectedExercise.collectAsState()
    val exerciseMetric by viewModel.exerciseMetric.collectAsState()

    LaunchedEffect(selectedExercise, exercisesWithHistory) {
        if (selectedExercise == null && exercisesWithHistory.isNotEmpty()) {
            viewModel.selectExercise(exercisesWithHistory.first())
        }
    }

    val currentEx = selectedExercise
    val currentExercisePRs = remember(currentEx?.id, finishedSessions) {
        currentEx?.let { viewModel.calculateExercisePRs(it.id) }
    }
    val currentExerciseChartPoints = remember(currentEx?.id, exerciseMetric, finishedSessions) {
        currentEx?.let { viewModel.calculateExerciseChartPoints(it.id, exerciseMetric) } ?: emptyList()
    }
    val currentExerciseHistory = remember(currentEx?.id, finishedSessions) {
        currentEx?.let { viewModel.getExerciseHistory(it.id) } ?: emptyList()
    }

    var showExercisePicker by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LargeHeader(title = "Progreso")
                if (finishedSessions.isNotEmpty()) {
                    SegmentedControl(
                        options = ProgressTab.entries.toList(),
                        selected = selectedTab,
                        onSelect = { viewModel.selectTab(it) },
                        label = { it.label },
                        modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs)
                    )
                }
            }
        }
    ) { innerPadding ->
        if (finishedSessions.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Insights,
                title = "Aún no hay datos",
                message = "Completa algunas sesiones para ver tu volumen, constancia y récords.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (selectedTab == ProgressTab.GLOBAL) {
                item(key = "range") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TimeRange.entries.forEach { range ->
                            SelectableChip(
                                text = range.label,
                                selected = range == timeRange,
                                onClick = { viewModel.selectTimeRange(range) }
                            )
                        }
                    }
                }

                item(key = "kpis") {
                    val kpis = viewModel.calculateGlobalKpis(viewModel.getFilteredSessions(timeRange))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            StatTile("Sesiones", "${kpis.totalSessions}", Modifier.weight(1f))
                            StatTile(
                                "Frecuencia",
                                Fmt.oneDecimal(kpis.avgWeeklyFrequency),
                                Modifier.weight(1f),
                                accent = AccentSuccess,
                                caption = "sesiones / semana"
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            StatTile("Duración media", "${kpis.avgSessionDurationMin.toInt()} min", Modifier.weight(1f))
                            StatTile(
                                "Densidad",
                                Fmt.integer(kpis.avgDensity),
                                Modifier.weight(1f),
                                caption = "kg / minuto"
                            )
                        }
                    }
                }

                item(key = "heatmap") {
                    val heatmapData = remember(finishedSessions) { viewModel.calculateHeatmapData() }
                    AmoledCard { ConsistencyHeatmap(activityData = heatmapData) }
                }

                item(key = "muscles") {
                    val muscleData = viewModel.calculateMuscleGroupSets(musclePeriod)
                    AmoledCard {
                        Text(
                            text = "Series efectivas por músculo",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        SegmentedControl(
                            options = MuscleGroupPeriod.entries.toList(),
                            selected = musclePeriod,
                            onSelect = { viewModel.selectMusclePeriod(it) },
                            label = { it.label },
                            height = 32.dp
                        )
                        Spacer(modifier = Modifier.height(Spacing.lg))
                        MuscleGroupBarChart(data = muscleData)
                    }
                }

                item(key = "tonnage") {
                    AmoledCard { WeeklyTonnageChart(data = viewModel.calculateWeeklyTonnage(timeRange)) }
                }

                item(key = "density") {
                    AmoledCard { DensityTrendChart(data = viewModel.calculateDensityTrend(timeRange)) }
                }
            } else {
                item(key = "picker") {
                    ExercisePickerButton(
                        selectedExercise = selectedExercise,
                        onClick = { showExercisePicker = true }
                    )
                }

                val prs = currentExercisePRs
                if (selectedExercise != null && prs != null) {
                    item(key = "prs") {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            SectionLabel(text = "Récords personales")
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                StatTile(
                                    "1RM estimado",
                                    prs.bestEstimated1RM?.let { "${Fmt.weight(Math.round(it * 2) / 2.0)} kg" } ?: "—",
                                    Modifier.weight(1f),
                                    accent = AccentSuccess
                                )
                                StatTile(
                                    "Peso máximo",
                                    prs.maxWeight?.let { "${Fmt.weight(it)} kg" } ?: "—",
                                    Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                StatTile(
                                    "Mejor serie",
                                    prs.bestSetVolume?.let { Fmt.volume(it) } ?: "—",
                                    Modifier.weight(1f),
                                    caption = "peso × reps"
                                )
                                StatTile(
                                    "Mejor sesión",
                                    prs.bestSessionVolume?.let { Fmt.volume(it) } ?: "—",
                                    Modifier.weight(1f),
                                    caption = "volumen total"
                                )
                            }
                        }
                    }

                    item(key = "chart") {
                        AmoledCard {
                            ExerciseProgressChart(
                                points = currentExerciseChartPoints,
                                selectedMetric = exerciseMetric,
                                onMetricSelect = { viewModel.selectExerciseMetric(it) }
                            )
                        }
                    }

                    item(key = "historyLabel") {
                        SectionLabel(
                            text = "Historial · ${Fmt.plural(currentExerciseHistory.size, "sesión", "sesiones")}",
                            modifier = Modifier.padding(top = Spacing.xs)
                        )
                    }

                    items(currentExerciseHistory.reversed(), key = { it.sessionId }) { entry ->
                        HistoryEntryCard(entry)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(Spacing.xl)) }
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = exercisesWithHistory,
            onDismiss = { showExercisePicker = false },
            onSelect = {
                viewModel.selectExercise(it)
                showExercisePicker = false
            }
        )
    }
}

@Composable
private fun HistoryEntryCard(entry: ExerciseHistoryEntry) {
    val (trendColor, icon, trendLabel) = when (entry.trend) {
        DeltaTrend.UP -> Triple(AccentSuccess, Icons.AutoMirrored.Filled.TrendingUp, "Mejora")
        DeltaTrend.EQUAL -> Triple(TextSecondary, Icons.AutoMirrored.Filled.TrendingFlat, "Igual")
        DeltaTrend.DOWN -> Triple(AccentDestructive, Icons.AutoMirrored.Filled.TrendingDown, "Descenso")
    }
    AmoledCard(contentPadding = Spacing.md + Spacing.xs) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.dateFormatted, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    text = entry.sessionName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(icon, contentDescription = trendLabel, tint = trendColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = entry.best1RM?.let { "${Fmt.weight(Math.round(it * 2) / 2.0)} kg" } ?: Fmt.volume(entry.dayVolume),
                style = MaterialTheme.typography.labelLarge,
                color = trendColor
            )
        }
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = entry.sets.joinToString("   ") { s -> (if (s.isWarmup) "C " else "") + Fmt.set(s.weightKg, s.reps) },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun ExercisePickerButton(selectedExercise: ExerciseEntity?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.lg),
        color = AmoledSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, com.strength.app.ui.theme.AmoledBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedExercise != null) {
                ExerciseThumb(exercise = selectedExercise, size = 44.dp)
                Spacer(modifier = Modifier.width(Spacing.md))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedExercise?.name ?: "Selecciona un ejercicio",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selectedExercise != null) {
                    Text(
                        text = selectedExercise.muscleGroup.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Icon(Icons.Default.UnfoldMore, contentDescription = "Cambiar ejercicio", tint = TextSecondary)
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onSelect: (ExerciseEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, exercises) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) exercises else exercises.filter { it.normalizedName.contains(q) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = { Text("Ejercicio", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column {
                StrengthTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Buscar",
                    leadingIcon = Icons.Default.Search
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            onClick = { onSelect(ex) },
                            color = Color.Transparent,
                            shape = RoundedCornerShape(Radius.md),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumb(exercise = ex, size = 36.dp)
                                Spacer(modifier = Modifier.width(Spacing.md))
                                Column {
                                    Text(ex.name, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text(ex.muscleGroup.displayName, style = MaterialTheme.typography.bodySmall, color = TextDisabled)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar", color = TextSecondary) }
        }
    )
}
