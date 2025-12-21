package com.example.moveup.domain.repository

import com.example.moveup.domain.model.Category
import com.example.moveup.core.util.Resource

interface CategoryRepository {
    suspend fun getCategories(): Resource<List<Category>>
}
