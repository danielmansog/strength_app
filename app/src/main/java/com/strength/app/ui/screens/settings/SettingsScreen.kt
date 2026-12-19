package com.strength.app.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.data.json.BackupPayload
import com.strength.app.data.json.ImportMode
import com.strength.app.data.preferences.AppThemeMode
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.LargeHeader
import com.strength.app.ui.components.ListRow
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.components.SelectableChip
import com.strength.app.ui.components.ThinDivider
import com.strength.app.ui.theme.Radius
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.util.Fmt
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentSobrio
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToExerciseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preferences by viewModel.preferences.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // SAF Export Launcher
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null && pendingExportJson != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingExportJson!!.toByteArray(Charsets.UTF_8))
                }
                scope.launch { snackbarHostState.showSnackbar("Exportación completada con éxito") }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Error al exportar: ${e.message}") }
            }
        }
        pendingExportJson = null
    }

    // SAF Import Launcher & Dialog State
    var pendingImportPayload by remember { mutableStateOf<BackupPayload?>(null) }
    var importErrorMessage by remember { mutableStateOf<String?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""

                val result = viewModel.parseImportJson(jsonString)
                if (result.isSuccess) {
                    pendingImportPayload = result.getOrNull()
                } else {
                    importErrorMessage = result.exceptionOrNull()?.message ?: "Error desconocido al procesar el archivo"
                }
            } catch (e: Exception) {
                importErrorMessage = "No se pudo leer el archivo: ${e.message}"
            }
        }
    }

    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { LargeHeader(title = "Ajustes") }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            item { SectionLabel(text = "Apariencia") }
            item {
                AmoledCard(contentPadding = 0.dp) {
                    Column(modifier = Modifier.padding(Spacing.lg)) {
                        Text("Tema", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Text(
                            "Elige el aspecto de la aplicación",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                SelectableChip(
                                    text = mode.label,
                                    selected = preferences.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item { SectionLabel(text = "Entrenamiento", modifier = Modifier.padding(top = Spacing.sm)) }
            item {
                AmoledCard(contentPadding = 0.dp) {
                    Column(modifier = Modifier.padding(Spacing.lg)) {
                        Text("Incremento rápido de peso", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Text(
                            "Botones − / + al editar el peso de una serie",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1.0, 1.25, 2.5, 5.0).forEach { inc ->
                                SelectableChip(
                                    text = "${Fmt.weight(inc)} kg",
                                    selected = preferences.quickWeightIncrement == inc,
                                    onClick = { viewModel.setQuickWeightIncrement(inc) }
                                )
                            }
                        }
                    }
                    ThinDivider(startIndent = Spacing.lg)
                    Column(modifier = Modifier.padding(Spacing.lg)) {
                        Text("Descanso por defecto", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Text(
                            "Se usa cuando la plantilla no indica otro",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        listOf(listOf(60, 90, 120), listOf(150, 180, 240)).forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                row.forEach { sec ->
                                    SelectableChip(
                                        text = Fmt.rest(sec),
                                        selected = preferences.defaultRestSeconds == sec,
                                        onClick = { viewModel.setDefaultRestSeconds(sec) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    ThinDivider(startIndent = Spacing.lg)
                    ListRow(
                        title = "Mantener pantalla encendida",
                        subtitle = "Mientras hay una sesión activa",
                        onClick = { viewModel.setKeepScreenOn(!preferences.keepScreenOn) },
                        trailing = {
                            StrengthSwitch(preferences.keepScreenOn) { viewModel.setKeepScreenOn(it) }
                        }
                    )
                    ThinDivider(startIndent = Spacing.lg)
                    ListRow(
                        title = "Aviso al terminar el descanso",
                        subtitle = "Vibración y sonido al llegar a 0",
                        onClick = { viewModel.setSoundVibrationEnabled(!preferences.soundVibrationEnabled) },
                        trailing = {
                            StrengthSwitch(preferences.soundVibrationEnabled) { viewModel.setSoundVibrationEnabled(it) }
                        }
                    )
                }
            }

            item { SectionLabel(text = "Ejercicios", modifier = Modifier.padding(top = Spacing.sm)) }
            item {
                AmoledCard(contentPadding = 0.dp) {
                    ListRow(
                        title = "Catálogo de ejercicios",
                        subtitle = "Buscar, crear, editar y archivar",
                        icon = Icons.Default.FitnessCenter,
                        onClick = onNavigateToExerciseCatalog,
                        trailing = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextDisabled) }
                    )
                }
            }

            item { SectionLabel(text = "Copia de seguridad", modifier = Modifier.padding(top = Spacing.sm)) }
            item {
                AmoledCard(contentPadding = 0.dp) {
                    ListRow(
                        title = "Exportar copia completa",
                        subtitle = "Ejercicios, plantillas e historial",
                        icon = Icons.Default.FileUpload,
                        iconTint = AccentSuccess,
                        onClick = {
                            scope.launch {
                                pendingExportJson = viewModel.getExportFullBackupJson()
                                exportLauncher.launch("fuerza_copia_completa.json")
                            }
                        }
                    )
                    ThinDivider(startIndent = 62.dp)
                    ListRow(
                        title = "Exportar plantillas",
                        subtitle = "Solo tus rutinas, para compartir",
                        icon = Icons.Default.FileUpload,
                        onClick = {
                            scope.launch {
                                pendingExportJson = viewModel.getExportTemplatesJson()
                                exportLauncher.launch("fuerza_plantillas.json")
                            }
                        }
                    )
                    ThinDivider(startIndent = 62.dp)
                    ListRow(
                        title = "Importar desde JSON",
                        subtitle = "Copia completa o plantillas",
                        icon = Icons.Default.FileDownload,
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                    ThinDivider(startIndent = 62.dp)
                    JsonInstructionsBlock(
                        onMessage = { message -> scope.launch { snackbarHostState.showSnackbar(message) } }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (versionName.isNotBlank()) "StrengthApp $versionName" else "StrengthApp",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "Tus datos se guardan solo en este dispositivo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDisabled
                    )
                }
            }
        }
    }

    // Import Confirmation Dialog
    if (pendingImportPayload != null) {
        val payload = pendingImportPayload!!
        var selectedMode by remember { mutableStateOf(ImportMode.MERGE) }
        val isFullBackup = payload.type == "full_backup"

        AlertDialog(
            onDismissRequest = { pendingImportPayload = null },
            containerColor = AmoledElevated,
            shape = RoundedCornerShape(Radius.xl),
            title = {
                Text(
                    text = "Confirmar importación",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tipo detectado: ${if (isFullBackup) "Copia Completa" else "Plantillas"}",
                        fontWeight = FontWeight.SemiBold,
                        color = AccentSuccess
                    )
                    Text(text = "• Ejercicios: ${payload.exercises.size}", color = TextSecondary)
                    Text(text = "• Plantillas: ${payload.templates.size}", color = TextSecondary)
                    if (isFullBackup) {
                        Text(text = "• Sesiones de entrenamiento: ${payload.sessions.size}", color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Modo de importación:", fontWeight = FontWeight.SemiBold, color = TextPrimary)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { selectedMode = ImportMode.MERGE }
                        ) {
                            RadioButton(
                                selected = selectedMode == ImportMode.MERGE,
                                onClick = { selectedMode = ImportMode.MERGE },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentSuccess, unselectedColor = AmoledBorder)
                            )
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text(text = "Combinar (añadir sin borrar lo actual)", color = TextPrimary, fontSize = 13.sp)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { selectedMode = ImportMode.REPLACE }
                        ) {
                            RadioButton(
                                selected = selectedMode == ImportMode.REPLACE,
                                onClick = { selectedMode = ImportMode.REPLACE },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentDestructive, unselectedColor = AmoledBorder)
                            )
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text(text = "Reemplazar todo (limpia la BD e importa)", color = AccentDestructive, fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val p = payload
                        val m = selectedMode
                        pendingImportPayload = null
                        scope.launch {
                            val res = viewModel.executeImport(p, m)
                            if (res.isSuccess) {
                                val summary = res.getOrNull()
                                snackbarHostState.showSnackbar(
                                    "Importado: ${summary?.templateCount} plantillas y ${summary?.sessionCount} sesiones"
                                )
                            } else {
                                snackbarHostState.showSnackbar("Error al importar: ${res.exceptionOrNull()?.message}")
                            }
                        }
                    },
                ) {
                    Text(
                        "Importar",
                        fontWeight = FontWeight.Bold,
                        color = if (isFullBackup && selectedMode == ImportMode.REPLACE) AccentDestructive else AccentSuccess
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportPayload = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Import Error Dialog
    if (importErrorMessage != null) {
        AlertDialog(
            onDismissRequest = { importErrorMessage = null },
            containerColor = AmoledElevated,
            shape = RoundedCornerShape(Radius.xl),
            title = { Text("Error de importación", color = AccentDestructive, fontWeight = FontWeight.Bold) },
            text = { Text(importErrorMessage!!, color = TextPrimary) },
            confirmButton = {
                TextButton(onClick = { importErrorMessage = null }) {
                    Text("Entendido", color = AccentSuccess)
                }
            }
        )
    }
}

@Composable
private fun StrengthSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = AmoledBlack,
            checkedTrackColor = AccentSuccess,
            uncheckedThumbColor = TextDisabled,
            uncheckedTrackColor = AmoledElevated,
            uncheckedBorderColor = AmoledBorder
        )
    )
}
