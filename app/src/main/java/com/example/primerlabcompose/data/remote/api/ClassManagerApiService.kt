package com.example.primerlabcompose.data.remote.api

import com.example.primerlabcompose.data.remote.model.AuthResponse
import com.example.primerlabcompose.data.remote.model.CalendarResponse
import com.example.primerlabcompose.data.remote.model.Category
import com.example.primerlabcompose.data.remote.model.CreateCategoryRequest
import com.example.primerlabcompose.data.remote.model.CreateSubtaskRequest
import com.example.primerlabcompose.data.remote.model.CreateTaskRequest
import com.example.primerlabcompose.data.remote.model.ForgotPasswordRequest
import com.example.primerlabcompose.data.remote.model.HealthResponse
import com.example.primerlabcompose.data.remote.model.LoginRequest
import com.example.primerlabcompose.data.remote.model.RegisterRequest
import com.example.primerlabcompose.data.remote.model.StatsSummary
import com.example.primerlabcompose.data.remote.model.Subtask
import com.example.primerlabcompose.data.remote.model.Task
import com.example.primerlabcompose.data.remote.model.TaskDetail
import com.example.primerlabcompose.data.remote.model.UpdateCategoryRequest
import com.example.primerlabcompose.data.remote.model.UpdateSubtaskRequest
import com.example.primerlabcompose.data.remote.model.UpdateTaskRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ClassManagerApiService {

    @GET("health")
    suspend fun healthCheck(): Response<HealthResponse>

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<Unit>

    // Tasks
    @GET("api/tasks")
    suspend fun getTasks(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null,
        @Query("day") day: Int? = null,
        @Query("priority") priority: String? = null,
        @Query("status") status: String? = null
    ): Response<List<Task>>

    @POST("api/tasks")
    suspend fun createTask(@Body body: CreateTaskRequest): Response<Task>

    @GET("api/tasks/{id}")
    suspend fun getTaskDetail(@Path("id") id: String): Response<TaskDetail>

    @PATCH("api/tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body body: UpdateTaskRequest): Response<Task>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Unit>

    @PATCH("api/tasks/{id}/toggle")
    suspend fun toggleTask(@Path("id") id: String): Response<Task>

    // Subtasks
    @POST("api/tasks/{id}/subtasks")
    suspend fun createSubtask(@Path("id") taskId: String, @Body body: CreateSubtaskRequest): Response<Subtask>

    @PATCH("api/subtasks/{id}")
    suspend fun updateSubtask(@Path("id") id: String, @Body body: UpdateSubtaskRequest): Response<Subtask>

    @DELETE("api/subtasks/{id}")
    suspend fun deleteSubtask(@Path("id") id: String): Response<Unit>

    @PATCH("api/subtasks/{id}/toggle")
    suspend fun toggleSubtask(@Path("id") id: String): Response<Subtask>

    // Categories
    @GET("api/categories")
    suspend fun getCategories(): Response<List<Category>>

    @POST("api/categories")
    suspend fun createCategory(@Body body: CreateCategoryRequest): Response<Category>

    @PATCH("api/categories/{id}")
    suspend fun updateCategory(@Path("id") id: String, @Body body: UpdateCategoryRequest): Response<Category>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): Response<Unit>

    // Calendar
    @GET("api/calendar/{year}/{month}")
    suspend fun getCalendar(@Path("year") year: Int, @Path("month") month: Int): Response<CalendarResponse>

    // Stats
    @GET("api/stats/summary")
    suspend fun getStatsSummary(): Response<StatsSummary>
}

