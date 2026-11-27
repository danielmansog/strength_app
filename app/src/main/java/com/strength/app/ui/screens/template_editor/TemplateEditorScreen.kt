package com.strength.app.ui.screens.template_editor

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.CompactHeader
import com.strength.app.ui.components.ConfirmDialog
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.SecondaryButton
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.components.Stepper
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.screens.workout.ExerciseSelectorDialog
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt

private val RestSteps = listOf(30, 45, 60, 75, 90, 105, 120, 150, 180, 210, 240, 300, 360, 420, 480, 600)

@Composable
fun TemplateEditorScreen(
    viewModel: TemplateEditorViewModel,
    exerciseRepository: ExerciseRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val templateName by viewModel.templateName.collectAsState()
    val exerciseItems by viewModel.exerciseItems.collectAsState()

    var showExerciseSelector by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val requestBack: () -> Unit = {
        if (viewModel.hasUnsavedChanges()) showDiscardDialog = true else onBack()
    }
    BackHandler(onBack = requestBack)

    val totalSets = exerciseItems.sumOf { it.targetSets }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        topBar = {
            CompactHeader(
                title = if (viewModel.isNew) "Nueva plantilla" else "Editar plantilla",
                subtitle = if (exerciseItems.isEmpty()) null
                else "${Fmt.plural(exerciseItems.size, "ejercicio", "ejercicios")} · ${Fmt.plural(totalSets, "serie", "series")}",
                onBack = requestBack,
                actions = {
                    TextButton(onClick = { viewModel.save(onBack) }) {
                        Text("Guardar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AccentSuccess)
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
            item(key = "name") {
                StrengthTextField(
                    value = templateName,
                    onValueChange = { viewModel.updateTemplateName(it) },
                    label = "Nombre",
                    placeholder = "Ej. Torso fuerza, Pierna hipertrofia…"
                )
            }

            item(key = "label") {
                SectionLabel(text = "Ejercicios", modifier = Modifier.padding(top = Spacing.xs))
            }

            if (exerciseItems.isEmpty()) {
                item(key = "empty") {
                    AmoledCard {
                        EmptyState(
                            icon = Icons.Outlined.FitnessCenter,
                            title = "Sin ejercicios",
                            message = "Añade ejercicios y define series, repeticiones y descanso para cada uno."
                        )
                    }
                }
            } else {
                itemsIndexed(exerciseItems, key = { index, item -> "${item.exercise.id}_$index" }) { index, item ->
                    TemplateExerciseCard(
                        item = item,
                        index = index,
                        totalCount = exerciseItems.size,
                        onMoveUp = { viewModel.moveUp(index) },
                        onMoveDown = { viewModel.moveDown(index) },
                        onDelete = { viewModel.removeExercise(index) },
                        onUpdateSets = { s -> viewModel.updateSets(index, s) },
                        onUpdateRepsMin = { r -> viewModel.updateRepsMin(index, r) },
                        onUpdateRepsMax = { r -> viewModel.updateRepsMax(index, r) },
                        onUpdateRest = { sec -> viewModel.updateRestSeconds(index, sec) }
                    )
                }
            }

            item(key = "add") {
                SecondaryButton(
                    text = "Añadir ejercicio",
                    icon = Icons.Default.Add,
                    contentColor = AccentSuccess,
                    onClick = { showExerciseSelector = true },
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { Spacer(modifier = Modifier.height(Spacing.xl)) }
        }
    }

    if (showExerciseSelector) {
        ExerciseSelectorDialog(
            exerciseRepository = exerciseRepository,
            excludedIds = exerciseItems.map { it.exercise.id }.toSet(),
            onDismiss = { showExerciseSelector = false },
            onSelectExercise = { ex ->
                viewModel.addExercise(ex)
                showExerciseSelector = false
            }
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = "¿Descartar cambios?",
            message = "Tienes cambios sin guardar en esta plantilla.",
            confirmLabel = "Descartar",
            dismissLabel = "Seguir editando",
            destructive = true,
            onDismiss = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onBack()
            }
        )
    }
}

@Composable
private fun TemplateExerciseCard(
    item: TemplateExerciseItem,
    index: Int,
    totalCount: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onUpdateSets: (Int) -> Unit,
    onUpdateRepsMin: (Int) -> Unit,
    onUpdateRepsMax: (Int) -> Unit,
    onUpdateRest: (Int) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    AmoledCard(contentPadding = Spacing.md) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = TextDisabled,
                modifier = Modifier.width(20.dp)
            )
            ExerciseThumb(exercise = item.exercise, size = 40.dp)
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exercise.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.exercise.muscleGroup.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "Opciones", tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = AmoledElevated
                ) {
                    if (index > 0) EditorMenuItem("Subir", Icons.Default.KeyboardArrowUp) { menuExpanded = false; onMoveUp() }
                    if (index < totalCount - 1) EditorMenuItem("Bajar", Icons.Default.KeyboardArrowDown) { menuExpanded = false; onMoveDown() }
                    EditorMenuItem("Quitar", Icons.Default.Delete, AccentDestructive) { menuExpanded = false; onDelete() }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.md))

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Stepper(
                label = "Series",
                value = "${item.targetSets}",
                onDecrement = { onUpdateSets(item.targetSets - 1) },
                onIncrement = { onUpdateSets(item.targetSets + 1) },
                decrementEnabled = item.targetSets > 1,
                modifier = Modifier.weight(1f)
            )
            Stepper(
                label = "Descanso",
                value = Fmt.rest(item.restSeconds),
                onDecrement = { onUpdateRest(RestSteps.lastOrNull { it < item.restSeconds } ?: item.restSeconds) },
                onIncrement = { onUpdateRest(RestSteps.firstOrNull { it > item.restSeconds } ?: item.restSeconds) },
                decrementEnabled = item.restSeconds > RestSteps.first(),
                incrementEnabled = item.restSeconds < RestSteps.last(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Stepper(
                label = "Reps mín.",
                value = "${item.targetRepsMin}",
                onDecrement = { onUpdateRepsMin(item.targetRepsMin - 1) },
                onIncrement = { onUpdateRepsMin(item.targetRepsMin + 1) },
                decrementEnabled = item.targetRepsMin > 1,
                modifier = Modifier.weight(1f)
            )
            Stepper(
                label = "Reps máx.",
                value = "${item.targetRepsMax}",
                onDecrement = { onUpdateRepsMax(item.targetRepsMax - 1) },
                onIncrement = { onUpdateRepsMax(item.targetRepsMax + 1) },
                decrementEnabled = item.targetRepsMax > 1,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EditorMenuItem(text: String, icon: ImageVector, color: Color = TextPrimary, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) },
        onClick = onClick
    )
}
