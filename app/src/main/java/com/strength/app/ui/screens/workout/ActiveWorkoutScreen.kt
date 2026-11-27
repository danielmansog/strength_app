package com.strength.app.ui.screens.workout

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.entity.WorkoutSetEntity
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.domain.stats.StatsCalculator
import com.strength.app.service.RestTimerManager
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.ConfirmDialog
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.NumericAdjuster
import com.strength.app.ui.components.Pill
import com.strength.app.ui.components.PrimaryButton
import com.strength.app.ui.components.RestTimerBar
import com.strength.app.ui.components.SecondaryButton
import com.strength.app.ui.components.SelectableChip
import com.strength.app.ui.components.StatItem
import com.strength.app.ui.components.StatStrip
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.components.SwipeToDeleteRow
import com.strength.app.ui.components.ThinDivider
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AccentSuccessMuted
import com.strength.app.ui.theme.AccentWarning
import com.strength.app.ui.theme.AccentWarningMuted
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledDivider
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.AmoledSurface
import com.strength.app.ui.theme.OverlineStyle
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val SetColumnWidth = 36.dp
private val PreviousColumnWidth = 64.dp
private val CheckColumnWidth = 40.dp

@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    exerciseRepository: ExerciseRepository,
    onMinimize: () -> Unit,
    onFinished: (finishedSessionId: Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSessionWithSets by viewModel.activeSession.collectAsState()
    val timerState by viewModel.timerState.collectAsState()
    val preferences by viewModel.userPreferences.collectAsState()
    val previousSetsMap by viewModel.previousSetsCache.collectAsState()
    val quickHistory by viewModel.quickHistoryExercise.collectAsState()
    val customRestTimes by viewModel.customRestTimes.collectAsState()
    val templateTargets by viewModel.templateTargets.collectAsState()
    val livePrSetIds by viewModel.livePrSetIds.collectAsState()

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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

    DisposableEffect(preferences.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (preferences.keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showAddExerciseModal by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var restConfigExerciseId by remember { mutableStateOf<Long?>(null) }
    var exercisePendingRemoval by remember { mutableStateOf<Pair<Long, String>?>(null) }

    var currentClock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            currentClock = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val session = activeSessionWithSets?.session
    val sessionStartedAt = session?.startedAt ?: currentClock
    val elapsedText = Fmt.clock((currentClock - sessionStartedAt) / 1000L)

    val setsWithExercises = activeSessionWithSets?.setsWithExercise ?: emptyList()
    val totalSets = setsWithExercises.size
    val completedSets = setsWithExercises.count { it.set.isCompleted }

    val groupedExercises = remember(setsWithExercises, previousSetsMap, customRestTimes, templateTargets, preferences.defaultRestSeconds) {
        setsWithExercises
            .groupBy { it.exercise.id }
            .values
            .map { list ->
                val first = list.first()
                ExerciseSessionData(
                    exercise = first.exercise,
                    exerciseOrder = list.minOf { it.set.exerciseOrder },
                    sets = list.map { it.set }.sortedBy { it.setOrder },
                    previousSets = previousSetsMap[first.exercise.id] ?: emptyList(),
                    restSeconds = customRestTimes[first.exercise.id] ?: preferences.defaultRestSeconds,
                    target = templateTargets[first.exercise.id]
                )
            }
            .sortedBy { it.exerciseOrder }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = AmoledElevated,
                    contentColor = TextPrimary,
                    actionColor = AccentSuccess
                )
            }
        },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(AmoledBlack)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onMinimize) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimizar", tint = TextPrimary)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showRenameDialog = true }
                            .padding(horizontal = Spacing.xs)
                    ) {
                        Text(
                            text = session?.name ?: "Entrenamiento",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = elapsedText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentSuccess
                            )
                            if (totalSets > 0) {
                                Text(
                                    text = "  ·  $completedSets/$totalSets series",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    PrimaryButton(
                        text = "Terminar",
                        onClick = { showFinishDialog = true },
                        height = 38.dp,
                        modifier = Modifier.padding(end = Spacing.sm)
                    )
                }

                val progress by animateFloatAsState(
                    targetValue = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets,
                    label = "sessionProgress"
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = AccentSuccess,
                    trackColor = AmoledSurface,
                    strokeCap = StrokeCap.Butt,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )

                RestTimerBar(timerState = timerState)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (groupedExercises.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.FitnessCenter,
                        title = "Sesión vacía",
                        message = "Añade el primer ejercicio para empezar a registrar series."
                    )
                }
            }

            items(groupedExercises, key = { it.exercise.id }) { exData ->
                val index = groupedExercises.indexOf(exData)
                ExerciseCard(
                    exerciseData = exData,
                    quickWeightIncrement = preferences.quickWeightIncrement,
                    livePrSetIds = livePrSetIds,
                    canMoveUp = index > 0,
                    canMoveDown = index < groupedExercises.lastIndex,
                    onShowHistory = { viewModel.showQuickHistory(exData.exercise) },
                    onConfigureRest = { restConfigExerciseId = exData.exercise.id },
                    onMoveUp = { viewModel.moveExercise(exData.exercise.id, -1) },
                    onMoveDown = { viewModel.moveExercise(exData.exercise.id, 1) },
                    onRemoveExercise = {
                        val hasData = exData.sets.any { it.isCompleted }
                        if (hasData) {
                            exercisePendingRemoval = exData.exercise.id to exData.exercise.name
                        } else {
                            viewModel.removeExercise(exData.exercise.id)
                        }
                    },
                    onAddSet = { viewModel.addSet(exData.exercise.id, exData.exerciseOrder) },
                    onDeleteSet = { set -> deleteSetWithUndo(set) },
                    onToggleWarmup = { set -> viewModel.toggleWarmup(set) },
                    onUpdateWeight = { set, weight -> viewModel.updateWeight(set, weight) },
                    onAdjustWeight = { set, delta, fallback -> viewModel.adjustWeight(set, delta, fallback) },
                    onUpdateReps = { set, reps -> viewModel.updateReps(set, reps) },
                    onToggleCompleted = { set, ghostW, ghostR ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.toggleSetCompleted(
                            context = context,
                            set = set,
                            exerciseName = exData.exercise.name,
                            ghostWeight = ghostW,
                            ghostReps = ghostR,
                            onPrAchieved = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                        )
                    }
                )
            }

            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SecondaryButton(
                        text = "Añadir ejercicio",
                        icon = Icons.Default.Add,
                        contentColor = AccentSuccess,
                        onClick = { showAddExerciseModal = true },
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { showDiscardDialog = true }) {
                        Text(
                            text = "Descartar entrenamiento",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentDestructive
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.xxl))
                }
            }
        }
    }

    if (showFinishDialog) {
        FinishWorkoutDialog(
            summary = remember { viewModel.calculateFinishSummary() },
            onDismiss = { showFinishDialog = false },
            onDiscard = {
                showFinishDialog = false
                showDiscardDialog = true
            },
            onConfirm = { notes, updateTemplate ->
                showFinishDialog = false
                RestTimerManager.stop(context)
                viewModel.finishWorkout(notes, updateTemplate) { id -> onFinished(id) }
            }
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = "¿Descartar entrenamiento?",
            message = "Se perderán todas las series de esta sesión. Esta acción no se puede deshacer.",
            confirmLabel = "Descartar",
            dismissLabel = "Seguir entrenando",
            destructive = true,
            confirmDelaySeconds = 3,
            onDismiss = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                RestTimerManager.stop(context)
                viewModel.discardWorkout { onFinished(null) }
            }
        )
    }

    exercisePendingRemoval?.let { (exerciseId, name) ->
        ConfirmDialog(
            title = "¿Quitar ejercicio?",
            message = "Se eliminarán las series registradas de «$name» en esta sesión.",
            confirmLabel = "Quitar",
            destructive = true,
            onDismiss = { exercisePendingRemoval = null },
            onConfirm = {
                viewModel.removeExercise(exerciseId)
                exercisePendingRemoval = null
            }
        )
    }

    if (showRenameDialog && session != null) {
        RenameDialog(
            initial = session.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = {
                viewModel.updateSessionName(it)
                showRenameDialog = false
            }
        )
    }

    quickHistory?.let { (exercise, pastSets) ->
        QuickHistoryDialog(
            exerciseName = exercise.name,
            pastSets = pastSets,
            onDismiss = { viewModel.dismissQuickHistory() },
            thumb = { ExerciseThumb(exercise = exercise, size = 56.dp) }
        )
    }

    restConfigExerciseId?.let { exId ->
        RestPickerDialog(
            current = customRestTimes[exId] ?: preferences.defaultRestSeconds,
            onDismiss = { restConfigExerciseId = null },
            onSelect = { sec ->
                viewModel.setCustomRestSeconds(exId, sec)
                restConfigExerciseId = null
            }
        )
    }

    if (showAddExerciseModal) {
        ExerciseSelectorDialog(
            exerciseRepository = exerciseRepository,
            excludedIds = groupedExercises.map { it.exercise.id }.toSet(),
            onDismiss = { showAddExerciseModal = false },
            onSelectExercise = { ex ->
                viewModel.addExercise(ex.id)
                showAddExerciseModal = false
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Tarjeta de ejercicio
// ---------------------------------------------------------------------------

@Composable
private fun ExerciseCard(
    exerciseData: ExerciseSessionData,
    quickWeightIncrement: Double,
    livePrSetIds: Set<Long>,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onShowHistory: () -> Unit,
    onConfigureRest: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
    onToggleWarmup: (WorkoutSetEntity) -> Unit,
    onUpdateWeight: (WorkoutSetEntity, Double) -> Unit,
    onAdjustWeight: (WorkoutSetEntity, Double, Double?) -> Unit,
    onUpdateReps: (WorkoutSetEntity, Int) -> Unit,
    onToggleCompleted: (set: WorkoutSetEntity, ghostWeight: Double?, ghostReps: Int?) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val doneCount = exerciseData.sets.count { it.isCompleted }
    val allDone = exerciseData.sets.isNotEmpty() && doneCount == exerciseData.sets.size

    AmoledCard(contentPadding = Spacing.md) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumb(exercise = exerciseData.exercise, size = 44.dp)
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onShowHistory)
            ) {
                Text(
                    text = exerciseData.exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val target = exerciseData.target
                val subtitle = buildString {
                    append(exerciseData.exercise.muscleGroup.displayName)
                    if (target != null) {
                        append(" · Objetivo ${target.targetSets} × ${Fmt.repRange(target.targetRepsMin, target.targetRepsMax)}")
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (allDone) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Ejercicio completado",
                    tint = AccentSuccess,
                    modifier = Modifier
                        .padding(horizontal = Spacing.xs)
                        .size(18.dp)
                )
            }

            Surface(
                onClick = onConfigureRest,
                shape = RoundedCornerShape(Radius.sm),
                color = AmoledElevated,
                modifier = Modifier.height(30.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Descanso", tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = Fmt.rest(exerciseData.restSeconds),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "Opciones del ejercicio", tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = AmoledElevated
                ) {
                    MenuItem("Ver historial", Icons.Default.History) { menuExpanded = false; onShowHistory() }
                    if (canMoveUp) MenuItem("Subir", Icons.Default.KeyboardArrowUp) { menuExpanded = false; onMoveUp() }
                    if (canMoveDown) MenuItem("Bajar", Icons.Default.KeyboardArrowDown) { menuExpanded = false; onMoveDown() }
                    MenuItem("Quitar ejercicio", Icons.Default.Delete, AccentDestructive) { menuExpanded = false; onRemoveExercise() }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.md))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColumnHeader("Serie", Modifier.width(SetColumnWidth))
            Spacer(modifier = Modifier.width(Spacing.sm))
            ColumnHeader("Anterior", Modifier.width(PreviousColumnWidth))
            Spacer(modifier = Modifier.width(Spacing.sm))
            ColumnHeader("kg", Modifier.weight(1f))
            Spacer(modifier = Modifier.width(6.dp))
            ColumnHeader("Reps", Modifier.weight(1f))
            Spacer(modifier = Modifier.width(Spacing.sm))
            Box(modifier = Modifier.width(CheckColumnWidth))
        }

        val haptic = LocalHapticFeedback.current
        var workingIndex = 0
        exerciseData.sets.forEachIndexed { index, currentSet ->
            val prevSet = exerciseData.previousSets.getOrNull(index)
            val ghostWeight = prevSet?.weightKg?.takeIf { it > 0.0 }
            val ghostReps = prevSet?.reps?.takeIf { it > 0 }
                ?: exerciseData.target?.targetRepsMax?.takeIf { prevSet == null && it > 0 }
            if (!currentSet.isWarmup) workingIndex++
            val setLabel = if (currentSet.isWarmup) "C" else "$workingIndex"

            key(currentSet.id) {
                SwipeToDeleteRow(onDelete = { onDeleteSet(currentSet) }) {
                    SetRow(
                        set = currentSet,
                        label = setLabel,
                        previousSet = prevSet,
                        ghostWeight = ghostWeight,
                        ghostReps = ghostReps,
                        isLivePr = livePrSetIds.contains(currentSet.id),
                        quickWeightIncrement = quickWeightIncrement,
                        onToggleWarmup = { onToggleWarmup(currentSet) },
                        onUpdateWeight = { w -> onUpdateWeight(currentSet, w) },
                        onAdjustWeight = { delta -> onAdjustWeight(currentSet, delta, ghostWeight) },
                        onUpdateReps = { r -> onUpdateReps(currentSet, r) },
                        onToggleCompleted = { onToggleCompleted(currentSet, ghostWeight, ghostReps) },
                        onDelete = { onDeleteSet(currentSet) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onAddSet,
                shape = RoundedCornerShape(Radius.sm),
                color = Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Añadir serie", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }

            if (exerciseData.sets.size > 1) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(AmoledDivider)
                )
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDeleteSet(exerciseData.sets.last())
                    },
                    shape = RoundedCornerShape(Radius.sm),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Quitar serie", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnHeader(text: String, modifier: Modifier) {
    Text(
        text = text.uppercase(),
        style = OverlineStyle,
        color = TextDisabled,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
private fun MenuItem(text: String, icon: ImageVector, color: Color = TextPrimary, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) },
        onClick = onClick
    )
}

// ---------------------------------------------------------------------------
// Fila de serie
// ---------------------------------------------------------------------------

@Composable
private fun SetRow(
    set: WorkoutSetEntity,
    label: String,
    previousSet: WorkoutSetEntity?,
    ghostWeight: Double?,
    ghostReps: Int?,
    isLivePr: Boolean,
    quickWeightIncrement: Double,
    onToggleWarmup: () -> Unit,
    onUpdateWeight: (Double) -> Unit,
    onAdjustWeight: (Double) -> Unit,
    onUpdateReps: (Int) -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    var weightFocused by remember { mutableStateOf(false) }
    var setMenuExpanded by remember { mutableStateOf(false) }

    val rowColor by animateColorAsState(
        targetValue = if (set.isCompleted) AccentSuccessMuted else Color.Transparent,
        label = "setRowBg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(AmoledSurface, RoundedCornerShape(Radius.sm))
            .background(rowColor, RoundedCornerShape(Radius.sm))
            .padding(horizontal = Spacing.xs, vertical = Spacing.xs)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicador de serie: toca para opciones (calentamiento / eliminar)
            Box {
                Surface(
                    onClick = { setMenuExpanded = true },
                    shape = RoundedCornerShape(Radius.sm),
                    color = if (set.isWarmup) AccentWarningMuted else AmoledElevated,
                    modifier = Modifier.size(SetColumnWidth)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (set.isWarmup) AccentWarning else TextPrimary
                        )
                    }
                }
                DropdownMenu(
                    expanded = setMenuExpanded,
                    onDismissRequest = { setMenuExpanded = false },
                    containerColor = AmoledElevated
                ) {
                    MenuItem(
                        if (set.isWarmup) "Marcar como serie efectiva" else "Marcar como calentamiento",
                        Icons.Default.LocalFireDepartment,
                        if (set.isWarmup) TextPrimary else AccentWarning
                    ) {
                        setMenuExpanded = false
                        onToggleWarmup()
                    }
                    MenuItem("Eliminar serie", Icons.Default.Delete, AccentDestructive) {
                        setMenuExpanded = false
                        onDelete()
                    }
                }
            }

            Spacer(modifier = Modifier.width(Spacing.sm))

            Text(
                text = if (previousSet != null && previousSet.weightKg > 0.0) Fmt.set(previousSet.weightKg, previousSet.reps) else "—",
                style = MaterialTheme.typography.bodySmall,
                color = TextDisabled,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(PreviousColumnWidth)
            )

            Spacer(modifier = Modifier.width(Spacing.sm))

            // Peso: estado local para no reformatear mientras se escribe
            var weightText by remember(set.id) { mutableStateOf(Fmt.weightInput(set.weightKg)) }
            LaunchedEffect(set.weightKg) {
                if ((Fmt.parseDecimal(weightText) ?: 0.0) != set.weightKg) {
                    weightText = Fmt.weightInput(set.weightKg)
                }
            }
            NumberCell(
                value = weightText,
                placeholder = ghostWeight?.let { Fmt.weightInput(it) } ?: "",
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
                completed = set.isCompleted,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == ',' || it == '.' }.take(6)
                    weightText = filtered
                    onUpdateWeight(Fmt.parseDecimal(filtered) ?: 0.0)
                },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { weightFocused = it.isFocused }
            )

            Spacer(modifier = Modifier.width(6.dp))

            var repsText by remember(set.id) { mutableStateOf(if (set.reps > 0) "${set.reps}" else "") }
            LaunchedEffect(set.reps) {
                if ((repsText.toIntOrNull() ?: 0) != set.reps) {
                    repsText = if (set.reps > 0) "${set.reps}" else ""
                }
            }
            NumberCell(
                value = repsText,
                placeholder = ghostReps?.toString() ?: "",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                completed = set.isCompleted,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    repsText = filtered
                    onUpdateReps(filtered.toIntOrNull() ?: 0)
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(Spacing.sm))

            val checkColor by animateColorAsState(
                targetValue = if (set.isCompleted) AccentSuccess else AmoledElevated,
                label = "checkBg"
            )
            Surface(
                onClick = onToggleCompleted,
                shape = RoundedCornerShape(Radius.sm),
                color = checkColor,
                modifier = Modifier.size(CheckColumnWidth, 36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (set.isCompleted) "Marcar como pendiente" else "Completar serie",
                        tint = if (set.isCompleted) AmoledBlack else TextDisabled,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isLivePr || weightFocused,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = SetColumnWidth + Spacing.sm, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isLivePr) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AccentWarning, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Récord personal", style = MaterialTheme.typography.labelMedium, color = AccentWarning)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (weightFocused) {
                    NumericAdjuster(step = quickWeightIncrement, onAdjust = onAdjustWeight)
                }
            }
        }
    }
}

@Composable
private fun NumberCell(
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    completed: Boolean,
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
        textStyle = MaterialTheme.typography.titleSmall.copy(
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(AccentSuccess),
        modifier = modifier
            .height(36.dp)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (completed && !focused) Color.Transparent else AmoledElevated, shape)
                    .border(1.dp, if (focused) TextSecondary else Color.Transparent, shape)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextDisabled,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                inner()
            }
        }
    )
}

// ---------------------------------------------------------------------------
// Diálogos
// ---------------------------------------------------------------------------

@Composable
private fun FinishWorkoutDialog(
    summary: WorkoutFinishSummary,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
    onConfirm: (notes: String, updateTemplate: Boolean) -> Unit
) {
    var notes by remember { mutableStateOf("") }
    var updateTemplate by remember { mutableStateOf(false) }
    val nothingDone = summary.effectiveSetsCount == 0 && summary.exerciseCount == 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = {
            Text(
                text = if (nothingDone) "Sin series completadas" else "¿Terminar entrenamiento?",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                if (nothingDone) {
                    Text(
                        text = "Aún no has marcado ninguna serie como completada. Puedes seguir entrenando o descartar la sesión.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    StatStrip(
                        backgroundColor = AmoledBlack,
                        items = listOf(
                            StatItem("Duración", summary.durationFormatted),
                            StatItem("Series", "${summary.effectiveSetsCount}"),
                            StatItem("Volumen", Fmt.volumeCompact(summary.totalTonnageKg), AccentSuccess)
                        )
                    )
                    if (summary.prCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AccentWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text(
                                text = if (summary.prCount == 1) "¡1 récord personal nuevo!" else "¡${summary.prCount} récords personales nuevos!",
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentWarning
                            )
                        }
                    }
                    if (summary.pendingSetsCount > 0) {
                        Text(
                            text = "${Fmt.plural(summary.pendingSetsCount, "serie sin completar se descartará", "series sin completar se descartarán")}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    StrengthTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Notas (opcional)",
                        singleLine = false,
                        maxLines = 3
                    )
                    if (summary.isFromTemplate) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { updateTemplate = !updateTemplate },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Actualizar plantilla", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text(
                                    "Guarda ejercicios, series y repeticiones de hoy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = updateTemplate,
                                onCheckedChange = { updateTemplate = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AmoledBlack,
                                    checkedTrackColor = AccentSuccess,
                                    uncheckedThumbColor = TextDisabled,
                                    uncheckedTrackColor = AmoledSurface,
                                    uncheckedBorderColor = AmoledBorder
                                )
                            )
                        }
                    }
                    ThinDivider()
                    TextButton(
                        onClick = onDiscard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = AccentDestructive,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text(
                            text = "Descartar entrenamiento",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentDestructive
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (nothingDone) {
                TextButton(onClick = onDiscard) {
                    Text("Descartar", fontWeight = FontWeight.Bold, color = AccentDestructive)
                }
            } else {
                TextButton(onClick = { onConfirm(notes, updateTemplate) }) {
                    Text("Guardar", fontWeight = FontWeight.Bold, color = AccentSuccess)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir entrenando", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun RenameDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = { Text("Nombre de la sesión", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = { StrengthTextField(value = name, onValueChange = { name = it }, placeholder = "Ej. Torso fuerza") },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) {
                Text("Guardar", fontWeight = FontWeight.Bold, color = if (name.isNotBlank()) AccentSuccess else TextDisabled)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}

@Composable
private fun RestPickerDialog(current: Int, onDismiss: () -> Unit, onSelect: (Int) -> Unit) {
    val options = listOf(45, 60, 90, 120, 150, 180, 240, 300, 360)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = { Text("Descanso entre series", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                options.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        row.forEach { sec ->
                            SelectableChip(
                                text = Fmt.rest(sec),
                                selected = sec == current,
                                onClick = { onSelect(sec) },
                                modifier = Modifier.weight(1f)
                            )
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

@Composable
private fun QuickHistoryDialog(
    exerciseName: String,
    pastSets: List<WorkoutSetEntity>,
    onDismiss: () -> Unit,
    thumb: @Composable () -> Unit
) {
    val effective = pastSets.filter { StatsCalculator.isEffective(it) }
    val best1RM = effective.mapNotNull { StatsCalculator.estimate1RM(it.weightKg, it.reps) }.maxOrNull()
    val maxWeight = effective.maxOfOrNull { it.weightKg }
    val recentSessions = pastSets.groupBy { it.sessionId }.values.toList().takeLast(5).reversed()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                thumb()
                Spacer(modifier = Modifier.width(Spacing.md))
                Text(
                    text = exerciseName,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                if (pastSets.isEmpty()) {
                    Text(
                        text = "Todavía no hay registros de este ejercicio. Tu primera sesión marcará la referencia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    StatStrip(
                        backgroundColor = AmoledBlack,
                        items = listOf(
                            StatItem("1RM est.", best1RM?.let { "${Fmt.weight(Math.round(it * 2) / 2.0)} kg" } ?: "—", AccentSuccess),
                            StatItem("Peso máx.", maxWeight?.let { "${Fmt.weight(it)} kg" } ?: "—"),
                            StatItem("Sesiones", "${pastSets.map { it.sessionId }.distinct().size}")
                        )
                    )
                    Text(text = "ÚLTIMAS SESIONES", style = OverlineStyle, color = TextSecondary)
                    recentSessions.forEachIndexed { i, sessionSets ->
                        if (i > 0) ThinDivider()
                        val dateStr = sessionSets.firstOrNull()?.completedAt?.let { Fmt.date(it, "d MMM yyyy") } ?: "Sesión anterior"
                        Column {
                            Text(text = dateStr, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = sessionSets.joinToString("   ") { s ->
                                    (if (s.isWarmup) "C " else "") + Fmt.set(s.weightKg, s.reps)
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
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
