package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Pagination
import com.google.gson.annotations.SerializedName

// Response for /playground/nearest endpoint
data class PlaygroundListResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: List<PlaygroundDto>
)

// Response for /playground endpoint (paginated)
data class PaginatedPlaygroundResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: PaginatedPlaygroundDataDto,
    @SerializedName("pagination")
    val pagination: PaginationDto?
)

data class PaginatedPlaygroundDataDto(
    @SerializedName("data")
    val data: List<PlaygroundDto>
)
