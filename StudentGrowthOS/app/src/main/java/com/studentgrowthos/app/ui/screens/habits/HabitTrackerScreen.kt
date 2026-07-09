package com.studentgrowthos.app.ui.screens.habits

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studentgrowthos.app.data.local.entity.HabitEntity
import com.studentgrowthos.app.ui.components.GlassCard

import androidx.compose.material.icons.outlined.Repeat
import com.studentgrowthos.app.ui.components.EmptyState

@Composable
fun HabitTrackerScreen(
    modifier: Modifier = Modifier,
    viewModel: HabitViewModel = hiltViewModel()
) {
    val habits by viewModel.habits.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        floatingActionButton = { FloatingActionButton(onClick = { showDialog = true }) { Icon(Icons.Filled.Add, null) } }
    ) { padding ->
        if (habits.isEmpty()) {
            EmptyState(
                message = "No habits yet",
                description = "Consistency is key. Add a habit to start building your streak!",
                icon = Icons.Outlined.Repeat
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(habits, key = { it.id }) { habit ->
                    HabitRow(habit) { viewModel.checkInToday(habit.id) }
                }
            }
        }
    }

    if (showDialog) {
        AddHabitDialog(onDismiss = { showDialog = false }, onAdd = { name ->
            viewModel.addHabit(name, "🔥")
            showDialog = false
        })
    }
}

@Composable
private fun HabitRow(habit: HabitEntity, onCheckIn: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(habit.emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text(" ${habit.currentStreak} day streak", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(onClick = onCheckIn) { Text("Check in") }
        }
    }
}

@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Habit") },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("e.g. Read for 20 minutes") }) },
        confirmButton = { TextButton(onClick = { onAdd(name) }) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
