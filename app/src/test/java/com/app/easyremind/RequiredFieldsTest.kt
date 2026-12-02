package com.app.easyremind

import com.app.easyremind.util.Validation
import org.junit.Assert.*
import org.junit.Test

class RequiredFieldsTest {
    private fun errors(subject: String = "Science", hasDay: Boolean = true,
        start: Int = 420, end: Int = 480) = Validation.validate(subject, "", "", hasDay,
            start, end, start >= 0, end >= 0)

    @Test fun blankSubjectIsRejected() {
        assertTrue(errors(subject = "   ").any { it is Validation.FieldError.Subject })
    }
    @Test fun missingDayIsRejected() {
        assertTrue(Validation.FieldError.NoDays in errors(hasDay = false))
    }
    @Test fun missingStartAndEndHaveSpecificMessages() {
        val result = errors(start = -1, end = -1)
        assertTrue(Validation.FieldError.NoStart in result)
        assertTrue(Validation.FieldError.NoEnd in result)
        assertFalse(Validation.FieldError.EndBeforeStart in result)
    }
    @Test fun instructorAndRoomCanRemainOptional() {
        assertTrue(errors().isEmpty())
    }
    @Test fun endMustBeAfterStart() {
        assertTrue(Validation.FieldError.EndBeforeStart in errors(end = 400))
        assertTrue(Validation.FieldError.SameTime in errors(end = 420))
    }
}
