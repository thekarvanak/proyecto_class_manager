package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.CalendarResponse
import com.example.primerlabcompose.data.remote.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService
) {
    /**
     * month es 0-indexado (enero = 0).
     */
    suspend fun getCalendar(year: Int, month: Int): NetworkResult<CalendarResponse> =
        safeApiCall { api.getCalendar(year = year, month = month) }
}

