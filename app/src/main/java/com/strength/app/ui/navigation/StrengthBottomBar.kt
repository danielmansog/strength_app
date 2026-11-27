package com.strength.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.strength.app.ui.components.ThinDivider
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.AmoledElevated
import com.strength.app.ui.theme.TextDisabled
import com.strength.app.ui.theme.TextPrimary

enum class BottomTab(
    val route: Screen,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    TRAIN(Screen.Train, "Entrenar", Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    HISTORY(Screen.History, "Historial", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    PROGRESS(Screen.Progress, "Progreso", Icons.Outlined.Insights, Icons.Filled.Insights),
    SETTINGS(Screen.Settings, "Ajustes", Icons.Outlined.Settings, Icons.Filled.Settings)
}

@Composable
fun StrengthBottomBar(
    currentRoute: String?,
    onNavigateToTab: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        ThinDivider()
        NavigationBar(
            containerColor = AmoledBlack,
            contentColor = TextPrimary,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = currentRoute?.contains(tab.route::class.simpleName ?: "") == true
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigateToTab(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextPrimary,
                        selectedTextColor = TextPrimary,
                        unselectedIconColor = TextDisabled,
                        unselectedTextColor = TextDisabled,
                        indicatorColor = AmoledElevated
                    )
                )
            }
        }
    }
}
