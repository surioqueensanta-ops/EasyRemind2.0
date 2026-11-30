package com.app.easyremind.data

import android.content.Context
import com.app.easyremind.util.SubjectColors

class SubjectColorStore(context: Context) {
    private val prefs = context.getSharedPreferences("subject_colors", Context.MODE_PRIVATE)

    @Synchronized
    fun assign(subjects: List<String>): Map<String, Int> {
        val saved = prefs.all.mapNotNull { (key, value) ->
            if (key.startsWith("subject:") && value is Int) key.removePrefix("subject:") to value else null
        }.toMap()
        val assignments = SubjectColors.assign(subjects, saved)
        if (assignments != saved) {
            prefs.edit().apply {
                assignments.forEach { (subject, color) -> putInt("subject:$subject", color) }
            }.apply()
        }
        return assignments
    }
}
