package com.strength.app.ui.screens.workout

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.data.repository.ExerciseRepository
import com.strength.app.ui.components.ExerciseThumb
import com.strength.app.ui.components.SelectableChip
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Selector de ejercicio con búsqueda, filtro por grupo muscular y creación rápida
 * cuando el ejercicio buscado no existe.
 */
@Composable
fun ExerciseSelectorDialog(
    exerciseRepository: ExerciseRepository,
    onDismiss: () -> Unit,
    onSelectExercise: (ExerciseEntity) -> Unit,
    excludedIds: Set<Long> = emptySet()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    val scope = rememberCoroutineScope()

    val exercisesFlow = remember(searchQuery, selectedGroup) {
        exerciseRepository.searchNonArchivedFlow(searchQuery, selectedGroup)
    }
    val exercises by exercisesFlow.collectAsState(initial = emptyList())
    val visible = remember(exercises, excludedIds) { exercises.filter { it.id !in excludedIds } }

    val trimmedQuery = searchQuery.trim()
    val hasExactMatch = exercises.any { it.normalizedName == ExerciseEntity.normalize(trimmedQuery) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Añadir ejercicio",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
            ) {
                StrengthTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Buscar ejercicio",
                    leadingIcon = Icons.Default.Search,
                    trailing = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda", tint = TextSecondary)
                            }
                        }
                    } else null
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SelectableChip(text = "Todos", selected = selectedGroup == null, onClick = { selectedGroup = null })
                    MuscleGroup.entries.forEach { group ->
                        SelectableChip(
                            text = group.displayName,
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = if (selectedGroup == group) null else group }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.sm))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (trimmedQuery.isNotEmpty() && !hasExactMatch) {
                        item(key = "create") {
                            Surface(
                                onClick = {
                                    scope.launch {
                                        val group = selectedGroup ?: MuscleGroup.OTHER
                                        val id = exerciseRepository.createExercise(trimmedQuery, group)
                                        exerciseRepository.getById(id)?.let(onSelectExercise)
                                    }
                                },
                                color = Color.Transparent,
                                shape = RoundedCornerShape(Radius.md),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = Spacing.md, horizontal = Spacing.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = AccentSuccess)
                                    Spacer(modifier = Modifier.width(Spacing.md))
                                    Text(
                                        text = "Crear «$trimmedQuery»",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = AccentSuccess,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    items(visible, key = { it.id }) { ex ->
                        Surface(
                            onClick = { onSelectExercise(ex) },
                            color = Color.Transparent,
                            shape = RoundedCornerShape(Radius.md),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumb(exercise = ex, size = 40.dp)
                                Spacer(modifier = Modifier.width(Spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ex.muscleGroup.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (visible.isEmpty() && trimmedQuery.isEmpty()) {
                        item {
                            Text(
                                text = "No hay ejercicios en este grupo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = Spacing.lg)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}
