package com.studentgrowthos.app.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studentgrowthos.app.data.local.entity.AttendanceStatus
import com.studentgrowthos.app.domain.repository.SubjectAttendanceSummary
import com.studentgrowthos.app.ui.components.GlassCard

import androidx.compose.material.icons.outlined.EventAvailable
import com.studentgrowthos.app.ui.components.EmptyState

@Composable
fun AttendanceScreen(
    modifier: Modifier = Modifier,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val summaries by viewModel.summaries.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) { Icon(Icons.Filled.Add, null) }
        }
    ) { padding ->
        if (summaries.isEmpty()) {
            EmptyState(
                message = "No subjects yet",
                description = "Start tracking your attendance by adding your subjects.",
                icon = Icons.Outlined.EventAvailable
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(summaries) { summary ->
                    SubjectAttendanceCard(
                        summary = summary,
                        onMarkPresent = { viewModel.markToday(summary.subject.id, AttendanceStatus.PRESENT) },
                        onMarkAbsent = { viewModel.markToday(summary.subject.id, AttendanceStatus.ABSENT) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddSubjectDialog(onDismiss = { showAddDialog = false }, onAdd = { name, pct ->
            viewModel.addSubject(name, pct)
            showAddDialog = false
        })
    }
}

@Composable
private fun SubjectAttendanceCard(
    summary: SubjectAttendanceSummary,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(summary.subject.name, style = MaterialTheme.typography.titleMedium)
                val isBelowTarget = summary.percentage < summary.subject.requiredAttendancePercent
                Text(
                    "${"%.1f".format(summary.percentage)}%",
                    color = if (isBelowTarget) MaterialTheme.colorScheme.error else Color(0xFF00C9A7),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            LinearProgressIndicator(
                progress = { (summary.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            if (summary.percentage < summary.subject.requiredAttendancePercent) {
                Text(
                    "Attend the next ${summary.classesNeededToReachTarget()} classes in a row to reach ${summary.subject.requiredAttendancePercent}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onMarkPresent) { Text("Present") }
                OutlinedButton(onClick = onMarkAbsent) { Text("Absent") }
            }
        }
    }
}

@Composable
private fun AddSubjectDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var required by remember { mutableStateOf("75") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subject") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Subject name") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = required, onValueChange = { required = it }, label = { Text("Required attendance %") })
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(name, required.toIntOrNull() ?: 75) }) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
