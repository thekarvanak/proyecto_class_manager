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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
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

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        if (taskDao.getTaskCount() > 0) return@withContext

        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)

        val seedTasks = listOf(
            TaskEntity(
                1,
                "Finalizar proyecto apps",
                Priority.HIGH.name,
                "2h restantes",
                false,
                "Product Design",
                "10:00 AM - 12:00 PM",
                8,
                month,
                year,
                "Asegúrate de que la paleta de colores del prototipo coincida con las directrices de marca del cliente. La presentación debe estar en formato PDF.",
                "IN PROGRESS",
                false
            ),
            TaskEntity(
                2,
                "Aguartame las pinches clases",
                Priority.MEDIUM.name,
                "semestre",
                false,
                "Education",
                "08:00 AM - 05:00 PM",
                12,
                month,
                year,
                "Asiste a todas las clases del semestre.",
                "IN PROGRESS",
                false
            ),
            TaskEntity(
                3,
                "No engordar",
                Priority.LOW.name,
                "",
                false,
                "Health",
                "Diariamente",
                20,
                month,
                year,
                "Objetivo: mantener el peso. Consultar con un nutricionista.",
                "IN PROGRESS",
                false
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

    suspend fun toggleTask(taskId: Int) = withContext(Dispatchers.IO) {
        taskDao.toggleTask(taskId)
    }

    suspend fun markTaskCompleted(taskId: Int) = withContext(Dispatchers.IO) {
        taskDao.markTaskCompleted(taskId)
    }

    suspend fun toggleSubTask(subTaskId: Int) = withContext(Dispatchers.IO) {
        taskDao.toggleSubTask(subTaskId)
    }

    suspend fun addSubTask(taskId: Int, title: String) = withContext(Dispatchers.IO) {
        val nextId = taskDao.getMaxSubTaskId() + 1
        taskDao.insertSubTask(
            SubTaskEntity(nextId, taskId, title, false)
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

