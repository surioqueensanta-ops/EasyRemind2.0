package com.app.easyremind

import com.app.easyremind.data.ClassEntity
import com.app.easyremind.util.ScheduleMath
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime

class HomeScheduleTest {
    @Test fun sundayFindsMondayClassInsteadOfShowingAllDone() {
        val monday = ClassEntity(id = 1, subjectName = "Science", daysBitmask = ScheduleMath.MON, startMin = 480, endMin = 600)
        val next = ScheduleMath.nextClass(listOf(monday), LocalDateTime.of(2026, 11, 22, 14, 0)) as ScheduleMath.NextClass.Upcoming
        assertEquals("2026-11-23", next.date.toString())
        assertEquals(monday.id, next.clazz.id)
    }
    @Test fun exactBoundaryMovesToTheNextClass() {
        val first = ClassEntity(id = 1, subjectName = "First", daysBitmask = ScheduleMath.MON, startMin = 480, endMin = 600)
        val second = first.copy(id = 2, subjectName = "Second", startMin = 600, endMin = 780)
        val current = ScheduleMath.nextClass(listOf(first, second), LocalDateTime.of(2026, 11, 23, 10, 0)) as ScheduleMath.NextClass.Current
        assertEquals(2L, current.clazz.id)
    }
}
