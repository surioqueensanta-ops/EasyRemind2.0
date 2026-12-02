package com.app.easyremind.reminder

import com.app.easyremind.data.ClassEntity
import java.time.LocalDateTime

/** Keeps database tests independent of the installed app's real alarms. */
interface ClassReminderScheduler {
    fun rescheduleClass(clazz: ClassEntity, fromNow: LocalDateTime = LocalDateTime.now())
    fun cancelClass(classId: Long)
}
