package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.model.TaskDraft
import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.model.CreateTaskRequest
import com.example.primerlabcompose.data.remote.model.Task as RemoteTask
import com.example.primerlabcompose.data.repository.TasksRemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class ScheduleCard(
    val id: Int,
    val label: String,       // "NOW" / "UPCOMING"
    val title: String,
    val timeRange: String,
    val location: String
)

data class HomeUiState(
    val userName: String = "",
    val todayLabel: String = "",
    val tasks: List<RemoteTask> = emptyList(),
    val todaySchedule: List<ScheduleCard> = emptyList(),
    val pendingCount: Int = 0,
    val completedCount: Int = 0,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val taskCreated: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tasksRepository: TasksRemoteRepository,
    private val authPreferencesManager: AuthPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val cal = Calendar.getInstance()
        val dayNames = listOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")
        val monthNames = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun",
            "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
        val dayName = dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
            .replaceFirstChar { it.uppercaseChar() }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = monthNames[cal.get(Calendar.MONTH)]
        val todayLabel = "$dayName, $month $day"

        // Obtiene solo el primer nombre del usuario
        val fullName = authPreferencesManager.getUserName()
        val displayName = fullName.trim().ifBlank { "Usuario" }

        _uiState.update {
            it.copy(
                userName = displayName,
                todayLabel = todayLabel,
                todaySchedule = buildSampleSchedule()
            )
        }

        refreshPendingTasks()
    }

    fun onTaskToggle(taskId: String) {
        viewModelScope.launch {
            when (tasksRepository.toggleTask(taskId)) {
                is NetworkResult.Success -> refreshPendingTasks()
                is NetworkResult.Error -> _uiState.update { it.copy(errorMessage = "No se pudo actualizar la tarea") }
            }
        }
    }

    fun createTask(draft: TaskDraft) {
        val title = draft.title.trim()
        val day = draft.day.trim().toIntOrNull()
        val monthInput = draft.month.trim().toIntOrNull()
        val year = draft.year.trim().toIntOrNull()
        val month = monthInput?.takeIf { it in 1..12 }?.minus(1)

        if (title.isBlank() || day == null || day !in 1..31 || month == null || year == null || year < 1900) {
            _uiState.update { it.copy(errorMessage = "Completa el título y una fecha válida") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, taskCreated = false) }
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

            when (val result = tasksRepository.createTask(request)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, taskCreated = true) }
                    refreshPendingTasks()
                }

                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onTaskCreationHandled() {
        _uiState.update { it.copy(taskCreated = false) }
    }

    private fun refreshPendingTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = tasksRepository.getTasks(status = "IN_PROGRESS")) {
                is NetworkResult.Success -> {
                    val pendingTasks = result.data.filter { !it.isDone }
                    _uiState.update {
                        it.copy(
                            tasks = pendingTasks,
                            pendingCount = pendingTasks.size,
                            completedCount = 0,
                            isLoading = false
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            tasks = emptyList(),
                            pendingCount = 0,
                            completedCount = 0,
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    private fun buildSampleSchedule(): List<ScheduleCard> {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return listOf(
            ScheduleCard(
                id = 1,
                label = if (hour in 10..10) "AHORA" else "PRÓXIMO",
                title = "Product Sync",
                timeRange = "10:00 AM - 11:00 AM",
                location = "Zoom Meeting ID: 822 109..."
            ),
            ScheduleCard(
                id = 2,
                label = "PRÓXIMO",
                title = "Almuerzo con equipo",
                timeRange = "12:30 PM - 1:30 PM",
                location = "The Coffee House"
            )
        )
    }
}
