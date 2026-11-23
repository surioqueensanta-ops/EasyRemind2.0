package com.app.easyremind.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import com.app.easyremind.data.StudyStore
import com.app.easyremind.data.StudyTask
import java.time.LocalDate
import java.time.ZoneId

class TaskReminderScheduler(private val context: Context) {
    private val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private fun intent(task: StudyTask) = PendingIntent.getBroadcast(context, 0,
        Intent(context, TaskReminderReceiver::class.java).setData(Uri.Builder().scheme("easyremind").authority("tasks").appendPath(task.id).build()),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun cancel(task: StudyTask) {
        alarms.cancel(intent(task))
        NotificationManagerCompat.from(context).cancel(task.id, 8800)
    }
    fun schedule(task: StudyTask) {
        if (task.done || !task.remind) return
        val at = LocalDate.parse(task.due).atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (at <= System.currentTimeMillis()) return
        // Inexact alarms avoid requiring special exact-alarm permission for deadlines.
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent(task))
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.data?.lastPathSegment ?: return
        val task = StudyStore(context).tasks().firstOrNull { it.id == id && !it.done && it.remind } ?: return
        Notifier(context).apply { createChannels(); showTaskReminder(task) }
    }
}

