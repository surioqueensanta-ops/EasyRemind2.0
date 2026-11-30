package com.app.easyremind

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.app.easyremind.data.*
import com.app.easyremind.ui.viewmodel.ClassFormState
import com.app.easyremind.ui.viewmodel.toEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek

/** Uses an isolated in-memory database; never clears the installed app's database. */
@RunWith(AndroidJUnit4::class)
class ClassPersistenceTest {
    private lateinit var db: AppDatabase
    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, AppDatabase::class.java)
            .addCallback(ClassIdRepair).allowMainThreadQueries().build()
    }
    @After fun close() = db.close()
    private fun form(subject: String, start: Int) = ClassFormState(
        id = -1L, isNew = true, subjectName = subject, selectedDays = setOf(DayOfWeek.MONDAY),
        startMin = start, endMin = start + 60, loaded = true,
    )
    @Test fun addingThreeClassesKeepsAllThreeRows() = runBlocking {
        val dao = db.classDao()
        val ids = listOf("Science", "Networking", "Programming").mapIndexed { index, subject ->
            dao.insert(form(subject, 480 + index * 60).toEntity())
        }
        assertTrue(ids.all { it > 0 })
        assertEquals(3, ids.distinct().size)
        assertEquals(listOf("Science", "Networking", "Programming"), dao.getAll().map { it.subjectName })
    }
    @Test fun editChangesOnlyTheSelectedClass() = runBlocking {
        val dao = db.classDao()
        val first = dao.insert(form("Science", 480).toEntity())
        val second = dao.insert(form("Networking", 600).toEntity())
        dao.update(form("Updated science", 480).copy(id = first, isNew = false).toEntity())
        assertEquals(2, dao.getAll().size)
        assertEquals("Updated science", dao.getById(first)?.subjectName)
        assertEquals("Networking", dao.getById(second)?.subjectName)
    }
    @Test fun duplicateExplicitIdFailsWithoutOverwriting() = runBlocking {
        val dao = db.classDao()
        val id = dao.insert(form("Science", 480).toEntity())
        val failed = runCatching { dao.insert(form("Replacement", 600).toEntity().copy(id = id)) }.isFailure
        assertTrue(failed)
        assertEquals("Science", dao.getById(id)?.subjectName)
    }
    @Test fun legacyNegativeIdIsRepairedWithoutLosingItsFields() = runBlocking {
        val dao = db.classDao()
        val original = form("Legacy science", 480).toEntity().copy(id = -1, room = "Lab 2")
        dao.insert(original)
        ClassIdRepair.repair(db.openHelper.writableDatabase)
        val repaired = dao.getAll().single()
        assertTrue(repaired.id > 0)
        assertEquals(original.copy(id = repaired.id), repaired)
        dao.insert(form("New class", 600).toEntity())
        assertEquals(2, dao.getAll().size)
        assertEquals("Legacy science", dao.getById(repaired.id)?.subjectName)
    }
    @Test fun undoRestoresAllFieldsAndKeepsOtherClasses() = runBlocking {
        val dao = db.classDao()
        val original = form("Science", 480).toEntity().copy(
            room = "Lab 2", instructor = "Ms Reyes", reminderMinutes = 30, isEnabled = false)
        val id = dao.insert(original)
        val saved = dao.getById(id)!!
        val otherId = dao.insert(form("Networking", 600).toEntity())
        dao.deleteById(id)
        assertNull(dao.getById(id))
        assertTrue(dao.restoreDeleted(saved))
        assertEquals(saved, dao.getById(id))
        assertEquals("Networking", dao.getById(otherId)?.subjectName)
        assertEquals(2, dao.getAll().size)
    }

    @Test fun repeatedUndoCannotOverwriteAnExistingRow() = runBlocking {
        val dao = db.classDao()
        val id = dao.insert(form("Science", 480).toEntity())
        val saved = dao.getById(id)!!
        dao.deleteById(id)
        assertTrue(dao.restoreDeleted(saved))
        dao.update(saved.copy(subjectName = "Edited after restore"))
        assertFalse(dao.restoreDeleted(saved))
        assertEquals("Edited after restore", dao.getById(id)?.subjectName)
        assertEquals(1, dao.getAll().size)
    }
}
