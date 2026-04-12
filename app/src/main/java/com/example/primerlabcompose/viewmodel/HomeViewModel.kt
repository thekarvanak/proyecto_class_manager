package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.model.Priority
import com.example.primerlabcompose.data.model.Task
import com.example.primerlabcompose.data.repository.TasksRepository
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
    val tasks: List<Task> = emptyList(),
    val todaySchedule: List<ScheduleCard> = emptyList(),
    val pendingCount: Int = 0,
    val completedCount: Int = 0
)

class HomeViewModel(
    private val tasksRepository: TasksRepository,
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

        viewModelScope.launch {
            tasksRepository.ensureSeedData()
            tasksRepository.observeTasks().collect { tasks ->
                _uiState.update {
                    it.copy(
                        tasks = tasks,
                        pendingCount = tasks.count { t -> !t.isDone },
                        completedCount = tasks.count { t -> t.isDone }
                    )
                }
            }
        }
    }

    fun onTaskToggle(taskId: Int) {
        viewModelScope.launch { tasksRepository.toggleTask(taskId) }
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
