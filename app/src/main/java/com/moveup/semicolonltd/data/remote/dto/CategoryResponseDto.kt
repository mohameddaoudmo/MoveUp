package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CategoryResponseDto(
    val status: Int,
    val message: String,
    val data: CategoryDataWrapperDto,
    val pagination: PaginationDto
)

data class CategoryDataWrapperDto(
    val data: List<CategoryDto>
)


