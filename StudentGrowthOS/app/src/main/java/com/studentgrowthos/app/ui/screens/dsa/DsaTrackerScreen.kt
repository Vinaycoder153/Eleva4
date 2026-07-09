package com.studentgrowthos.app.ui.screens.dsa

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
import com.studentgrowthos.app.data.local.entity.DsaDifficulty
import com.studentgrowthos.app.data.local.entity.DsaProblemEntity
import com.studentgrowthos.app.data.local.entity.DsaTopic
import com.studentgrowthos.app.ui.components.GlassCard

import androidx.compose.material.icons.outlined.Code
import com.studentgrowthos.app.ui.components.EmptyState

@Composable
fun DsaTrackerScreen(
    modifier: Modifier = Modifier,
    viewModel: DsaViewModel = hiltViewModel()
) {
    val problems by viewModel.problems.collectAsState()
    val streak by viewModel.streak.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        floatingActionButton = { FloatingActionButton(onClick = { showDialog = true }) { Icon(Icons.Filled.Add, null) } }
    ) { padding ->
        if (problems.isEmpty()) {
            EmptyState(
                message = "No problems solved yet",
                description = "Master data structures and algorithms one problem at a time.",
                icon = Icons.Outlined.Code
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Current Streak", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(" $streak days", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
                items(problems, key = { it.id }) { problem -> ProblemRow(problem) }
            }
        }
    }

    if (showDialog) {
        AddProblemDialog(onDismiss = { showDialog = false }, onAdd = { title, topic, diff, notes ->
            viewModel.logProblem(title, topic, diff, notes)
            showDialog = false
        })
    }
}

@Composable
private fun ProblemRow(problem: DsaProblemEntity) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(problem.title, style = MaterialTheme.typography.titleMedium)
            Text("${problem.topic.name} • ${problem.difficulty.name} • ${problem.platform}", style = MaterialTheme.typography.bodyMedium)
            if (problem.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(problem.notes, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AddProblemDialog(onDismiss: () -> Unit, onAdd: (String, DsaTopic, DsaDifficulty, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf(DsaTopic.ARRAYS) }
    var difficulty by remember { mutableStateOf(DsaDifficulty.EASY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Solved Problem") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Problem title") })
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DsaDifficulty.entries.forEach { d ->
                        FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d.name) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / approach") })
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(title, topic, difficulty, notes) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
