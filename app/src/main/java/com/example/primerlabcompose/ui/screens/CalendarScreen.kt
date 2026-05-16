package com.example.primerlabcompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.primerlabcompose.data.model.BottomNavItem
import com.example.primerlabcompose.data.model.TaskDraft
import com.example.primerlabcompose.data.remote.model.Task as RemoteTask
import com.example.primerlabcompose.data.model.CalendarView
import com.example.primerlabcompose.ui.components.BottomNavigationBar
import com.example.primerlabcompose.ui.components.MonthGrid
import com.example.primerlabcompose.ui.components.TaskFormBottomSheet
import com.example.primerlabcompose.ui.navigation.Screen
import com.example.primerlabcompose.ui.theme.AppColors
import com.example.primerlabcompose.viewmodel.CalendarViewModel

// ── Pantalla principal del Calendario ─────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedDay = uiState.selectedDay
    var showAddTaskSheet by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteTaskTitle by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.taskCreated) {
        if (uiState.taskCreated) {
            showAddTaskSheet = false
            viewModel.onTaskCreationHandled()
        }
    }

    LaunchedEffect(uiState.taskUpdated) {
        if (uiState.taskUpdated) {
            showAddTaskSheet = false
            editingTaskId = null
            viewModel.onTaskUpdatedHandled()
        }
    }

    LaunchedEffect(uiState.taskDeleted) {
        if (uiState.taskDeleted) {
            deleteTaskId = null
            deleteTaskTitle = ""
            viewModel.onTaskDeletedHandled()
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = uiState.selectedNavItem,
                onItemSelected = { item ->
                    viewModel.onNavItemSelected(item)
                    when (item) {
                        BottomNavItem.HOME -> {
                            navController.navigate(Screen.Home.route)
                        }
                        BottomNavItem.STATS -> {
                            navController.navigate(Screen.Profile.route)
                        }
                        BottomNavItem.SETTINGS -> {
                            navController.navigate(Screen.AboutUs.route)
                        }
                        else -> Unit
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = AppColors.Indigo600,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${uiState.currentMonth.monthName()} ${uiState.currentMonth.year}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextDark
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = AppColors.TextDark,
                            modifier = Modifier.size(24.dp).clickable { }
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.LightBg)
                            .padding(4.dp)
                    ) {
                        Row(Modifier.fillMaxWidth()) {
                            CalendarView.entries.forEach { view ->
                                val isSelected = view == uiState.selectedView
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isSelected) Color.White else Color.Transparent)
                                        .clickable { viewModel.onViewSelected(view) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = view.name,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) AppColors.Indigo600 else AppColors.SlateGray
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Mes anterior",
                            tint = AppColors.TextDark,
                            modifier = Modifier.size(28.dp).clickable { viewModel.onPreviousMonth() }
                        )
                        Text(
                            text = uiState.currentMonth.monthName(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextDark
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Mes siguiente",
                            tint = AppColors.TextDark,
                            modifier = Modifier.size(28.dp).clickable { viewModel.onNextMonth() }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val dayLabels = listOf("DOM", "LUN", "MAR", "MIE", "JUE", "VIE", "SAB")
                    Row(Modifier.fillMaxWidth()) {
                        dayLabels.forEach { label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (label == "DOM" || label == "SAB") AppColors.Indigo600 else AppColors.SlateGray,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    MonthGrid(
                        monthYear = uiState.currentMonth,
                        selectedDay = uiState.selectedDay,
                        dotsOnDays = uiState.dotsOnDays,
                        onDayClick = viewModel::onDayClick
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = if (selectedDay != null) {
                            "Tareas del ${selectedDay.day}/${selectedDay.month + 1}/${selectedDay.year}"
                        } else {
                            "Mis tareas"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextDark
                    )
                    Spacer(Modifier.height(12.dp))
                }

                if (uiState.errorMessage != null && uiState.tasks.isEmpty()) {
                    item {
                        EmptyStateCard(message = uiState.errorMessage!!)
                    }
                } else {
                    if (uiState.errorMessage != null) {
                        item {
                            ErrorBanner(message = uiState.errorMessage!!)
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    items(uiState.tasks, key = { it.id }) { task ->
                        RemoteTaskCard(
                            task = task,
                            onToggle = { viewModel.onTaskToggle(task.id) },
                            onEdit = {
                                editingTaskId = task.id
                                showAddTaskSheet = true
                            },
                            onDelete = {
                                deleteTaskId = task.id
                                deleteTaskTitle = task.title
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppColors.Indigo600)
                }
            }

            FloatingActionButton(
                onClick = { showAddTaskSheet = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = AppColors.Indigo600,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir tarea")
            }
        }
    }

    if (showAddTaskSheet) {
        val taskToEdit = uiState.tasks.firstOrNull { it.id == editingTaskId }
        val isEditMode = taskToEdit != null
        TaskFormBottomSheet(
            initialDraft = taskToEdit?.toDraft() ?: TaskDraft(),
            initialDay = if (isEditMode) "" else uiState.selectedDay?.day?.toString().orEmpty(),
            initialMonth = if (isEditMode) "" else uiState.selectedDay?.month?.plus(1)?.toString().orEmpty(),
            initialYear = if (isEditMode) "" else uiState.selectedDay?.year?.toString().orEmpty(),
            titleText = if (isEditMode) "Editar tarea" else "Agregar Task",
            subtitleText = if (isEditMode) "Actualiza la tarea y sincroniza con la API." else "Completa los datos y guarda la tarea en la API.",
            submitButtonText = if (isEditMode) "Actualizar" else "Guardar",
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.errorMessage,
            onDismiss = {
                showAddTaskSheet = false
                editingTaskId = null
            },
            onSubmit = { draft ->
                val taskId = editingTaskId
                if (taskId == null) {
                    viewModel.createTask(draft)
                } else {
                    viewModel.updateTask(taskId, draft)
                }
            }
        )
    }

    if (deleteTaskId != null) {
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) deleteTaskId = null },
            title = { Text("Eliminar tarea") },
            text = { Text("¿Seguro que deseas eliminar '${deleteTaskTitle}'? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isDeleting,
                    onClick = { deleteTaskId?.let(viewModel::deleteTask) }
                ) {
                    Text(if (uiState.isDeleting) "Eliminando..." else "Eliminar", color = Color(0xFFB91C1C))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isDeleting,
                    onClick = {
                        deleteTaskId = null
                        deleteTaskTitle = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = null,
            tint = AppColors.SlateGray,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = message,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextDark,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Selecciona otro día o crea una nueva tarea.",
            fontSize = 13.sp,
            color = AppColors.SlateGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFEE2E2)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            fontSize = 13.sp,
            color = Color(0xFFB91C1C),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RemoteTaskCard(
    task: RemoteTask,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priority = task.priority.uppercase()
    val priorityBg = when (priority) {
        "HIGH" -> AppColors.Indigo100
        "MEDIUM" -> Color(0xFFE0F2FE)
        else -> Color(0xFFE2E8F0)
    }
    val priorityFg = when (priority) {
        "HIGH" -> AppColors.PriorityHigh
        "MEDIUM" -> AppColors.PriorityMed
        else -> Color(0xFF334155)
    }
    val statusBg = if (task.isDone) AppColors.GreenDone else Color(0xFFFEF3C7)
    val statusFg = if (task.isDone) AppColors.GreenText else Color(0xFF92400E)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (task.isDone) AppColors.GreenDone else Color.White)
            .border(1.dp, if (task.isDone) AppColors.GreenCheck.copy(alpha = 0.35f) else Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (task.isDone) AppColors.GreenCheck else Color.White)
                .border(
                    width = if (task.isDone) 0.dp else 2.dp,
                    color = if (task.isDone) Color.Transparent else Color(0xFFCBD5E1),
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            if (task.isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (task.isDone) AppColors.GreenText else AppColors.TextDark
            )
            if (!task.subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = task.subtitle.orEmpty(),
                    fontSize = 12.sp,
                    color = AppColors.SlateGray
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusChip(text = if (task.isDone) "COMPLETADA" else task.status.replace('_', ' '), background = statusBg, foreground = statusFg)
                PriorityChip(text = priority, background = priorityBg, foreground = priorityFg)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Vence: ${task.dueDay}/${task.dueMonth + 1}/${task.dueYear}",
                fontSize = 12.sp,
                color = AppColors.SlateGray
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onEdit, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AppColors.Indigo600, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Editar", color = AppColors.Indigo600)
                }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFB91C1C), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Eliminar", color = Color(0xFFB91C1C))
                }
            }
        }
    }
}

private fun RemoteTask.toDraft(): TaskDraft = TaskDraft(
    title = title,
    subtitle = subtitle.orEmpty(),
    notes = notes.orEmpty(),
    day = dueDay.toString(),
    month = (dueMonth + 1).toString(),
    year = dueYear.toString(),
    priority = priority.uppercase(),
    status = status.uppercase(),
    scheduleText = scheduleText.orEmpty(),
    categoryId = categoryId.orEmpty()
)

@Composable
private fun StatusChip(text: String, background: Color, foreground: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = foreground)
    }
}

@Composable
private fun PriorityChip(text: String, background: Color, foreground: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = foreground)
    }
}

