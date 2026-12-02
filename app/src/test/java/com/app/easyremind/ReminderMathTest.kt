package com.app.easyremind

import com.app.easyremind.util.ReminderMath
import com.app.easyremind.util.Validation
import com.app.easyremind.ui.viewmodel.ClassFormState
import com.app.easyremind.ui.viewmodel.toEntity
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime

class ReminderMathTest {
    private val monday = LocalDateTime.of(2026, 11, 23, 6, 0)
    @Test fun reminderBeforeStartStaysThisWeek() {
        assertEquals(monday.withHour(7), ReminderMath.nextStart(monday, DayOfWeek.MONDAY, 420, 15))
    }
    @Test fun firedReminderMovesToNextWeek() {
        assertEquals(monday.plusWeeks(1).withHour(7), ReminderMath.nextStart(monday.withMinute(45), DayOfWeek.MONDAY, 420, 15))
    }
    @Test fun pastReminderBeforeClassMovesToNextWeek() {
        assertEquals(monday.plusWeeks(1).withHour(7), ReminderMath.nextStart(monday.withMinute(50), DayOfWeek.MONDAY, 420, 15))
    }
    @Test fun midnightClassReminderCanBeOnPreviousDay() {
        val sunday = monday.minusDays(1).withHour(23)
        assertEquals(monday.withHour(0).withMinute(30), ReminderMath.nextStart(sunday, DayOfWeek.MONDAY, 30, 60))
    }
    @Test fun zeroLeadAtStartMovesForward() {
        assertEquals(monday.plusWeeks(1).withHour(7), ReminderMath.nextStart(monday.withHour(7), DayOfWeek.MONDAY, 420, 0))
    }
    @Test fun invalidTimesAreRejected() {
        assertFalse(Validation.validTimeRange(-1, 60))
        assertFalse(Validation.validTimeRange(60, 1440))
        assertFalse(Validation.validTimeRange(60, 60))
        assertTrue(Validation.validTimeRange(0, 1439))
    }
    @Test fun editingKeepsDisabledStateAndCreationDate() {
        val entity = ClassFormState(id = 5, isNew = false, isEnabled = false, createdAt = 123).toEntity()
        assertFalse(entity.isEnabled)
        assertEquals(123L, entity.createdAt)
        assertEquals(5L, entity.id)
    }
    @Test fun shortRemindersAreAcceptedAndPreservedForBackups() {
        for (minutes in listOf(1, 2)) {
            assertTrue(Validation.validReminder(minutes))
            assertEquals(minutes, Validation.clampReminder(minutes))
            val start = ReminderMath.nextStart(monday, DayOfWeek.MONDAY, 420, minutes)
            assertEquals(monday.withHour(7).minusMinutes(minutes.toLong()), start.minusMinutes(minutes.toLong()))
        }
        assertFalse(Validation.validReminder(3))
    }
}
