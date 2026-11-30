package com.app.easyremind.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.app.easyremind.data.ClassEntity
import com.app.easyremind.data.ScheduleRepository
import com.app.easyremind.util.ScheduleMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek

data class ClassFormState(
    val id: Long = -1L,
    val isNew: Boolean = true,
    val subjectName: String = "",
    val instructor: String = "",
    val room: String = "",
    val selectedDays: Set<DayOfWeek> = emptySet(),
    val startMin: Int = -1,
    val endMin: Int = -1,
    val reminderMinutes: Int = 15,
    val loaded: Boolean = false,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val startSet: Boolean get() = startMin >= 0
    val endSet: Boolean get() = endMin >= 0
}

class ClassEditorViewModel(app: Application, classId: Long) : AndroidViewModel(app) {

    private val repository = app.container().repository

    private val _form = MutableStateFlow(ClassFormState(id = classId, isNew = classId < 0))
    val form = _form.asStateFlow()

    init {
        if (classId >= 0) {
            viewModelScope.launch {
                val savedClass = repository.getClass(classId) ?: return@launch
                _form.value = ClassFormState(
                    id = savedClass.id,
                    isNew = false,
                    subjectName = savedClass.subjectName,
                    instructor = savedClass.instructor,
                    room = savedClass.room,
                    selectedDays = ScheduleMath.daySetOf(savedClass.daysBitmask),
                    startMin = savedClass.startMin,
                    endMin = savedClass.endMin,
                    reminderMinutes = savedClass.reminderMinutes,
                    loaded = true,
                    isEnabled = savedClass.isEnabled,
                    createdAt = savedClass.createdAt,
                )
            }
        } else {
            viewModelScope.launch {
                val settings = repository.getSettings()
                _form.value = _form.value.copy(
                    reminderMinutes = settings.defaultReminderMinutes,
                    loaded = true,
                )
            }
        }
    }

    fun onSubjectChange(value: String) = update { it.copy(subjectName = value) }
    fun onInstructorChange(value: String) = update { it.copy(instructor = value) }
    fun onRoomChange(value: String) = update { it.copy(room = value) }

    fun toggleDay(day: DayOfWeek) = update {
        val days = if (day in it.selectedDays) it.selectedDays - day else it.selectedDays + day
        it.copy(selectedDays = days)
    }

    fun setStart(minutes: Int) = update { it.copy(startMin = minutes) }
    fun setEnd(minutes: Int) = update { it.copy(endMin = minutes) }
    fun prepareNext() {
        _form.value = nextClassForm(_form.value)
    }
    fun setReminder(minutes: Int) = update { it.copy(reminderMinutes = minutes) }

    private inline fun update(transform: (ClassFormState) -> ClassFormState) {
        _form.value = transform(_form.value)
    }

    suspend fun save(): ScheduleRepository.SaveResult {
        val currentForm = _form.value
        val entity = currentForm.toEntity()
        return repository.saveClass(entity, isNew = currentForm.isNew)
    }

    companion object {
        fun factory(classId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                ClassEditorViewModel(app, classId)
            }
        }
    }
}
// Room assigns a new ID when a new class uses 0.
internal fun ClassFormState.toEntity(): ClassEntity = ClassEntity(
    id = if (isNew) 0L else id,
    subjectName = subjectName.trim(),
    instructor = instructor.trim(),
    room = room.trim(),
    daysBitmask = ScheduleMath.bitmaskOf(selectedDays),
    startMin = startMin,
    endMin = endMin,
    reminderMinutes = reminderMinutes,
    isEnabled = isEnabled,
    createdAt = createdAt,
)

// Keep the selected days and suggest the next one-hour slot.
internal fun nextClassForm(previous: ClassFormState): ClassFormState {
    val start = previous.endMin.takeIf { it in 0..1379 } ?: -1
    return ClassFormState(
        selectedDays = previous.selectedDays,
        startMin = start,
        endMin = if (start >= 0) start + 60 else -1,
        reminderMinutes = previous.reminderMinutes,
        loaded = true,
    )
}