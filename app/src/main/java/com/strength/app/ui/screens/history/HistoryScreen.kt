package com.strength.app.ui.screens.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.strength.app.ui.components.AmoledCard
import com.strength.app.ui.components.EmptyState
import com.strength.app.ui.components.LargeHeader
import com.strength.app.ui.components.SectionLabel
import com.strength.app.ui.components.StrengthTextField
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.OverlineStyle
import com.strength.app.ui.theme.Spacing
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary
import com.strength.app.ui.theme.TextSecondary
import com.strength.app.ui.util.Fmt

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateToSessionDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val months by viewModel.months.collectAsState()
    val hasAny by viewModel.hasAnySession.collectAsState()
    val query by viewModel.query.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        topBar = { LargeHeader(title = "Historial") }
    ) { innerPadding ->
        if (!hasAny) {
            EmptyState(
                icon = Icons.Outlined.CalendarMonth,
                title = "Sin entrenamientos todavía",
                message = "Cuando termines tu primera sesión aparecerá aquí, con su volumen y duración.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            item(key = "search") {
                StrengthTextField(
                    value = query,
                    onValueChange = viewModel::updateQuery,
                    placeholder = "Buscar por sesión o ejercicio",
                    leadingIcon = Icons.Default.Search,
                    trailing = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.updateQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda", tint = TextSecondary)
                            }
                        }
                    } else null
                )
            }

            if (months.isEmpty()) {
                item(key = "noResults") {
                    EmptyState(
                        icon = Icons.Default.Search,
                        message = "Ninguna sesión coincide con «${query.trim()}»."
                    )
                }
            }

            months.forEach { month ->
                item(key = "header_${month.title}") {
                    SectionLabel(
                        text = month.title,
                        modifier = Modifier.padding(top = Spacing.md)
                    ) {
                        Text(
                            text = "${Fmt.plural(month.sessionCount, "sesión", "sesiones")} · ${Fmt.volumeCompact(month.tonnageKg)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDisabled
                        )
                    }
                }

                items(month.items, key = { it.sessionWithSets.session.id }) { item ->
                    SessionRow(item = item, onClick = { onNavigateToSessionDetail(item.sessionWithSets.session.id) })
                }
            }

            item { Spacer(modifier = Modifier.height(Spacing.xl)) }
        }
    }
}

@Composable
private fun SessionRow(item: SessionSummaryItem, onClick: () -> Unit) {
    AmoledCard(onClick = onClick, contentPadding = Spacing.md + Spacing.xs) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(40.dp)
            ) {
                Text(text = item.weekdayShort, style = OverlineStyle, color = TextSecondary)
                Text(text = item.dayOfMonth, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.sessionWithSets.session.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(
                        text = Fmt.volumeCompact(item.tonnageKg),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AccentSuccess
                    )
                }
                Text(
                    text = "${item.timeFormatted} · ${item.durationFormatted} · ${Fmt.plural(item.effectiveSetsCount, "serie", "series")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1
                )
                if (item.exercisePreview.isNotBlank()) {
                    Text(
                        text = item.exercisePreview,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDisabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
