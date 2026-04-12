package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.local.preferences.CalendarPreferencesManager
import com.example.primerlabcompose.data.model.*
import com.example.primerlabcompose.data.repository.TasksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ── ViewModel del Calendario ───────────────────────────────────────────────────

class CalendarViewModel(
    private val tasksRepository: TasksRepository,
    private val calendarPreferencesManager: CalendarPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var cachedTasks: List<Task> = emptyList()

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

        viewModelScope.launch {
            tasksRepository.ensureSeedData()
            tasksRepository.observeTasks().collect { tasks ->
                cachedTasks = tasks
                updateTasksState(tasks)
            }
        }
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
                dotsOnDays = calculateDots(cachedTasks, month)
            )
        }
        calendarPreferencesManager.saveCurrentMonth(month)
    }

    fun onNextMonth() {
        val month = _uiState.value.currentMonth.next()
        _uiState.update {
            it.copy(
                currentMonth = month,
                dotsOnDays = calculateDots(cachedTasks, month)
            )
        }
        calendarPreferencesManager.saveCurrentMonth(month)
    }

    fun onDayClick(date: SimpleDate) {
        val selected = if (_uiState.value.selectedDay == date) null else date
        _uiState.update { it.copy(selectedDay = selected) }
        calendarPreferencesManager.saveSelectedDay(selected)
    }

    fun onTaskToggle(taskId: Int) {
        viewModelScope.launch {
            tasksRepository.toggleTask(taskId)
        }
    }

    fun onNavItemSelected(item: BottomNavItem) {
        _uiState.update { it.copy(selectedNavItem = item) }
        calendarPreferencesManager.saveSelectedNavItem(item)
    }

    private fun updateTasksState(tasks: List<Task>) {
        _uiState.update { currentState ->
            currentState.copy(
                tasks = tasks,
                dotsOnDays = calculateDots(tasks, currentState.currentMonth)
            )
        }
    }

    private fun calculateDots(tasks: List<Task>, monthYear: MonthYear): Set<Int> {
        return tasks.mapNotNull { task ->
            task.dueDate?.takeIf { due ->
                due.month == monthYear.month && due.year == monthYear.year
            }?.day
        }.toSet()
    }
}
