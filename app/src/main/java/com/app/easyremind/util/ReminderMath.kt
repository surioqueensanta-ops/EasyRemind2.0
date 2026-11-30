package com.app.easyremind.util

import java.time.DayOfWeek
import java.time.LocalDateTime

object ReminderMath {
    fun nextStart(now: LocalDateTime, day: DayOfWeek, startMin: Int, leadMinutes: Int): LocalDateTime {
        require(startMin in 0..1439 && leadMinutes >= 0)
        var start = now.toLocalDate().plusDays(((day.value - now.dayOfWeek.value + 7) % 7).toLong())
            .atTime(startMin / 60, startMin % 60)
        if (!start.minusMinutes(leadMinutes.toLong()).isAfter(now)) start = start.plusWeeks(1)
        return start
    }
}
