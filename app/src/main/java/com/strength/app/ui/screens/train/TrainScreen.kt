package com.strength.app.ui.screens.train

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.data.local.relation.TemplateWithExercises
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.ConfirmDialog
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.LargeHeader
import com.strength.app.ui.components.PrimaryButton
import com.strength.app.ui.components.RoundIconButton
import com.strength.app.ui.components.SecondaryButton
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AccentSuccessMuted
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.OverlineStyle
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TrainScreen(
    viewModel: TrainViewModel,
    onNavigateToActiveWorkout: (Long) -> Unit,
    onNavigateToTemplateEditor: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val templates by viewModel.templates.collectAsState()
    val lastDates by viewModel.lastPerformedDates.collectAsState()
    val week by viewModel.weekSummary.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var templatePendingDelete by remember { mutableStateOf<TemplateWithExercises?>(null) }

    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out -> out.write(json.toByteArray(Charsets.UTF_8)) }
                scope.launch { snackbarHostState.showSnackbar("Plantilla exportada") }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("No se pudo exportar: ${e.message}") }
            }
        }
        pendingExportJson = null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LargeHeader(
                title = "Entrenar",
                subtitle = greeting(),
                actions = {
                    RoundIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Nueva plantilla",
                        onClick = { onNavigateToTemplateEditor(0L) }
                    )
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
            item(key = "week") { WeekCard(week) }

            item(key = "quickstart") {
                val active = activeSession
                if (active != null) {
                    PrimaryButton(
                        text = "Continuar «${active.session.name}»",
                        icon = Icons.Default.PlayArrow,
                        onClick = { onNavigateToActiveWorkout(active.session.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PrimaryButton(
                        text = "Empezar entrenamiento libre",
                        icon = Icons.Default.PlayArrow,
                        onClick = { viewModel.startEmptyWorkout(onNavigateToActiveWorkout) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "templatesHeader") {
                SectionLabel(
                    text = if (templates.isEmpty()) "Plantillas" else "Plantillas · ${templates.size}",
                    modifier = Modifier.padding(top = Spacing.sm)
                )
            }

            if (templates.isEmpty()) {
                item(key = "empty") {
                    AmoledCard {
                        EmptyState(
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            title = "Crea tu primera rutina",
                            message = "Las plantillas guardan tus ejercicios, series y descansos para empezar en un toque.",
                            action = {
                                SecondaryButton(
                                    text = "Nueva plantilla",
                                    icon = Icons.Default.Add,
                                    contentColor = AccentSuccess,
                                    onClick = { onNavigateToTemplateEditor(0L) }
                                )
                            }
                        )
                    }
                }
            } else {
                items(templates, key = { it.template.id }) { templateWithEx ->
                    TemplateCard(
                        templateWithEx = templateWithEx,
                        lastPerformedEpoch = lastDates[templateWithEx.template.id],
                        startEnabled = activeSession == null,
                        onStart = {
                            viewModel.startTemplateWorkout(templateWithEx.template.id, onNavigateToActiveWorkout)
                        },
                        onEdit = { onNavigateToTemplateEditor(templateWithEx.template.id) },
                        onDuplicate = {
                            viewModel.duplicateTemplate(templateWithEx.template.id)
                            scope.launch { snackbarHostState.showSnackbar("Plantilla duplicada") }
                        },
                        onExport = {
                            scope.launch {
                                pendingExportJson = viewModel.getExportJsonForTemplate(templateWithEx.template.id)
                                exportLauncher.launch("${templateWithEx.template.name.replace(" ", "_")}.json")
                            }
                        },
                        onDelete = { templatePendingDelete = templateWithEx }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(Spacing.xl)) }
        }
    }

    templatePendingDelete?.let { tmpl ->
        ConfirmDialog(
            title = "¿Eliminar plantilla?",
            message = "«${tmpl.template.name}» se eliminará. Tu historial de entrenamientos no se verá afectado.",
            confirmLabel = "Eliminar",
            destructive = true,
            onDismiss = { templatePendingDelete = null },
            onConfirm = {
                viewModel.deleteTemplate(tmpl.template.id)
                templatePendingDelete = null
            }
        )
    }
}

private fun greeting(): String {
    val hour = LocalTime.now().hour
    val part = when (hour) {
        in 5..11 -> "Buenos días"
        in 12..19 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    return "$part · ${Fmt.date(System.currentTimeMillis(), "EEEE d 'de' MMMM")}"
}

@Composable
private fun WeekCard(week: WeekSummary) {
    AmoledCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "ESTA SEMANA", style = OverlineStyle, color = TextSecondary)
                Spacer(modifier = Modifier.height(Spacing.xs))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${week.sessionsThisWeek}",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (week.sessionsThisWeek == 1) "sesión" else "sesiones",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "VOLUMEN", style = OverlineStyle, color = TextSecondary)
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = Fmt.volumeCompact(week.volumeThisWeekKg),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AccentSuccess
                )
                if (week.streakWeeks > 1) {
                    Text(
                        text = "Racha de ${week.streakWeeks} semanas",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.lg))

        // Días de la semana (L‑D) con marca en los días entrenados
        val today = LocalDate.now().dayOfWeek
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val labels = listOf("L", "M", "X", "J", "V", "S", "D")
            DayOfWeek.entries.forEachIndexed { i, day ->
                val trained = day in week.trainedDaysThisWeek
                val isToday = day == today
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = labels[i],
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) TextPrimary else TextDisabled
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = when {
                                    trained -> AccentSuccess
                                    isToday -> AmoledElevated
                                    else -> Color.Transparent
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!trained) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(if (isToday) TextSecondary else AmoledElevated, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        if (week.lastSessionAt != null && week.lastSessionName != null) {
            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(
                text = "Último: ${week.lastSessionName} · ${Fmt.relativeDay(week.lastSessionAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TemplateCard(
    templateWithEx: TemplateWithExercises,
    lastPerformedEpoch: Long?,
    startEnabled: Boolean,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val sortedExercises = remember(templateWithEx) {
        templateWithEx.exercises.sortedBy { it.templateExercise.orderIndex }
    }
    val totalSets = sortedExercises.sumOf { it.templateExercise.targetSets }

    AmoledCard(onClick = onEdit) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = templateWithEx.template.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildString {
                    append(Fmt.plural(sortedExercises.size, "ejercicio", "ejercicios"))
                    append(" · ")
                    append(Fmt.plural(totalSets, "serie", "series"))
                    append(" · ")
                    append(lastPerformedEpoch?.let { Fmt.relativeDay(it) } ?: "Sin realizar")
                }
                Text(text = meta, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
            }
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "Opciones", tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = AmoledElevated
                ) {
                    TemplateMenuItem("Editar", Icons.Default.Edit) { menuExpanded = false; onEdit() }
                    TemplateMenuItem("Duplicar", Icons.Default.ContentCopy) { menuExpanded = false; onDuplicate() }
                    TemplateMenuItem("Exportar JSON", Icons.Default.FileUpload) { menuExpanded = false; onExport() }
                    TemplateMenuItem("Eliminar", Icons.Default.Delete, AccentDestructive) { menuExpanded = false; onDelete() }
                }
            }
        }

        if (sortedExercises.isNotEmpty()) {
            Spacer(modifier = Modifier.height(Spacing.md))
            val shown = sortedExercises.take(4)
            shown.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.exercise.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.templateExercise.targetSets} × ${Fmt.repRange(item.templateExercise.targetRepsMin, item.templateExercise.targetRepsMax)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.End
                    )
                }
            }
            val remaining = sortedExercises.size - shown.size
            if (remaining > 0) {
                Text(
                    text = "+ ${Fmt.plural(remaining, "ejercicio más", "ejercicios más")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDisabled,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.md))

        Surface(
            onClick = onStart,
            enabled = startEnabled && sortedExercises.isNotEmpty(),
            shape = RoundedCornerShape(Radius.md),
            color = if (startEnabled && sortedExercises.isNotEmpty()) AccentSuccessMuted else AmoledElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                val tint = if (startEnabled && sortedExercises.isNotEmpty()) AccentSuccess else TextDisabled
                Text(
                    text = when {
                        sortedExercises.isEmpty() -> "Añade ejercicios para empezar"
                        startEnabled -> "Empezar"
                        else -> "Hay una sesión en curso"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = tint
                )
                if (startEnabled && sortedExercises.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TemplateMenuItem(text: String, icon: ImageVector, color: Color = TextPrimary, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) },
        onClick = onClick
    )
}
