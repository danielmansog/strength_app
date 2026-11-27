package com.strength.app.ui.screens.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.ui.components.CompactHeader
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.Pill
import com.strength.app.ui.components.RoundIconButton
import com.strength.app.ui.components.SelectableChip
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.theme.AccentSuccess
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

@Composable
fun ExerciseCatalogScreen(
    viewModel: ExerciseCatalogViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exercises by viewModel.exercises.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedGroup by viewModel.selectedMuscleGroup.collectAsState()
    val includeArchived by viewModel.includeArchived.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var exerciseToEdit by remember { mutableStateOf<ExerciseEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        topBar = {
            CompactHeader(
                title = "Ejercicios",
                subtitle = Fmt.plural(exercises.size, "ejercicio", "ejercicios"),
                onBack = onBack,
                actions = {
                    RoundIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Nuevo ejercicio",
                        onClick = { showCreateDialog = true },
                        size = 36.dp
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            StrengthTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = "Buscar ejercicio",
                leadingIcon = Icons.Default.Search,
                trailing = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda", tint = TextSecondary)
                        }
                    }
                } else null,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screen, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SelectableChip(text = "Todos", selected = selectedGroup == null, onClick = { viewModel.selectMuscleGroup(null) })
                MuscleGroup.entries.forEach { mg ->
                    SelectableChip(
                        text = mg.displayName,
                        selected = selectedGroup == mg,
                        onClick = { viewModel.selectMuscleGroup(if (selectedGroup == mg) null else mg) }
                    )
                }
                SelectableChip(
                    text = "Archivados",
                    selected = includeArchived,
                    onClick = { viewModel.toggleIncludeArchived(!includeArchived) }
                )
            }

            if (exercises.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = "Sin resultados",
                    message = "Prueba con otro nombre o crea el ejercicio con el botón +."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.xs)
                ) {
                    itemsIndexed(exercises, key = { _, ex -> ex.id }) { index, ex ->
                        val shape = when {
                            exercises.size == 1 -> RoundedCornerShape(Radius.lg)
                            index == 0 -> RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg)
                            index == exercises.lastIndex -> RoundedCornerShape(bottomStart = Radius.lg, bottomEnd = Radius.lg)
                            else -> RoundedCornerShape(0.dp)
                        }
                        Column(modifier = Modifier.background(AmoledSurface, shape)) {
                            if (index > 0) com.strength.app.ui.components.ThinDivider(startIndent = 72.dp)
                            ExerciseRow(
                                exercise = ex,
                                onEdit = { exerciseToEdit = ex },
                                onToggleArchive = { viewModel.setArchived(ex.id, !ex.isArchived) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(Spacing.xl)) }
                }
            }
        }
    }

    if (showCreateDialog) {
        ExerciseFormDialog(
            title = "Nuevo ejercicio",
            initialName = searchQuery.trim(),
            initialGroup = selectedGroup ?: MuscleGroup.OTHER,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, group ->
                viewModel.createExercise(name, group)
                showCreateDialog = false
            }
        )
    }

    exerciseToEdit?.let { ex ->
        ExerciseFormDialog(
            title = "Editar ejercicio",
            initialName = ex.name,
            initialGroup = ex.muscleGroup,
            onDismiss = { exerciseToEdit = null },
            onConfirm = { name, group ->
                viewModel.updateExercise(ex.copy(name = name, muscleGroup = group))
                exerciseToEdit = null
            }
        )
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseEntity,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onEdit,
        color = androidx.compose.ui.graphics.Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm + 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumb(exercise = exercise, size = 44.dp)
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (exercise.isArchived) TextDisabled else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (exercise.isArchived) {
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Pill(text = "Archivado", color = TextSecondary)
                    }
                }
                Text(text = exercise.muscleGroup.displayName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            IconButton(onClick = onToggleArchive) {
                Icon(
                    imageVector = if (exercise.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                    contentDescription = if (exercise.isArchived) "Restaurar" else "Archivar",
                    tint = if (exercise.isArchived) AccentSuccess else TextDisabled
                )
            }
        }
    }
}

@Composable
private fun ExerciseFormDialog(
    title: String,
    initialName: String,
    initialGroup: MuscleGroup,
    onDismiss: () -> Unit,
    onConfirm: (name: String, group: MuscleGroup) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedGroup by remember { mutableStateOf(initialGroup) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                StrengthTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nombre",
                    leadingIcon = Icons.Default.Edit
                )
                Text(text = "GRUPO MUSCULAR", style = OverlineStyle, color = TextSecondary)
                MuscleGroup.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { mg ->
                            SelectableChip(
                                text = mg.displayName,
                                selected = selectedGroup == mg,
                                onClick = { selectedGroup = mg },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(2 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim(), selectedGroup) }
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold, color = if (name.isNotBlank()) AccentSuccess else TextDisabled)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
