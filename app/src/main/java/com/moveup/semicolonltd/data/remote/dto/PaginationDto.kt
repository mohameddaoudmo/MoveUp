package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PaginationDto(
    @SerializedName("total") val total: Int,
    @SerializedName("lastPage") val lastPage: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("perPage") val perPage: Int,
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("next_page_url") val nextPageUrl: String?,
    @SerializedName("prev_page_url") val prevPageUrl: String?
)
