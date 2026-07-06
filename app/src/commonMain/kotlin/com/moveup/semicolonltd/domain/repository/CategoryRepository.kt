package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.domain.model.Category
import com.moveup.semicolonltd.core.util.Resource

interface CategoryRepository {
    suspend fun getCategories(): Resource<List<Category>>
}
