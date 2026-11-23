package com.app.easyremind

import com.app.easyremind.ui.viewmodel.ClassFormState
import com.app.easyremind.ui.viewmodel.nextClassForm
import com.app.easyremind.ui.viewmodel.toEntity
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek

class NextClassTest {
    @Test fun nextEntryHasFreshIdentityAndRetainsOnlySchedulingDefaults() {
        val previous = ClassFormState(id = 42L, isNew = false, subjectName = "Science",
            instructor = "Teacher", room = "201", selectedDays = setOf(DayOfWeek.MONDAY),
            startMin = 420, endMin = 600, reminderMinutes = 10, loaded = true)
        val next = nextClassForm(previous)
        assertTrue(next.isNew)
        assertEquals(0L, next.toEntity().id)
        assertEquals("", next.subjectName)
        assertEquals("", next.instructor)
        assertEquals("", next.room)
        assertEquals(previous.selectedDays, next.selectedDays)
        assertEquals(10, next.reminderMinutes)
        assertEquals(600, next.startMin)
        assertEquals(660, next.endMin)
        assertEquals("Science", previous.subjectName)
    }
    @Test fun lateClassDoesNotSuggestAnInvalidOvernightRange() {
        val next = nextClassForm(ClassFormState(endMin = 1410))
        assertEquals(-1, next.startMin)
        assertEquals(-1, next.endMin)
    }
}
