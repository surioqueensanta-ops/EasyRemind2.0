package com.app.easyremind

import com.app.easyremind.data.ClassEntity
import com.app.easyremind.util.WeeklyLayout
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek

class WeeklyLayoutTest {
    private fun clazz(id: Long, start: Int, end: Int) = ClassEntity(
        id = id, subjectName = "Class $id", startMin = start, endMin = end,
    )

    @Test fun mondayAndSundayOrdersMatchTheirHeaders() {
        assertEquals(DayOfWeek.MONDAY, WeeklyLayout.orderedDays("MONDAY").first())
        assertEquals(DayOfWeek.SUNDAY, WeeklyLayout.orderedDays("MONDAY").last())
        assertEquals(DayOfWeek.SUNDAY, WeeklyLayout.orderedDays("SUNDAY").first())
        assertEquals(7, WeeklyLayout.orderedDays("SUNDAY").distinct().size)
    }

    @Test fun adjacentClassesUseFullWidthAndAreNotRepeatedPerHour() {
        val result = WeeklyLayout.placements(listOf(clazz(1, 600, 780), clazz(2, 780, 840)))
        assertEquals(2, result.size)
        assertTrue(result.all { it.lane == 0 && it.lanes == 1 })
    }

    @Test fun chainedOverlapsHaveConsistentWidthsAndNoLaneCollisions() {
        val result = WeeklyLayout.placements(listOf(clazz(1, 480, 600), clazz(2, 540, 660), clazz(3, 600, 720)))
        assertTrue(result.all { it.lanes == 2 })
        for (a in result) for (b in result) {
            if (a.clazz.id != b.clazz.id && a.clazz.startMin < b.clazz.endMin && b.clazz.startMin < a.clazz.endMin) {
                assertNotEquals(a.lane, b.lane)
            }
        }
    }

    @Test fun disabledAndInvalidClassesAreExcluded() {
        assertTrue(WeeklyLayout.placements(listOf(clazz(1, 600, 600), clazz(2, 480, 540).copy(isEnabled = false))).isEmpty())
    }
}
