package com.app.easyremind.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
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
import com.app.easyremind.ui.components.NeoDropdown
import java.time.LocalDate

@Composable
fun StudyTasksCard(classes: List<ClassEntity>) {
    val context = LocalContext.current
    val store = remember { StudyStore(context) }
    var tasks by remember { mutableStateOf(store.tasks()) }
    var adding by remember { mutableStateOf(false) }
    var showCompleted by remember { mutableStateOf(false) }
    NeoCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming tasks", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = { adding = true }) { Text("+ Add") }
        }
        Text("Assignments and exams · stored on this device", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        val visible = tasks.filter { showCompleted || !it.done }.sortedWith(compareBy<StudyTask> { it.done }.thenBy { it.due })
        if (visible.isEmpty()) Text("No pending tasks. Add your next deadline.", modifier = Modifier.padding(vertical = 16.dp))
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
        if (tasks.any { it.done }) TextButton(onClick = { showCompleted = !showCompleted }) {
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
        AlertDialog(onDismissRequest = { adding = false }, title = { Text("Add a task") }, text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it.take(120) }, label = { Text("Task title") }, singleLine = true)
                val subjects = listOf("General") + classes.map { it.subjectName }.distinct()
                NeoDropdown("Subject", subject, subjects, { subject = subjects[it] })
                NeoDropdown("Type", kind, listOf("Assignment", "Exam"), { kind = listOf("Assignment", "Exam")[it] })
                NeoDropdown("Priority", priority, listOf("Normal", "High"), { priority = listOf("Normal", "High")[it] })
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


