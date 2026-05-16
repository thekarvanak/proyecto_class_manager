package com.example.primerlabcompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.primerlabcompose.data.model.BottomNavItem
import com.example.primerlabcompose.data.remote.model.Task as RemoteTask
import com.example.primerlabcompose.ui.components.BottomNavigationBar
import com.example.primerlabcompose.ui.components.TaskFormBottomSheet
import com.example.primerlabcompose.ui.navigation.Screen
import com.example.primerlabcompose.ui.theme.AppColors
import com.example.primerlabcompose.viewmodel.HomeViewModel
import com.example.primerlabcompose.viewmodel.ScheduleCard

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddTaskSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.taskCreated) {
        if (uiState.taskCreated) {
            showAddTaskSheet = false
            viewModel.onTaskCreationHandled()
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = BottomNavItem.HOME,
                onItemSelected = { item ->
                    when (item) {
                        BottomNavItem.CALENDAR -> navController.navigate(Screen.Calendar.route)
                        BottomNavItem.STATS    -> navController.navigate(Screen.Profile.route)
                        BottomNavItem.SETTINGS -> navController.navigate(Screen.AboutUs.route)
                        else -> Unit
                    }
                }
            )
        },
        containerColor = Color(0xFFF1F5F9)
    ) { paddingValues ->

        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {

                // ── Header ────────────────────────────────────────────────────
                item {
                    Spacer(Modifier.height(28.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Hola, ${uiState.userName}!",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextDark
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = AppColors.SlateGray,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = uiState.todayLabel,
                                    fontSize = 14.sp,
                                    color = AppColors.SlateGray
                                )
                            }
                        }
                        // Botón notificaciones
                        Box(
                            modifier = Modifier
                                .shadow(4.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .clickable { }
                                .padding(10.dp)
                        ) {
                            Box {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Notificaciones",
                                    tint = AppColors.TextDark,
                                    modifier = Modifier.size(24.dp)
                                )
                                // Punto rojo
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }

                // ── Today's Schedule ──────────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Horario de hoy",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextDark
                        )
                        Text(
                            "Ver todo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.Indigo600,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.Calendar.route)
                            }
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // ── Schedule cards (horizontal scroll) ────────────────────────
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(uiState.todaySchedule) { card ->
                            ScheduleCardItem(card = card, isActive = card.label == "AHORA")
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }

                // ── My Tasks header ───────────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Mis tareas",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextDark
                        )
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Filtrar",
                            tint = AppColors.SlateGray,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable { }
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // ── Task list ─────────────────────────────────────────────────
                if (uiState.errorMessage != null && uiState.tasks.isEmpty()) {
                    item {
                        Text(
                            text = uiState.errorMessage!!,
                            color = Color(0xFFB91C1C),
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        )
                    }
                }
                items(uiState.tasks, key = { it.id }) { task ->
                    HomeTaskItem(
                        task = task,
                        onToggle = { viewModel.onTaskToggle(task.id) },
                        onTap = {
                            task.id.toIntOrNull()?.let { navController.navigate(Screen.TaskDetails.createRoute(it)) }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }

                item { Spacer(Modifier.height(20.dp)) }
            }

            // ── FAB ───────────────────────────────────────────────────────────
            FloatingActionButton(
                onClick = { showAddTaskSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 16.dp),
                containerColor = AppColors.Indigo600,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva tarea")
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AppColors.Indigo600
                )
            }
        }
    }

    if (showAddTaskSheet) {
        TaskFormBottomSheet(
            initialDay = "",
            initialMonth = "",
            initialYear = "",
            titleText = "Agregar tarea",
            subtitleText = "Crea una tarea pendiente y sincroniza con la API.",
            submitButtonText = "Guardar",
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.errorMessage,
            onDismiss = { showAddTaskSheet = false },
            onSubmit = { draft ->
                viewModel.createTask(draft.copy(status = "IN_PROGRESS"))
            }
        )
    }
}

// ── Tarjeta de evento del horario ─────────────────────────────────────────────

@Composable
private fun ScheduleCardItem(card: ScheduleCard, isActive: Boolean) {
    val cardWidth = 260.dp
    Box(
        modifier = Modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isActive)
                    Brush.linearGradient(listOf(Color(0xFF3730A3), AppColors.Indigo600))
                else
                    Brush.linearGradient(listOf(Color(0xFFF8F9FC), Color(0xFFF1F5F9)))
            )
            .padding(20.dp)
    ) {
        Column {
            // Badge NOW / UPCOMING
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isActive) Color.White.copy(alpha = 0.2f)
                        else Color(0xFFE2E8F0)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    card.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) Color.White else AppColors.SlateGray,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                card.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) Color.White else AppColors.TextDark
            )
            Spacer(Modifier.height(4.dp))
            Text(
                card.timeRange,
                fontSize = 13.sp,
                color = if (isActive) Color.White.copy(alpha = 0.85f) else AppColors.SlateGray
            )

            Spacer(Modifier.height(14.dp))

            // Location / link row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isActive) Color.White.copy(alpha = 0.15f)
                        else Color(0xFFE2E8F0)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    if (card.location.startsWith("Zoom")) Icons.Default.VideoCall else Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isActive) Color.White.copy(alpha = 0.9f) else AppColors.SlateGray,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    card.location,
                    fontSize = 12.sp,
                    color = if (isActive) Color.White.copy(alpha = 0.9f) else AppColors.SlateGray
                )
            }
        }
    }
}

// ── Item de tarea en el Home ──────────────────────────────────────────────────

@Composable
private fun HomeTaskItem(
    task: RemoteTask,
    onToggle: () -> Unit,
    onTap: () -> Unit
) {
    val bgColor     = if (task.isDone) AppColors.GreenDone else Color.White
    val borderColor = if (task.isDone) AppColors.GreenCheck.copy(0.35f) else Color(0xFFE2E8F0)
    val priority = task.priority.uppercase()
    val leftBar     = when {
        task.isDone              -> Color.Transparent
        priority == "HIGH"   -> AppColors.Indigo600
        priority == "MEDIUM" -> Color(0xFF0891B2)
        else                     -> Color(0xFFCBD5E1)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onTap() }
    ) {
        // Barra lateral de prioridad
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(72.dp)
                .background(leftBar, RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (task.isDone) AppColors.GreenCheck else Color.White)
                    .border(
                        2.dp,
                        if (task.isDone) Color.Transparent else Color(0xFFCBD5E1),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (task.isDone) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isDone) AppColors.GreenText else AppColors.TextDark,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.isDone) {
                        PriorityLabel("COMPLETADA", AppColors.GreenDone, AppColors.GreenText)
                    } else {
                        when (priority) {
                            "HIGH" -> PriorityLabel("ALTA PRIORIDAD", AppColors.Indigo100, AppColors.PriorityHigh)
                            "MEDIUM" -> PriorityLabel("MEDIA", Color(0xFFE0F2FE), AppColors.PriorityMed)
                            else -> PriorityLabel("BAJA", Color(0xFFE2E8F0), Color(0xFF334155))
                        }
                        if (!task.subtitle.isNullOrEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, null, tint = AppColors.SlateGray, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(task.subtitle, fontSize = 12.sp, color = AppColors.SlateGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityLabel(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}
