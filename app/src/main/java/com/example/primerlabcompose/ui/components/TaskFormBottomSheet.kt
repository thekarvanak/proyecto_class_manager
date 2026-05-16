package com.example.primerlabcompose.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.primerlabcompose.data.model.TaskDraft
import com.example.primerlabcompose.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormBottomSheet(
    initialDraft: TaskDraft = TaskDraft(),
    initialDay: String = "",
    initialMonth: String = "",
    initialYear: String = "",
    titleText: String = "Agregar Task",
    subtitleText: String = "Completa los datos y guarda la tarea en la API.",
    submitButtonText: String = "Guardar",
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (TaskDraft) -> Unit
) {
    val resolvedDay = if (initialDay.isNotBlank()) initialDay else initialDraft.day
    val resolvedMonth = if (initialMonth.isNotBlank()) initialMonth else initialDraft.month
    val resolvedYear = if (initialYear.isNotBlank()) initialYear else initialDraft.year

    var title by rememberSaveable(initialDraft.title) { mutableStateOf(initialDraft.title) }
    var subtitle by rememberSaveable(initialDraft.subtitle) { mutableStateOf(initialDraft.subtitle) }
    var notes by rememberSaveable(initialDraft.notes) { mutableStateOf(initialDraft.notes) }
    var day by rememberSaveable(resolvedDay) { mutableStateOf(resolvedDay) }
    var month by rememberSaveable(resolvedMonth) { mutableStateOf(resolvedMonth) }
    var year by rememberSaveable(resolvedYear) { mutableStateOf(resolvedYear) }
    var scheduleText by rememberSaveable(initialDraft.scheduleText) { mutableStateOf(initialDraft.scheduleText) }
    var categoryId by rememberSaveable(initialDraft.categoryId) { mutableStateOf(initialDraft.categoryId) }
    var priority by rememberSaveable(initialDraft.priority) { mutableStateOf(initialDraft.priority) }
    var status by rememberSaveable(initialDraft.status) { mutableStateOf(initialDraft.status) }

    var priorityExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val canSubmit = title.isNotBlank() && day.isNotBlank() && month.isNotBlank() && year.isNotBlank() && !isSubmitting

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextDark
                    )
                    Text(
                        text = subtitleText,
                        fontSize = 13.sp,
                        color = AppColors.SlateGray
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre") },
                singleLine = true
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFB91C1C),
                    fontSize = 12.sp
                )
            }
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Descripción corta") }
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notas / descripción") },
                minLines = 3
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Día") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Mes") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Año") },
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = scheduleText,
                onValueChange = { scheduleText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Horario (opcional)") },
                singleLine = true
            )
            OutlinedTextField(
                value = categoryId,
                onValueChange = { categoryId = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Category ID (opcional)") },
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = priorityExpanded,
                onExpandedChange = { priorityExpanded = !priorityExpanded }
            ) {
                OutlinedTextField(
                    value = priority,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Prioridad") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    listOf("HIGH", "MEDIUM", "LOW").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                priority = option
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = !statusExpanded }
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Estado") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    listOf("IN_PROGRESS", "COMPLETED", "CANCELLED").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                status = option
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val draft = TaskDraft(
                            title = title,
                            subtitle = subtitle,
                            notes = notes,
                            day = day,
                            month = month,
                            year = year,
                            priority = priority,
                            status = status,
                            scheduleText = scheduleText,
                            categoryId = categoryId
                        )
                        Log.d("TaskDebug", "UI draft=$draft")
                        onSubmit(draft)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Indigo600)
                ) {
                    Text(if (isSubmitting) "Guardando..." else submitButtonText)
                }
            }
        }
    }
}





