package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.Category
import com.example.primerlabcompose.data.remote.model.CreateCategoryRequest
import com.example.primerlabcompose.data.remote.model.UpdateCategoryRequest
import com.example.primerlabcompose.data.remote.safeApiCall
import com.example.primerlabcompose.data.remote.safeApiCallUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoriesRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService
) {
    suspend fun getCategories(): NetworkResult<List<Category>> = safeApiCall { api.getCategories() }

    suspend fun createCategory(name: String, colorHex: String): NetworkResult<Category> =
        safeApiCall { api.createCategory(CreateCategoryRequest(name, colorHex)) }

    suspend fun updateCategory(id: String, body: UpdateCategoryRequest): NetworkResult<Category> =
        safeApiCall { api.updateCategory(id, body) }

    suspend fun deleteCategory(id: String): NetworkResult<Unit> =
        safeApiCallUnit { api.deleteCategory(id) }
}

