package com.strength.app.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.domain.stats.StatsCalculator
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.CompactHeader
import com.strength.app.ui.components.ConfirmDialog
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.SecondaryButton
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.components.StatItem
import com.strength.app.ui.components.StatStrip
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.components.SwipeToDeleteRow
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AccentWarning
import com.strength.app.ui.theme.AccentWarningMuted
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.AmoledSurface
import com.strength.app.ui.theme.OverlineStyle
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.launch

@Composable
fun SessionDetailScreen(
    viewModel: SessionDetailViewModel,
    onBack: () -> Unit,
    onNavigateToActiveWorkout: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionWithSets by viewModel.sessionWithSets.collectAsState()
    val hasActiveSession by viewModel.hasActiveSession.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val data = sessionWithSets
    if (data == null) {
        Box(modifier = Modifier.fillMaxSize().background(AmoledBlack), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = TextSecondary, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        }
        return
    }

    val session = data.session
    val setsWithEx = data.setsWithExercise

    val finishedAt = session.finishedAt ?: session.startedAt
    val durationSec = maxOf(0L, (finishedAt - session.startedAt) / 1000L)
    val effectiveSets = setsWithEx.map { it.set }.filter { StatsCalculator.isEffective(it) }
    val tonnage = StatsCalculator.sessionTonnage(effectiveSets)
    val grouped = remember(setsWithEx) {
        setsWithEx
            .groupBy { it.exercise.id }
            .values
            .sortedBy { list -> list.minOf { it.set.exerciseOrder } }
    }

    val repeat: () -> Unit = {
        if (hasActiveSession) {
            scope.launch { snackbarHostState.showSnackbar("Termina la sesión en curso antes de empezar otra") }
        } else {
            viewModel.repeatSession(onNavigateToActiveWorkout)
        }
    }

    val deleteSetWithUndo: (WorkoutSetEntity) -> Unit = { set ->
        viewModel.deleteSet(set.id)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Serie eliminada",
                actionLabel = "Deshacer",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreSet(set)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = AmoledElevated,
                    contentColor = TextPrimary,
                    actionColor = AccentSuccess
                )
            }
        },
        topBar = {
            CompactHeader(
                title = session.name,
                subtitle = Fmt.date(session.startedAt, "EEEE d 'de' MMMM yyyy · HH:mm"),
                onBack = onBack,
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = TextPrimary)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = AmoledElevated
                        ) {
                            DetailMenuItem("Repetir entrenamiento", Icons.Default.Replay) { menuExpanded = false; repeat() }
                            DetailMenuItem("Guardar como plantilla", Icons.AutoMirrored.Outlined.PlaylistAdd) {
                                menuExpanded = false
                                showSaveTemplateDialog = true
                            }
                            DetailMenuItem("Eliminar sesión", Icons.Default.Delete, AccentDestructive) {
                                menuExpanded = false
                                showDeleteDialog = true
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item(key = "stats") {
                StatStrip(
                    items = listOf(
                        StatItem("Duración", Fmt.duration(durationSec)),
                        StatItem("Series", "${effectiveSets.size}"),
                        StatItem("Volumen", Fmt.volumeCompact(tonnage), AccentSuccess)
                    )
                )
            }

            item(key = "notes") {
                var notesText by remember(session.id) { mutableStateOf(session.notes) }
                StrengthTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        viewModel.updateNotes(it)
                    },
                    label = "Notas",
                    placeholder = "¿Cómo fue la sesión?",
                    singleLine = false,
                    maxLines = 4
                )
            }

            item(key = "exercisesLabel") {
                SectionLabel(text = Fmt.plural(grouped.size, "ejercicio", "ejercicios"))
            }

            items(grouped, key = { it.first().exercise.id }) { list ->
                val exercise = list.first().exercise
                val sortedSets = list.map { it.set }.sortedBy { it.setOrder }
                val best1RM = sortedSets
                    .filter { StatsCalculator.isEffective(it) }
                    .mapNotNull { StatsCalculator.estimate1RM(it.weightKg, it.reps) }
                    .maxOrNull()

                AmoledCard(contentPadding = Spacing.md) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExerciseThumb(exercise = exercise, size = 40.dp)
                        Spacer(modifier = Modifier.width(Spacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = exercise.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(text = exercise.muscleGroup.displayName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        if (best1RM != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "1RM EST.", style = OverlineStyle, color = TextDisabled)
                                Text(
                                    text = "${Fmt.weight(Math.round(best1RM * 2) / 2.0)} kg",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AccentSuccess
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.md))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderCell("Serie", Modifier.width(36.dp))
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        HeaderCell("kg", Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(6.dp))
                        HeaderCell("Reps", Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        HeaderCell("1RM", Modifier.width(56.dp))
                    }

                    var workingIndex = 0
                    sortedSets.forEach { set ->
                        if (!set.isWarmup) workingIndex++
                        val setLabel = if (set.isWarmup) "C" else "$workingIndex"
                        key(set.id) {
                            SwipeToDeleteRow(onDelete = { deleteSetWithUndo(set) }) {
                                EditableSetRow(
                                    set = set,
                                    label = setLabel,
                                    onUpdate = { updated -> viewModel.updateSet(updated) }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "repeat") {
                SecondaryButton(
                    text = "Repetir este entrenamiento",
                    icon = Icons.Default.Replay,
                    contentColor = AccentSuccess,
                    onClick = repeat,
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.xs)
                )
            }

            item { Spacer(modifier = Modifier.height(Spacing.xl)) }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "¿Eliminar sesión?",
            message = "Se eliminará del historial junto con todas sus series. Esta acción no se puede deshacer.",
            confirmLabel = "Eliminar",
            destructive = true,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteSession(onBack)
            }
        )
    }

    if (showSaveTemplateDialog) {
        var name by remember { mutableStateOf(session.name) }
        AlertDialog(
            onDismissRequest = { showSaveTemplateDialog = false },
            containerColor = AmoledElevated,
            shape = RoundedCornerShape(Radius.xl),
            title = { Text("Guardar como plantilla", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "Se creará una plantilla con estos ejercicios, sus series y su rango de repeticiones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    StrengthTextField(value = name, onValueChange = { name = it }, label = "Nombre")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        showSaveTemplateDialog = false
                        viewModel.saveAsTemplate(name) {
                            scope.launch { snackbarHostState.showSnackbar("Plantilla «${name.trim()}» creada") }
                        }
                    }
                ) {
                    Text("Crear", fontWeight = FontWeight.Bold, color = if (name.isNotBlank()) AccentSuccess else TextDisabled)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplateDialog = false }) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun DetailMenuItem(text: String, icon: ImageVector, color: Color = TextPrimary, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) },
        onClick = onClick
    )
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier) {
    Text(
        text = text.uppercase(),
        style = OverlineStyle,
        color = TextDisabled,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun EditableSetRow(
    set: WorkoutSetEntity,
    label: String,
    onUpdate: (WorkoutSetEntity) -> Unit
) {
    var weightText by remember(set.id) { mutableStateOf(Fmt.weightInput(set.weightKg)) }
    LaunchedEffect(set.weightKg) {
        if ((Fmt.parseDecimal(weightText) ?: 0.0) != set.weightKg) weightText = Fmt.weightInput(set.weightKg)
    }
    var repsText by remember(set.id) { mutableStateOf(if (set.reps > 0) "${set.reps}" else "") }
    LaunchedEffect(set.reps) {
        if ((repsText.toIntOrNull() ?: 0) != set.reps) repsText = if (set.reps > 0) "${set.reps}" else ""
    }

    val est1RM = if (set.isWarmup) null else StatsCalculator.estimate1RM(set.weightKg, set.reps)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(AmoledSurface, RoundedCornerShape(Radius.sm))
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp, 34.dp)
                .background(if (set.isWarmup) AccentWarningMuted else AmoledElevated, RoundedCornerShape(Radius.sm)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (set.isWarmup) AccentWarning else TextPrimary
            )
        }

        Spacer(modifier = Modifier.width(Spacing.sm))

        InlineNumberField(
            value = weightText,
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == ',' || it == '.' }.take(6)
                weightText = filtered
                Fmt.parseDecimal(filtered)?.let { onUpdate(set.copy(weightKg = it)) }
            },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        InlineNumberField(
            value = repsText,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }.take(3)
                repsText = filtered
                filtered.toIntOrNull()?.let { onUpdate(set.copy(reps = it)) }
            },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(Spacing.sm))

        Text(
            text = est1RM?.let { Fmt.weight(Math.round(it * 2) / 2.0) } ?: "—",
            style = MaterialTheme.typography.bodySmall,
            color = if (est1RM != null) TextSecondary else TextDisabled,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(56.dp)
        )
    }
}

@Composable
private fun InlineNumberField(
    value: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Radius.sm)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        textStyle = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(AccentSuccess),
        modifier = modifier
            .height(34.dp)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AmoledElevated, shape)
                    .border(1.dp, if (focused) TextSecondary else Color.Transparent, shape),
                contentAlignment = Alignment.Center
            ) { inner() }
        }
    )
}
