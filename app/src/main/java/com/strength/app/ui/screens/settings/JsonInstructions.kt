package com.strength.app.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.strength.app.data.json.JsonImportGuide
import com.strength.app.ui.theme.AccentSobrio
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledBorder
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary

/**
 * Apartado desplegable con instrucciones para crear un JSON importable (por ejemplo con una IA).
 * [onMessage] recibe los avisos que deben mostrarse en el Snackbar de la pantalla.
 */
@Composable
fun JsonInstructionsBlock(onMessage: (String) -> Unit) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    fun copyToClipboard(label: String, text: String, confirmation: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        onMessage(confirmation)
    }

    com.strength.app.ui.components.ListRow(
        title = "Cómo crear el JSON con IA",
        subtitle = "Prompt y ejemplos listos para copiar",
        icon = Icons.Default.Info,
        onClick = { expanded = !expanded },
        trailing = {
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Ocultar instrucciones" else "Mostrar instrucciones",
                tint = TextDisabled
            )
        }
    )

    if (expanded) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Pásale a una IA el prompt completo (botón de abajo) y, después, tus datos de entrenamiento. " +
                    "Te devolverá un archivo que se puede importar directamente.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Reglas clave",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            JsonImportGuide.KEY_RULES.forEach { rule ->
                Text(text = "• $rule", fontSize = 12.sp, color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ejemplo: solo plantillas",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmoledBlack,
                border = BorderStroke(1.dp, AmoledBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = JsonImportGuide.EXAMPLE_TEMPLATE_JSON,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    softWrap = false,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ejemplo: copia completa",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmoledBlack,
                border = BorderStroke(1.dp, AmoledBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = JsonImportGuide.EXAMPLE_JSON,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    softWrap = false,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                onClick = {
                    copyToClipboard(
                        label = "Prompt para IA",
                        text = JsonImportGuide.AI_PROMPT,
                        confirmation = "Prompt copiado. Pégalo en tu IA junto con tus datos"
                    )
                },
                shape = RoundedCornerShape(8.dp),
                color = AmoledElevated,
                border = BorderStroke(1.dp, AmoledBorder),
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentSuccess, modifier = Modifier.padding(end = 8.dp))
                    Text(text = "Copiar prompt para IA", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
            }

            Surface(
                onClick = {
                    copyToClipboard(
                        label = "Ejemplo de plantillas",
                        text = JsonImportGuide.EXAMPLE_TEMPLATE_JSON,
                        confirmation = "Ejemplo de plantillas copiado"
                    )
                },
                shape = RoundedCornerShape(8.dp),
                color = AmoledElevated,
                border = BorderStroke(1.dp, AmoledBorder),
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentSobrio, modifier = Modifier.padding(end = 8.dp))
                    Text(text = "Copiar ejemplo de plantillas", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
            }

            Surface(
                onClick = {
                    copyToClipboard(
                        label = "Ejemplo de copia completa",
                        text = JsonImportGuide.EXAMPLE_JSON,
                        confirmation = "Ejemplo de copia completa copiado"
                    )
                },
                shape = RoundedCornerShape(8.dp),
                color = AmoledElevated,
                border = BorderStroke(1.dp, AmoledBorder),
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentSobrio, modifier = Modifier.padding(end = 8.dp))
                    Text(text = "Copiar ejemplo de copia completa", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
            }
        }
    }
}
