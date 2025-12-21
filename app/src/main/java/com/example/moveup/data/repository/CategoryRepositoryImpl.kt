package com.example.moveup.data.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.api.ApiService
import com.example.moveup.domain.model.Category
import com.example.moveup.domain.repository.CategoryRepository
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val api: ApiService
) : CategoryRepository {

    override suspend fun getCategories(): Resource<List<Category>> {
        return try {
            val response = api.getCategories()
            if (response.status == 200) {
                Resource.Success(
                    response.data.data.map { dto ->
                        Category(
                            id = dto.id,
                            name = dto.name
                        )
                    }
                )
            } else {
                Resource.Error(response.message)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
        }
    }
}
