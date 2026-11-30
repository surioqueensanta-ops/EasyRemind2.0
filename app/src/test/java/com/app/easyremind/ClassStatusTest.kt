package com.app.easyremind

import com.app.easyremind.data.ClassEntity
import com.app.easyremind.util.ClassStatus
import com.app.easyremind.util.ScheduleMath
import com.app.easyremind.util.classStatus
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime

class ClassStatusTest {
    private val now = LocalDateTime.of(2026, 11, 23, 14, 30)
    private val first = ClassEntity(id = 1, subjectName = "First", daysBitmask = ScheduleMath.MON, startMin = 420, endMin = 600)
    private val current = first.copy(id = 2, startMin = 840, endMin = 900)
    private val next = first.copy(id = 3, startMin = 900, endMin = 960)
    private val later = first.copy(id = 4, startMin = 1020, endMin = 1080)
    private val classes = listOf(first, current, next, later)

    @Test fun todayShowsFinishedCurrentNextAndLater() {
        assertEquals(ClassStatus.Finished, classStatus(first, DayOfWeek.MONDAY, classes, now))
        assertEquals(ClassStatus.Ongoing, classStatus(current, DayOfWeek.MONDAY, classes, now))
        assertEquals(ClassStatus.UpNext, classStatus(next, DayOfWeek.MONDAY, classes, now))
        assertEquals(ClassStatus.Scheduled, classStatus(later, DayOfWeek.MONDAY, classes, now))
    }

    @Test fun exactEndBoundarySwitchesCurrentClass() {
        val boundary = now.withHour(15).withMinute(0)
        assertEquals(ClassStatus.Finished, classStatus(current, DayOfWeek.MONDAY, classes, boundary))
        assertEquals(ClassStatus.Ongoing, classStatus(next, DayOfWeek.MONDAY, classes, boundary))
        assertEquals(ClassStatus.UpNext, classStatus(later, DayOfWeek.MONDAY, classes, boundary))
    }

    @Test fun anotherWeekdayNeverShowsTodaysStatus() {
        assertNull(classStatus(first, DayOfWeek.TUESDAY, classes, now))
    }

    @Test fun disabledClassCannotBecomeUpNext() {
        val disabled = next.copy(isEnabled = false)
        val list = listOf(disabled, later)
        assertEquals(ClassStatus.Disabled, classStatus(disabled, DayOfWeek.MONDAY, list, now))
        assertEquals(ClassStatus.UpNext, classStatus(later, DayOfWeek.MONDAY, list, now))
    }
}
