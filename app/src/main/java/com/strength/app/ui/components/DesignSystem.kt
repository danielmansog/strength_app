package com.strength.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.strength.app.ui.theme.AccentDestructive
import com.strength.app.ui.theme.AccentDestructiveMuted
import com.strength.app.ui.theme.AccentSuccess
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

// ---------------------------------------------------------------------------
// Texto de sección
// ---------------------------------------------------------------------------

/** Etiqueta de sección en mayúsculas, con acción opcional a la derecha. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm, bottom = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = text.uppercase(), style = OverlineStyle, color = TextSecondary)
        if (trailing != null) {
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}

// ---------------------------------------------------------------------------
// Métricas
// ---------------------------------------------------------------------------

data class StatItem(
    val label: String,
    val value: String,
    val accent: Color = TextPrimary
)

/** Fila de métricas dentro de una sola tarjeta, separadas por divisores finos. */
@Composable
fun StatStrip(
    items: List<StatItem>,
    modifier: Modifier = Modifier,
    backgroundColor: Color = AmoledSurface
) {
    AmoledCard(modifier = modifier, contentPadding = 0.dp, backgroundColor = backgroundColor) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = Spacing.md)
        ) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(AmoledDivider)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.value,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = item.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label.uppercase(),
                        style = OverlineStyle.copy(fontSize = OverlineStyle.fontSize * 0.9f),
                        color = TextDisabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** Métrica individual en tarjeta propia (para cuadrículas de 2 columnas). */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = TextPrimary,
    caption: String? = null
) {
    AmoledCard(modifier = modifier, contentPadding = Spacing.md + Spacing.xxs) {
        Text(text = label.uppercase(), style = OverlineStyle, color = TextDisabled, maxLines = 1)
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (caption != null) {
            Text(text = caption, style = MaterialTheme.typography.labelSmall, color = TextDisabled, maxLines = 1)
        }
    }
}

// ---------------------------------------------------------------------------
// Botones
// ---------------------------------------------------------------------------

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = AccentSuccess,
    contentColor: Color = AmoledBlack,
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(Radius.md),
        contentPadding = PaddingValues(horizontal = Spacing.lg),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = AmoledElevated,
            disabledContentColor = TextDisabled
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(Spacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

/** Botón secundario: superficie elevada con borde, contenido en el color indicado. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = TextPrimary,
    enabled: Boolean = true,
    height: Dp = 44.dp
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(Radius.md),
        color = AmoledElevated,
        border = BorderStroke(1.dp, AmoledBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tint = if (enabled) contentColor else TextDisabled
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(Spacing.sm))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = tint)
        }
    }
}

/** Botón redondo pequeño con icono (acciones de cabecera). */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    containerColor: Color = AmoledElevated,
    size: Dp = 40.dp
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Selección
// ---------------------------------------------------------------------------

/** Control segmentado: contenedor oscuro con la opción activa resaltada. */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(AmoledSurface, RoundedCornerShape(Radius.md))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val bg by animateColorAsState(if (isSelected) AmoledElevated else Color.Transparent, label = "segBg")
            val fg by animateColorAsState(if (isSelected) TextPrimary else TextSecondary, label = "segFg")
            Surface(
                onClick = { onSelect(option) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(Radius.sm + 1.dp),
                color = bg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Chip seleccionable con forma de píldora. */
@Composable
fun SelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(if (selected) TextPrimary else AmoledSurface, label = "chipBg")
    val fg by animateColorAsState(if (selected) AmoledBlack else TextSecondary, label = "chipFg")
    Surface(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = CircleShape,
        color = bg,
        border = if (selected) null else BorderStroke(1.dp, AmoledBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = fg,
                maxLines = 1
            )
        }
    }
}

/** Etiqueta de estado pequeña. */
@Composable
fun Pill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = color.copy(alpha = 0.14f)
) {
    Box(
        modifier = modifier
            .background(containerColor, CircleShape)
            .padding(horizontal = Spacing.sm, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1
        )
    }
}

// ---------------------------------------------------------------------------
// Entradas
// ---------------------------------------------------------------------------

@Composable
fun StrengthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = TextDisabled) } },
        singleLine = singleLine,
        maxLines = maxLines,
        shape = RoundedCornerShape(Radius.md),
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = TextSecondary) } },
        trailingIcon = trailing,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TextSecondary,
            unfocusedBorderColor = AmoledBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = AmoledSurface,
            unfocusedContainerColor = AmoledSurface,
            focusedLabelColor = TextSecondary,
            unfocusedLabelColor = TextDisabled,
            cursorColor = AccentSuccess
        )
    )
}

/** Selector numérico − valor + con etiqueta superior. */
@Composable
fun Stepper(
    label: String,
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    decrementEnabled: Boolean = true,
    incrementEnabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = modifier) {
        Text(text = label.uppercase(), style = OverlineStyle, color = TextDisabled, maxLines = 1)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(AmoledElevated, RoundedCornerShape(Radius.sm)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperButton(Icons.Default.Remove, "Reducir", decrementEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDecrement()
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            StepperButton(Icons.Default.Add, "Aumentar", incrementEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onIncrement()
            }
        }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = Color.Transparent,
        shape = RoundedCornerShape(Radius.sm),
        modifier = Modifier
            .size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (enabled) TextPrimary else TextDisabled,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Listas
// ---------------------------------------------------------------------------

/** Fila de lista con icono, título, subtítulo y contenido final. */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = TextPrimary,
    titleColor: Color = TextPrimary,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                IconTile(icon = icon, tint = iconTint)
                Spacer(modifier = Modifier.width(Spacing.md))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(Spacing.sm))
                trailing()
            }
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, color = Color.Transparent, modifier = modifier.fillMaxWidth()) { content() }
    } else {
        Box(modifier = modifier.fillMaxWidth()) { content() }
    }
}

/** Divisor horizontal fino con sangría opcional. */
@Composable
fun ThinDivider(modifier: Modifier = Modifier, startIndent: Dp = 0.dp) {
    Box(
        modifier = modifier
            .padding(start = startIndent)
            .fillMaxWidth()
            .height(1.dp)
            .background(AmoledDivider)
    )
}

/** Envuelve una fila para permitir eliminarla deslizando hacia la izquierda. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteRow(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radius.sm),
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { targetValue ->
            if (targetValue == SwipeToDismissBoxValue.EndToStart) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDelete()
                true
            } else {
                false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.35f }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val isSwiping = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart ||
                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val reachedThreshold = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val bgColor by animateColorAsState(
                targetValue = if (reachedThreshold) AccentDestructive else AccentDestructiveMuted,
                label = "swipeDeleteBg"
            )
            val contentTint by animateColorAsState(
                targetValue = if (reachedThreshold) AmoledBlack else AccentDestructive,
                label = "swipeDeleteTint"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 2.dp)
                    .background(if (isSwiping) bgColor else Color.Transparent, shape)
                    .padding(horizontal = Spacing.md),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isSwiping) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Eliminar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = contentTint
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar serie",
                            tint = contentTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        },
        content = { content() }
    )
}

/** Icono dentro de un cuadrado redondeado. */
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    containerColor: Color = AmoledElevated,
    size: Dp = 34.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, RoundedCornerShape(Radius.sm + 2.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.53f))
    }
}

// ---------------------------------------------------------------------------
// Diálogos
// ---------------------------------------------------------------------------

/** Diálogo de confirmación consistente con el estilo de la app. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancelar",
    destructive: Boolean = false,
    confirmDelaySeconds: Int = 0
) {
    var remainingSeconds by remember(confirmDelaySeconds) {
        mutableIntStateOf(confirmDelaySeconds.coerceAtLeast(0))
    }
    LaunchedEffect(confirmDelaySeconds) {
        remainingSeconds = confirmDelaySeconds.coerceAtLeast(0)
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }
    val confirmEnabled = remainingSeconds <= 0
    val effectiveLabel = if (confirmEnabled) confirmLabel else "$confirmLabel ($remainingSeconds)"
    val confirmColor = when {
        !confirmEnabled -> TextDisabled
        destructive -> AccentDestructive
        else -> AccentSuccess
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AmoledElevated,
        shape = RoundedCornerShape(Radius.xl),
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = confirmEnabled) {
                Text(
                    text = effectiveLabel,
                    fontWeight = FontWeight.Bold,
                    color = confirmColor
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissLabel, color = TextSecondary)
            }
        }
    )
}
