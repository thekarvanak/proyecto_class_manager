package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.model.TaskDetailsUiState
import com.example.primerlabcompose.data.repository.TasksRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ── ViewModel de Detalle de Tarea ──────────────────────────────────────────────

class TaskDetailsViewModel(
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailsUiState(isLoading = true))
    val uiState: StateFlow<TaskDetailsUiState> = _uiState.asStateFlow()

    private var currentTaskId: Int? = null
    private var observeTaskJob: Job? = null

    /** Carga y observa una tarea real desde Room. */
    fun loadTaskDetails(taskId: Int) {
        if (currentTaskId == taskId && observeTaskJob?.isActive == true) return

        currentTaskId = taskId
        observeTaskJob?.cancel()
        observeTaskJob = viewModelScope.launch {
            tasksRepository.ensureSeedData()
            tasksRepository.observeTaskDetail(taskId).collect { detail ->
                _uiState.update {
                    it.copy(
                        taskDetail = detail,
                        isLoading = false,
                        errorMessage = if (detail == null) "No se encontró la tarea" else null,
                        isCompleted = detail?.isCompleted == true
                    )
                }
            }
        }
    }

    /** Marca la tarea como completada de manera persistente. */
    fun markAsCompleted() {
        val taskId = currentTaskId ?: return
        viewModelScope.launch {
            tasksRepository.markTaskCompleted(taskId)
        }
    }

    /** Alterna el estado de la sub-tarea en Room. */
    fun toggleSubTask(subTaskId: Int) {
        viewModelScope.launch {
            tasksRepository.toggleSubTask(subTaskId)
        }
    }

    /** Agrega una sub-tarea persistida. */
    fun addSubTask(title: String) {
        val taskId = currentTaskId ?: return
        viewModelScope.launch {
            tasksRepository.addSubTask(taskId, title)
        }
    }

    fun getCompletedSubTasksCount(): Int =
        _uiState.value.taskDetail?.subTasks?.count { it.isDone } ?: 0

    fun getTotalSubTasksCount(): Int =
        _uiState.value.taskDetail?.subTasks?.size ?: 0
}
