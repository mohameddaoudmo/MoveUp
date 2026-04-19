package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GenericPageResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: GenericPageDataDto
)

data class GenericPageDataDto(
    @SerializedName("page")
    val page: PageContentDto?,
    @SerializedName("data")
    val data: PageContentDto?
)

data class PageContentDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("image")
    val image: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("content")
    val content: String
)
