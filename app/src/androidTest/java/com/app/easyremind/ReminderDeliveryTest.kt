package com.app.easyremind

import android.app.Notification
import android.app.NotificationManager
import androidx.core.app.NotificationManagerCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.app.easyremind.data.AppDatabase
import com.app.easyremind.data.ClassEntity
import com.app.easyremind.reminder.ReminderScheduler
import com.app.easyremind.util.ScheduleMath
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.util.UUID

/** Explicit device smoke test: adds one temporary class, then removes only that class and notification. */
@RunWith(AndroidJUnit4::class)
class ReminderDeliveryTest {
    @Test fun shortReminderReachesNotificationManager() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = AppDatabase.get(context)
        assumeTrue("Enable class reminders before the demo", db.settingsDao().get()?.notificationsEnabled != false)
        assumeTrue("Allow notifications before the demo", NotificationManagerCompat.from(context).areNotificationsEnabled())
        val manager = context.getSystemService(NotificationManager::class.java)
        val scheduler = ReminderScheduler(context)
        val now = LocalDateTime.now()
        var start = now.plusMinutes(2).withSecond(0).withNano(0)
        if (start.hour == 23 && start.minute == 59) start = start.plusMinutes(1)
        val subject = "Demo Reminder Check " + UUID.randomUUID().toString().take(8)
        val minute = start.hour * 60 + start.minute
        val saved = ClassEntity(subjectName = subject, room = "Temporary test",
            daysBitmask = ScheduleMath.bitFor(start.dayOfWeek), startMin = minute, endMin = (minute + 10).coerceAtMost(1439),
            reminderMinutes = 1)
        val id = db.classDao().insert(saved)
        try {
            scheduler.rescheduleClass(saved.copy(id = id))
            val deadline = System.nanoTime() + 125_000_000_000L
            var received = manager.activeNotifications.firstOrNull {
                it.notification.extras.getString(Notification.EXTRA_TITLE) == subject
            }
            while (received == null && System.nanoTime() < deadline) {
                delay(1_000)
                received = manager.activeNotifications.firstOrNull {
                    it.notification.extras.getString(Notification.EXTRA_TITLE) == subject
                }
            }
            assertNotNull("No reminder arrived within 125 seconds; check exact-alarm and battery settings", received)
        } finally {
            scheduler.cancelClass(id)
            if (db.classDao().getById(id)?.subjectName == subject) db.classDao().deleteById(id)
            manager.activeNotifications.filter {
                it.notification.extras.getString(Notification.EXTRA_TITLE) == subject
            }.forEach { manager.cancel(it.tag, it.id) }
        }
    }
}
