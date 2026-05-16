package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.CreateSubtaskRequest
import com.example.primerlabcompose.data.remote.model.Subtask
import com.example.primerlabcompose.data.remote.model.UpdateSubtaskRequest
import com.example.primerlabcompose.data.remote.safeApiCall
import com.example.primerlabcompose.data.remote.safeApiCallUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubtasksRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService
) {
    suspend fun createSubtask(taskId: String, title: String): NetworkResult<Subtask> =
        safeApiCall { api.createSubtask(taskId, CreateSubtaskRequest(title)) }

    suspend fun updateSubtask(id: String, body: UpdateSubtaskRequest): NetworkResult<Subtask> =
        safeApiCall { api.updateSubtask(id, body) }

    suspend fun toggleSubtask(id: String): NetworkResult<Subtask> =
        safeApiCall { api.toggleSubtask(id) }

    suspend fun deleteSubtask(id: String): NetworkResult<Unit> =
        safeApiCallUnit { api.deleteSubtask(id) }
}

