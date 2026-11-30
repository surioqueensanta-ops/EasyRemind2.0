package com.app.easyremind

import com.app.easyremind.util.SubjectColors
import org.junit.Assert.*
import org.junit.Test

class SubjectColorsTest {
    @Test fun currentSubjectsHaveDistinctColors() {
        val subjects = listOf("ITSM", "Environmental Science", "Networking2", "SIA",
            "Mobile Application Development", "Integrative Programming", "Fundamental of Database")
        val colors = SubjectColors.assign(subjects, emptyMap())
        assertEquals(subjects.size, colors.size)
        assertEquals(subjects.size, colors.values.toSet().size)
    }

    @Test fun matchingNamesIgnoreCaseAndExtraSpaces() {
        val colors = SubjectColors.assign(listOf("  ITSM ", "itsm", "Mobile  Application", "mobile application"), emptyMap())
        assertEquals(2, colors.size)
        assertTrue(colors.containsKey("mobile application"))
    }

    @Test fun addDeleteAndReAddKeepExistingAssignments() {
        val first = SubjectColors.assign(listOf("Science", "Networking"), emptyMap())
        val added = SubjectColors.assign(listOf("Networking", "Science", "Programming"), first)
        first.forEach { (name, color) -> assertEquals(color, added[name]) }
        val deleted = SubjectColors.assign(listOf("Programming"), added)
        val restored = SubjectColors.assign(listOf("Science", "Programming"), deleted)
        assertEquals(added, restored)
    }

    @Test fun paletteExpandsWithoutRepeatingColors() {
        val subjects = (1..40).map { "Subject $it" }
        val colors = SubjectColors.assign(subjects, emptyMap())
        assertEquals(40, colors.size)
        assertEquals(40, colors.values.toSet().size)
        assertTrue(colors.values.all { it ushr 24 == 255 })
    }

    @Test fun classOrderingDoesNotChangeColors() {
        val subjects = listOf("Science", "Networking", "Programming")
        assertEquals(SubjectColors.assign(subjects, emptyMap()),
            SubjectColors.assign(subjects.reversed(), emptyMap()))
    }

    @Test fun conflictingSavedAssignmentsAreRepaired() {
        val old = mapOf("Science" to 123, "Networking" to 123)
        val colors = SubjectColors.assign(listOf("Science", "Networking"), old)
        assertEquals(2, colors.values.toSet().size)
        assertEquals(123, colors["science"])
    }
}
