package com.app.easyremind.util

import com.app.easyremind.data.ClassEntity
import java.time.DayOfWeek
import java.time.LocalDateTime

enum class ClassStatus(val label: String) {
    Finished("Finished"), Ongoing("Ongoing"), UpNext("Up Next"),
    Scheduled("Scheduled"), Disabled("Disabled")
}

// Status describes today's occurrence, never another weekday's weekly entry.
fun classStatus(
    clazz: ClassEntity,
    displayedDay: DayOfWeek,
    classes: List<ClassEntity>,
    now: LocalDateTime,
): ClassStatus? {
    if (!clazz.isEnabled) return ClassStatus.Disabled
    if (displayedDay != now.dayOfWeek || !ScheduleMath.hasDay(clazz.daysBitmask, displayedDay)) return null
    val minute = now.hour * 60 + now.minute
    if (minute >= clazz.endMin) return ClassStatus.Finished
    if (minute >= clazz.startMin) return ClassStatus.Ongoing
    val next = classes.filter {
        it.isEnabled && ScheduleMath.hasDay(it.daysBitmask, displayedDay) && it.startMin > minute
    }.minWithOrNull(compareBy<ClassEntity> { it.startMin }.thenBy { it.id })
    return if (next?.id == clazz.id) ClassStatus.UpNext else ClassStatus.Scheduled
}
