package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class CategoryResponseDto(
    val status: Int,
    val message: String,
    val data: CategoryDataWrapperDto,
    val pagination: PaginationDto
)

@Serializable
data class CategoryDataWrapperDto(
    val data: List<CategoryDto>
)


