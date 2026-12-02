package com.app.easyremind

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.app.easyremind.data.*
import com.app.easyremind.reminder.ClassReminderScheduler
import com.app.easyremind.util.ScheduleMath
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.time.LocalDateTime

/** Isolated data and a fake scheduler; never changes the user's schedule or alarms. */
@RunWith(AndroidJUnit4::class)
class RepositoryValidationTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: ScheduleRepository
    @Before fun setup() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        db = Room.inMemoryDatabaseBuilder(instrumentation.targetContext, AppDatabase::class.java).build()
        db.settingsDao().upsert(SettingsEntity(notificationsEnabled = false))
        repo = ScheduleRepository(db, object : ClassReminderScheduler {
            override fun rescheduleClass(clazz: ClassEntity, fromNow: LocalDateTime) = Unit
            override fun cancelClass(classId: Long) = Unit
        })
    }
    @After fun close() = db.close()
    private fun sample() = ClassEntity(subjectName = "Demo Science", room = "Lab 1", instructor = "Ms Reyes",
        daysBitmask = ScheduleMath.MON, startMin = 420, endMin = 480)

    @Test fun rejectsMissingFieldsAndInvalidTimesWithoutSaving() = runBlocking {
        val original = sample()
        for (invalid in listOf(original.copy(subjectName = " "), original.copy(daysBitmask = 0),
            original.copy(startMin = -1), original.copy(endMin = 1440), original.copy(endMin = 420))) {
            assertTrue(repo.saveClass(invalid, true) is ScheduleRepository.SaveResult.Failed)
        }
        assertTrue(repo.getAllClasses().isEmpty())
    }
    @Test fun rejectsOverlapAndDuplicateButAllowsBackToBackAndOtherDays() = runBlocking {
        assertEquals(ScheduleRepository.SaveResult.Ok, repo.saveClass(sample(), true))
        assertTrue(repo.saveClass(sample(), true) is ScheduleRepository.SaveResult.Failed)
        assertTrue(repo.saveClass(sample().copy(subjectName = "Overlap", startMin = 450, endMin = 510), true)
            is ScheduleRepository.SaveResult.Conflict)
        assertEquals(ScheduleRepository.SaveResult.Ok, repo.saveClass(sample().copy(subjectName = "Next", startMin = 480, endMin = 540), true))
        assertEquals(ScheduleRepository.SaveResult.Ok, repo.saveClass(sample().copy(daysBitmask = ScheduleMath.TUE), true))
        assertEquals(3, repo.getAllClasses().size)
    }
    @Test fun invalidBackupKeepsExistingClasses() = runBlocking {
        repo.saveClass(sample(), true)
        val before = repo.getAllClasses()
        val json = JSONObject(repo.exportJson())
        json.getJSONArray("classes").getJSONObject(0).put("endMin", 1600)
        assertTrue(repo.importJson(json.toString()) is ScheduleRepository.ImportResult.Error)
        assertEquals(before, repo.getAllClasses())
    }
    @Test fun exportAndImportRoundTripKeepsClassDetails() = runBlocking {
        repo.saveClass(sample(), true)
        val original = repo.getAllClasses().single()
        assertTrue(repo.importJson(repo.exportJson()) is ScheduleRepository.ImportResult.Success)
        val restored = repo.getAllClasses().single()
        assertEquals(original.subjectName, restored.subjectName)
        assertEquals(original.room, restored.room)
        assertEquals(original.instructor, restored.instructor)
        assertEquals(original.daysBitmask, restored.daysBitmask)
        assertEquals(original.startMin, restored.startMin)
        assertEquals(original.endMin, restored.endMin)
        assertEquals(original.reminderMinutes, restored.reminderMinutes)
        assertFalse(repo.getSettings().notificationsEnabled)
    }
    @Test fun schedulesSurviveClosingAndReopeningDatabase() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "review-" + UUID.randomUUID() + ".db"
        var disk = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        try {
            val id = disk.classDao().insert(sample())
            val original = disk.classDao().getById(id)
            disk.close()
            disk = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
            assertEquals(original, disk.classDao().getById(id))
        } finally {
            disk.close()
            context.deleteDatabase(name)
        }
    }
}
