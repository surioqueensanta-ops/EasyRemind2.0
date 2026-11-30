package com.app.easyremind.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.app.easyremind.data.ClassEntity
import com.app.easyremind.data.StudyStore
import com.app.easyremind.data.StudyTask
import com.app.easyremind.ui.components.NeoCard

import java.time.LocalDate

@Composable
fun StudyTasksCard(classes: List<ClassEntity>) {
    val context = LocalContext.current
    val store = remember { StudyStore(context) }
    var tasks by remember { mutableStateOf(store.tasks()) }
    var adding by remember { mutableStateOf(false) }
    var showCompleted by remember { mutableStateOf(false) }
    val compact = tasks.none { !it.done } && !showCompleted
    val completedCount = tasks.count { it.done }
    NeoCard(Modifier.fillMaxWidth(), contentPadding = if (compact) 12.dp else 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming tasks", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = { adding = true }) { Text("+ Add Task") }
        }
        if (!compact) {
            Text("Assignments and exams · stored on this device",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val visible = tasks.filter { showCompleted || !it.done }
            .sortedWith(compareBy<StudyTask> { it.done }.thenBy { it.due })
        if (visible.isEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("No pending tasks. You're all caught up.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (completedCount > 0) {
                    TextButton(onClick = { showCompleted = true }) {
                        Text("Completed ($completedCount)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        visible.forEach { task ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = task.done, onCheckedChange = { done ->
                    tasks = tasks.map { if (it.id == task.id) it.copy(done = done) else it }
                    store.save(tasks)
                })
                Column(Modifier.weight(1f)) {
                    Text(task.title, textDecoration = if (task.done) TextDecoration.LineThrough else null)
                    val overdue = !task.done && LocalDate.parse(task.due).isBefore(LocalDate.now())
                    Text("${task.subject} · ${task.kind} · ${task.priority}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (overdue) "Overdue" else "Due"} ${task.due}", style = MaterialTheme.typography.bodySmall,
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (!compact && completedCount > 0) TextButton(onClick = { showCompleted = !showCompleted }) {
            Text(if (showCompleted) "Hide completed" else "Show completed (${tasks.count { it.done }})")
        }
    }
    if (adding) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("General") }
        var remind by remember { mutableStateOf(true) }
        var kind by remember { mutableStateOf("Assignment") }
        var priority by remember { mutableStateOf("Normal") }
        var due by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
        AlertDialog(onDismissRequest = { adding = false }, containerColor = MaterialTheme.colorScheme.surface, title = { Text("Add Task", style = MaterialTheme.typography.titleLarge) }, text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it.take(120) }, label = { Text("Task title") },
                    placeholder = { Text("e.g. Finish networking activity") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                val subjects = listOf("General") + classes.map { it.subjectName }.distinct()
                TaskSubjectSelector(subject, subjects, onSelect = { subject = it })
                TaskChoiceChips("Type", listOf("Assignment", "Exam"), kind, onSelect = { kind = it })
                TaskChoiceChips("Priority", listOf("Normal", "High"), priority, onSelect = { priority = it })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(remind, { remind = it })
                    Text("Remind around 9 AM on the due date", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = {
                    DatePickerDialog(context, { _, year, month, day -> due = LocalDate.of(year, month + 1, day) },
                        due.year, due.monthValue - 1, due.dayOfMonth).show()
                }) { Text("Due date: $due") }
            }
        }, confirmButton = {
            TextButton(enabled = title.isNotBlank(), onClick = {
                tasks = tasks + StudyTask(title = title.trim(), subject = subject, due = due.toString(), kind = kind, priority = priority, remind = remind)
                store.save(tasks)
                adding = false
            }) { Text("Save task") }
        }, dismissButton = { TextButton(onClick = { adding = false }) { Text("Cancel") } })
    }
}



@Composable
private fun TaskChoiceChips(
    label: String,
    choices: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { choice ->
                FilterChip(
                    selected = choice == selected,
                    onClick = { onSelect(choice) },
                    label = { Text(choice, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }
    }
}

@Composable
private fun TaskSubjectSelector(
    selected: String,
    subjects: List<String>,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text("Subject", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val menuWidth = maxWidth
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(selected, modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose subject")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(menuWidth).heightIn(max = 220.dp),
            ) {
                subjects.forEach { subject ->
                    DropdownMenuItem(
                        text = { Text(subject, style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        onClick = {
                            onSelect(subject)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}