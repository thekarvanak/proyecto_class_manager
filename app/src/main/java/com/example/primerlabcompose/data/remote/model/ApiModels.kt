package com.example.primerlabcompose.data.remote.model

/** Prioridad que espera la API. */
enum class Priority { HIGH, MEDIUM, LOW }

enum class TaskStatus { IN_PROGRESS, COMPLETED, CANCELLED }

data class User(
    val id: String,
    val email: String,
    val name: String,
    val lastName: String,
    val createdAt: String
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class Task(
    val id: String,
    val title: String,
    val subtitle: String?,
    val notes: String?,
    val priority: String,
    val status: String,
    val isDone: Boolean,
    val scheduleText: String?,
    val dueDay: Int,
    val dueMonth: Int,
    val dueYear: Int,
    val categoryId: String?,
    val createdAt: String,
    val updatedAt: String
)

data class Subtask(
    val id: String,
    val taskId: String,
    val title: String,
    val isDone: Boolean,
    val position: Int
)

data class TaskDetail(
    val id: String,
    val title: String,
    val subtitle: String?,
    val notes: String?,
    val priority: String,
    val status: String,
    val isDone: Boolean,
    val scheduleText: String?,
    val dueDay: Int,
    val dueMonth: Int,
    val dueYear: Int,
    val categoryId: String?,
    val createdAt: String,
    val updatedAt: String,
    val category: String?,
    val subtasks: List<Subtask>
)

data class Category(
    val id: String,
    val name: String,
    val colorHex: String,
    val createdAt: String
)

data class DayInfo(
    val day: Int,
    val taskCount: Int
)

data class CalendarResponse(
    val year: Int,
    val month: Int,
    val days: List<DayInfo>,
    val dotsOnDays: List<Int>
)

data class PriorityStats(
    val HIGH: Int,
    val MEDIUM: Int,
    val LOW: Int
)

data class CategoryStats(
    val id: String,
    val name: String,
    val total: Int,
    val completed: Int
)

data class StatsSummary(
    val total: Int,
    val completed: Int,
    val pending: Int,
    val completionRate: Double,
    val byPriority: PriorityStats,
    val byCategory: List<CategoryStats>
)

data class HealthResponse(
    val status: String
)

// Requests

data class RegisterRequest(
    val name: String,
    val lastName: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class CreateTaskRequest(
    val title: String,
    val dueDay: Int,
    val dueMonth: Int,
    val dueYear: Int,
    val subtitle: String? = null,
    val notes: String? = null,
    val priority: String? = null,
    val status: String? = null,
    val scheduleText: String? = null,
    val categoryId: String? = null
)

data class UpdateTaskRequest(
    val title: String? = null,
    val subtitle: String? = null,
    val notes: String? = null,
    val priority: String? = null,
    val status: String? = null,
    val isDone: Boolean? = null,
    val scheduleText: String? = null,
    val dueDay: Int? = null,
    val dueMonth: Int? = null,
    val dueYear: Int? = null,
    val categoryId: String? = null
)

data class CreateSubtaskRequest(
    val title: String
)

data class UpdateSubtaskRequest(
    val title: String? = null,
    val isDone: Boolean? = null
)

data class CreateCategoryRequest(
    val name: String,
    val colorHex: String
)

data class UpdateCategoryRequest(
    val name: String? = null,
    val colorHex: String? = null
)

