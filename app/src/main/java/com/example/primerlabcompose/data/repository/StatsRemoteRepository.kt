package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.StatsSummary
import com.example.primerlabcompose.data.remote.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService
) {
    suspend fun getSummary(): NetworkResult<StatsSummary> = safeApiCall { api.getStatsSummary() }
}

