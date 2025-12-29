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
                    response.data.data
                        // .filter { it.status } // Removed filter to show all
                        .map { dto ->
                            // Find first image in media list
                            val imageUrl = dto.media.firstOrNull { it.type == "image" }?.url 
                                        ?: dto.media.firstOrNull()?.url 
                                        ?: ""
                            Category(
                                id = dto.id,
                                name = dto.name,
                                image = imageUrl,
                                status = dto.status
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
