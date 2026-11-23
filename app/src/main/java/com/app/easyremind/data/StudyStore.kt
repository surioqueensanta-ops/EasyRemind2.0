package com.app.easyremind.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class StudyTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subject: String = "General",
    val due: String,
    val kind: String = "Assignment",
    val priority: String = "Normal",
    val done: Boolean = false,
    val remind: Boolean = true,
)

/** Local student tools, kept separate from the existing Room schedule schema. */
class StudyStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("study_tools", Context.MODE_PRIVATE)
    fun tasks(): List<StudyTask> = runCatching { decodeTasks(prefs.getString("tasks", "[]") ?: "[]") }.getOrDefault(emptyList())
    fun save(tasks: List<StudyTask>) {
        val scheduler = com.app.easyremind.reminder.TaskReminderScheduler(context)
        tasks().forEach { scheduler.cancel(it) }
        prefs.edit().putString("tasks", JSONArray().apply { tasks.forEach { put(taskJson(it)) } }.toString()).apply()
        tasks.forEach { scheduler.schedule(it) }
    }
    fun recordFocus(subject: String, durationMs: Long) {
        val history = history()
        history.put(JSONObject().put("id", UUID.randomUUID().toString()).put("date", LocalDate.now().toString())
            .put("subject", subject).put("minutes", durationMs / 60_000L))
        prefs.edit().putString("history", history.toString()).apply()
    }
    private fun history(): JSONArray = runCatching { JSONArray(prefs.getString("history", "[]")) }.getOrDefault(JSONArray())
    fun todayStats(): Pair<Int, Long> {
        val history = history()
        val today = LocalDate.now().toString()
        val entries = (0 until history.length()).map { history.getJSONObject(it) }.filter { it.optString("date") == today }
        return entries.size to entries.sumOf { it.optLong("minutes") }
    }
    fun recentHistory(): List<String> {
        val array = history()
        return (0 until array.length()).reversed().take(10).map {
            val entry = array.getJSONObject(it)
            "${entry.optString("date")} · ${entry.optString("subject")} · ${entry.optLong("minutes")} min"
        }
    }
    fun export(): JSONObject = JSONObject().put("tasks", JSONArray(prefs.getString("tasks", "[]")))
        .put("history", history())
    fun import(json: JSONObject, replace: Boolean) {
        val incoming = decodeTasks(json.optJSONArray("tasks")?.toString() ?: "[]")
        save(if (replace) incoming else (tasks() + incoming).distinctBy { it.id })
        val incomingHistory = json.optJSONArray("history") ?: JSONArray()
        val all = if (replace) JSONArray() else history()
        val existing = (0 until all.length()).map { all.getJSONObject(it).toString() }.toMutableSet()
        for (i in 0 until incomingHistory.length()) {
            val entry = incomingHistory.getJSONObject(i)
            if (existing.add(entry.toString())) all.put(entry)
        }
        prefs.edit().putString("history", all.toString()).apply()
    }
    companion object {
        fun validateBackup(json: JSONObject) {
            val tasks = decodeTasks(json.optJSONArray("tasks")?.toString() ?: "[]")
            require(tasks.all { it.title.isNotBlank() && it.title.length <= 120 && it.id.isNotBlank() }) { "Invalid study task in backup." }
            val history = json.optJSONArray("history") ?: JSONArray()
            for (i in 0 until history.length()) {
                val item = history.getJSONObject(i)
                LocalDate.parse(item.getString("date"))
                require(item.getLong("minutes") in 0..120) { "Invalid focus duration in backup." }
            }
        }
        fun decodeTasks(text: String): List<StudyTask> {
            val array = JSONArray(text)
            return (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                LocalDate.parse(obj.getString("due"))
                StudyTask(obj.getString("id"), obj.getString("title"), obj.optString("subject", "General"),
                    obj.getString("due"), obj.optString("kind", "Assignment"), obj.optString("priority", "Normal"), obj.optBoolean("done"), obj.optBoolean("remind", true))
            }
        }
        private fun taskJson(task: StudyTask) = JSONObject().put("id", task.id).put("title", task.title)
            .put("subject", task.subject).put("due", task.due).put("kind", task.kind)
            .put("priority", task.priority).put("done", task.done).put("remind", task.remind)
    }
}



