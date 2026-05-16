package com.example.primerlabcompose.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.local.preferences.CalendarPreferencesManager
import com.example.primerlabcompose.data.model.BottomNavItem
import com.example.primerlabcompose.data.model.CalendarUiState
import com.example.primerlabcompose.data.model.CalendarView
import com.example.primerlabcompose.data.model.MonthYear
import com.example.primerlabcompose.data.model.SimpleDate
import com.example.primerlabcompose.data.model.TaskDraft
import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.model.CreateTaskRequest
import com.example.primerlabcompose.data.remote.model.UpdateTaskRequest
import com.example.primerlabcompose.data.remote.model.Task as RemoteTask
import com.example.primerlabcompose.data.repository.TasksRemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

// ── ViewModel del Calendario ───────────────────────────────────────────────────

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val tasksRepository: TasksRemoteRepository,
    private val calendarPreferencesManager: CalendarPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState(isLoading = true))
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        val savedState = calendarPreferencesManager.loadState()
        _uiState.update {
            it.copy(
                selectedView = savedState.selectedView,
                currentMonth = savedState.currentMonth,
                selectedDay = savedState.selectedDay,
                selectedNavItem = savedState.selectedNavItem
            )
        }

        refreshMonthDots()
        _uiState.value.selectedDay?.let { refreshTasksForDay(it) }
    }

    fun onViewSelected(view: CalendarView) {
        _uiState.update { it.copy(selectedView = view) }
        calendarPreferencesManager.saveSelectedView(view)
    }

    fun onPreviousMonth() {
        val month = _uiState.value.currentMonth.prev()
        _uiState.update {
            it.copy(
                currentMonth = month,
                errorMessage = null
            )
        }
        calendarPreferencesManager.saveCurrentMonth(month)
        refreshMonthDots(month)
    }

    fun onNextMonth() {
        val month = _uiState.value.currentMonth.next()
        _uiState.update {
            it.copy(
                currentMonth = month,
                errorMessage = null
            )
        }
        calendarPreferencesManager.saveCurrentMonth(month)
        refreshMonthDots(month)
    }

    fun onDayClick(date: SimpleDate) {
        _uiState.update { it.copy(selectedDay = date) }
        calendarPreferencesManager.saveSelectedDay(date)
        refreshTasksForDay(date)
    }

    fun onTaskToggle(taskId: String) {
        viewModelScope.launch {
            when (tasksRepository.toggleTask(taskId)) {
                is NetworkResult.Success -> {
                    refreshMonthDots()
                    _uiState.value.selectedDay?.let { refreshTasksForDay(it) }
                }

                is NetworkResult.Error -> {
                    _uiState.update { it.copy(errorMessage = "No se pudo actualizar la tarea") }
                }
            }
        }
    }

    fun createTask(draft: TaskDraft) {
        val title = draft.title.trim()
        val day = draft.day.trim().toIntOrNull()
        val monthInput = draft.month.trim().toIntOrNull()
        val year = draft.year.trim().toIntOrNull()
        val month = monthInput?.takeIf { it in 1..12 }?.minus(1)

        Log.d("TaskDebug", "VM createTask input=$draft")
        Log.d("TaskDebug", "VM parsed title=$title, day=$day, monthInput=$monthInput, month0Based=$month, year=$year")

        if (title.isBlank() || day == null || day !in 1..31 || month == null || year == null || year < 1900) {
            Log.e("TaskDebug", "VM validation failed")
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = "Completa el título y una fecha válida"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val request = CreateTaskRequest(
                title = title,
                subtitle = draft.subtitle.trim().ifBlank { null },
                notes = draft.notes.trim().ifBlank { null },
                dueDay = day,
                dueMonth = month,
                dueYear = year,
                priority = draft.priority.uppercase(),
                status = draft.status.uppercase(),
                scheduleText = draft.scheduleText.trim().ifBlank { null },
                categoryId = draft.categoryId.trim().ifBlank { null }
            )

            Log.d("TaskDebug", "VM request=$request")

            when (val result = tasksRepository.createTask(request)) {
                is NetworkResult.Success -> {
                    Log.d("TaskDebug", "VM POST success taskId=${result.data.id}")
                    val currentState = _uiState.value
                    _uiState.update { it.copy(isSubmitting = false, taskCreated = true) }
                    refreshMonthDots(currentState.currentMonth)

                    val selectedDay = currentState.selectedDay
                    if (selectedDay != null &&
                        selectedDay.day == day &&
                        selectedDay.month == month &&
                        selectedDay.year == year
                    ) {
                        refreshTasksForDay(selectedDay)
                    }
                }

                is NetworkResult.Error -> {
                    Log.e("TaskDebug", "VM POST error code=${result.code} message=${result.message}")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun updateTask(taskId: String, draft: TaskDraft) {
        val title = draft.title.trim()
        val day = draft.day.trim().toIntOrNull()
        val monthInput = draft.month.trim().toIntOrNull()
        val year = draft.year.trim().toIntOrNull()
        val month = monthInput?.takeIf { it in 1..12 }?.minus(1)

        if (title.isBlank() || day == null || day !in 1..31 || month == null || year == null || year < 1900) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = "Completa el título y una fecha válida"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, taskUpdated = false) }

            val request = UpdateTaskRequest(
                title = title,
                subtitle = draft.subtitle.trim().ifBlank { null },
                notes = draft.notes.trim().ifBlank { null },
                dueDay = day,
                dueMonth = month,
                dueYear = year,
                priority = draft.priority.uppercase(),
                status = draft.status.uppercase(),
                scheduleText = draft.scheduleText.trim().ifBlank { null },
                categoryId = draft.categoryId.trim().ifBlank { null }
            )

            when (val result = tasksRepository.updateTask(taskId, request)) {
                is NetworkResult.Success -> {
                    val currentState = _uiState.value
                    _uiState.update { it.copy(isSubmitting = false, taskUpdated = true) }
                    refreshMonthDots(currentState.currentMonth)
                    currentState.selectedDay?.let { refreshTasksForDay(it) }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null, taskDeleted = false) }
            when (val result = tasksRepository.deleteTask(taskId)) {
                is NetworkResult.Success -> {
                    val currentState = _uiState.value
                    _uiState.update { it.copy(isDeleting = false, taskDeleted = true) }
                    refreshMonthDots(currentState.currentMonth)
                    currentState.selectedDay?.let { refreshTasksForDay(it) }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onNavItemSelected(item: BottomNavItem) {
        _uiState.update { it.copy(selectedNavItem = item) }
        calendarPreferencesManager.saveSelectedNavItem(item)
    }

    fun onTaskCreationHandled() {
        _uiState.update { it.copy(taskCreated = false) }
    }

    fun onTaskUpdatedHandled() {
        _uiState.update { it.copy(taskUpdated = false) }
    }

    fun onTaskDeletedHandled() {
        _uiState.update { it.copy(taskDeleted = false) }
    }

    private fun refreshMonthDots(monthYear: MonthYear = _uiState.value.currentMonth) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = tasksRepository.getTasks(month = monthYear.month, year = monthYear.year)) {
                is NetworkResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            dotsOnDays = calculateDots(result.data),
                            isLoading = false
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, dotsOnDays = emptySet()) }
                }
            }
        }
    }

    private fun refreshTasksForDay(date: SimpleDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = tasksRepository.getTasks(day = date.day, month = date.month, year = date.year)) {
                is NetworkResult.Success -> {
                    val emptyMessage = if (result.data.isEmpty()) "No hay tareas para este día" else null
                    _uiState.update { currentState ->
                        currentState.copy(
                            tasks = result.data,
                            isLoading = false,
                            errorMessage = emptyMessage
                        )
                    }
                }

                is NetworkResult.Error -> {
                    val message = if (result.code == 404) "No hay tareas para este día" else result.message
                    _uiState.update {
                        it.copy(
                            tasks = emptyList(),
                            isLoading = false,
                            errorMessage = message
                        )
                    }
                }
            }
        }
    }

    private fun calculateDots(tasks: List<RemoteTask>): Set<Int> {
        return tasks.map { it.dueDay }.toSet()
    }
}
