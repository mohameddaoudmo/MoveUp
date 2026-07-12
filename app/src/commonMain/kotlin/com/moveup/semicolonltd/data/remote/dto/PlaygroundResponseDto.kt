package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Pagination
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

// Response for /playground/nearest endpoint
@Serializable
data class PlaygroundListResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: List<PlaygroundDto>
)

// Response for /playground endpoint (paginated)
@Serializable
data class PaginatedPlaygroundResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: PaginatedPlaygroundDataDto,
    @SerialName("pagination")
    val pagination: PaginationDto? = null
)

@Serializable
data class PaginatedPlaygroundDataDto(
    @SerialName("data")
    val data: List<PlaygroundDto>
)
