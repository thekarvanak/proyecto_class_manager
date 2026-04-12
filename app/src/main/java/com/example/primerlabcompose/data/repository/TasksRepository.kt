package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.local.dao.TaskDao
import com.example.primerlabcompose.data.local.entity.SubTaskEntity
import com.example.primerlabcompose.data.local.entity.TaskEntity
import com.example.primerlabcompose.data.local.relation.TaskWithSubTasks
import com.example.primerlabcompose.data.model.Priority
import com.example.primerlabcompose.data.model.SimpleDate
import com.example.primerlabcompose.data.model.SubTask
import com.example.primerlabcompose.data.model.Task
import com.example.primerlabcompose.data.model.TaskDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

/**
 * Repositorio que expone tareas persistidas en Room como modelos de dominio.
 */
class TasksRepository(
    private val taskDao: TaskDao
) {

    fun observeTasks(): Flow<List<Task>> =
        taskDao.observeTasks().map { entities -> entities.map(TaskEntity::toDomainTask) }

    fun observeTaskDetail(taskId: Int): Flow<TaskDetail?> =
        taskDao.observeTaskWithSubTasks(taskId).map { relation -> relation?.toDomainTaskDetail() }

    suspend fun ensureSeedData() {
        if (taskDao.getTaskCount() > 0) return

        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)

        val seedTasks = listOf(
            TaskEntity(
                id = 1,
                title = "Finalizar proyecto apps",
                priority = Priority.HIGH.name,
                subtitle = "2h restantes",
                isDone = false,
                category = "Product Design",
                schedule = "10:00 AM - 12:00 PM",
                dueDay = 8,
                dueMonth = month,
                dueYear = year,
                notes = "Asegúrate de que la paleta de colores del prototipo coincida con las directrices de marca del cliente. La presentación debe estar en formato PDF.",
                status = "IN PROGRESS",
                isCompleted = false
            ),
            TaskEntity(
                id = 2,
                title = "Aguartame las pinches clases",
                priority = Priority.MEDIUM.name,
                subtitle = "semestre",
                isDone = false,
                category = "Education",
                schedule = "08:00 AM - 05:00 PM",
                dueDay = 12,
                dueMonth = month,
                dueYear = year,
                notes = "Asiste a todas las clases del semestre.",
                status = "IN PROGRESS",
                isCompleted = false
            ),
            TaskEntity(
                id = 3,
                title = "No engordar",
                priority = Priority.LOW.name,
                subtitle = "",
                isDone = false,
                category = "Health",
                schedule = "Diariamente",
                dueDay = 20,
                dueMonth = month,
                dueYear = year,
                notes = "Objetivo: mantener el peso. Consultar con un nutricionista.",
                status = "IN PROGRESS",
                isCompleted = false
            )
        )

        val seedSubTasks = listOf(
            SubTaskEntity(1, 1, "Escribir resumen ejecutivo", true),
            SubTaskEntity(2, 1, "Recopilar datos de investigación de mercado", true),
            SubTaskEntity(3, 1, "Revisar presupuesto con el equipo de finanzas", false),
            SubTaskEntity(4, 1, "Corrección final y formato", false),
            SubTaskEntity(5, 3, "Hacer ejercicio 3 veces por semana", false),
            SubTaskEntity(6, 3, "Mantener una dieta equilibrada", false)
        )

        taskDao.insertTasks(seedTasks)
        taskDao.insertSubTasks(seedSubTasks)
    }

    suspend fun toggleTask(taskId: Int) {
        taskDao.toggleTask(taskId)
    }

    suspend fun markTaskCompleted(taskId: Int) {
        taskDao.markTaskCompleted(taskId)
    }

    suspend fun toggleSubTask(subTaskId: Int) {
        taskDao.toggleSubTask(subTaskId)
    }

    suspend fun addSubTask(taskId: Int, title: String) {
        val nextId = taskDao.getMaxSubTaskId() + 1
        taskDao.insertSubTask(
            SubTaskEntity(
                id = nextId,
                taskId = taskId,
                title = title,
                isDone = false
            )
        )
    }
}

private fun TaskEntity.toDomainTask(): Task = Task(
    id = id,
    title = title,
    priority = Priority.valueOf(priority),
    subtitle = subtitle,
    isDone = isDone,
    dueDate = SimpleDate(dueDay, dueMonth, dueYear)
)

private fun TaskWithSubTasks.toDomainTaskDetail(): TaskDetail = TaskDetail(
    id = task.id,
    title = task.title,
    priority = Priority.valueOf(task.priority),
    status = task.status,
    category = task.category,
    schedule = task.schedule,
    dueDate = formatDueDate(task.dueDay, task.dueMonth, task.dueYear),
    subTasks = subTasks.map { subTask ->
        SubTask(
            id = subTask.id,
            title = subTask.title,
            isDone = subTask.isDone
        )
    },
    notes = task.notes,
    isCompleted = task.isCompleted
)

private fun formatDueDate(day: Int, month: Int, year: Int): String {
    val months = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )
    return "$day ${months[month]} $year"
}

