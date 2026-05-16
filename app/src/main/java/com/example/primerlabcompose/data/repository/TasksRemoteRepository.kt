package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.CreateTaskRequest
import com.example.primerlabcompose.data.remote.model.Task
import com.example.primerlabcompose.data.remote.model.TaskDetail
import com.example.primerlabcompose.data.remote.model.UpdateTaskRequest
import com.example.primerlabcompose.data.remote.safeApiCall
import com.example.primerlabcompose.data.remote.safeApiCallUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasksRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService
) {

    suspend fun getTasks(
        month: Int? = null,
        year: Int? = null,
        day: Int? = null,
        priority: String? = null,
        status: String? = null
    ): NetworkResult<List<Task>> = safeApiCall {
        api.getTasks(month = month, year = year, day = day, priority = priority, status = status)
    }

    suspend fun createTask(body: CreateTaskRequest): NetworkResult<Task> =
        safeApiCall { api.createTask(body) }

    suspend fun getTaskDetail(id: String): NetworkResult<TaskDetail> =
        safeApiCall { api.getTaskDetail(id) }

    suspend fun updateTask(id: String, body: UpdateTaskRequest): NetworkResult<Task> =
        safeApiCall { api.updateTask(id, body) }

    suspend fun toggleTask(id: String): NetworkResult<Task> =
        safeApiCall { api.toggleTask(id) }

    suspend fun deleteTask(id: String): NetworkResult<Unit> =
        safeApiCallUnit { api.deleteTask(id) }
}

