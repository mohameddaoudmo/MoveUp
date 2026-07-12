package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PaginationDto(
    @SerialName("total") val total: Int,
    @SerialName("lastPage") val lastPage: Int,
    @SerialName("total_pages") val totalPages: Int,
    @SerialName("perPage") val perPage: Int,
    @SerialName("currentPage") val currentPage: Int,
    @SerialName("next_page_url") val nextPageUrl: String? = null,
    @SerialName("prev_page_url") val prevPageUrl: String? = null
)
