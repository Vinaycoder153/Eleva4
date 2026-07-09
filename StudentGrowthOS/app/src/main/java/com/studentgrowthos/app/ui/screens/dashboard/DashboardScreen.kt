package com.studentgrowthos.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studentgrowthos.app.ui.components.GlassCard
import com.studentgrowthos.app.ui.components.StatCard
import com.studentgrowthos.app.ui.navigation.Screen
import com.studentgrowthos.app.ui.theme.BrandGradient
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color

import com.studentgrowthos.app.ui.components.ShimmerItem

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val aiTip by viewModel.aiTip.collectAsState()

    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text("Your growth snapshot", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.height(8.dp))
            }
        }

        item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandGradient, RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column {
                    Text("🤖 AI Mentor Tip", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(aiTip, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            }
        }

        if (state.isLoading) {
            items(4) { ShimmerItem(height = 120.dp) }
        } else {
            item { StatCard(label = "Active Tasks", value = "${state.activeTaskCount}", icon = Icons.Filled.CheckCircle) }
            item { StatCard(label = "Attendance", value = "${"%.1f".format(state.overallAttendancePercent)}%", icon = Icons.Filled.EventAvailable) }
            item { StatCard(label = "DSA Streak", value = "${state.dsaStreak} days", icon = Icons.Filled.LocalFireDepartment) }
            item { StatCard(label = "Problems Solved", value = "${state.totalSolved}", icon = Icons.Filled.Code) }
        }

        item(span = { GridItemSpan(2) }) {
            Text("Quick Access", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        }

        val quickLinks = listOf(
            Triple("Tasks", Icons.Filled.Checklist, Screen.Tasks.route),
            Triple("Attendance", Icons.Filled.EventAvailable, Screen.Attendance.route),
            Triple("Habits", Icons.Filled.Repeat, Screen.Habits.route),
            Triple("DSA Tracker", Icons.Filled.Code, Screen.Dsa.route)
        )
        items(quickLinks) { (label, icon, route) ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate(route) }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                }
            }
        }
    }
}
