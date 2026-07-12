package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GenericPageResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: GenericPageDataDto
)

@Serializable
data class GenericPageDataDto(
    @SerialName("page")
    val page: PageContentDto? = null,
    @SerialName("data")
    val data: PageContentDto? = null
)

@Serializable
data class PageContentDto(
    @SerialName("id")
    val id: Int,
    @SerialName("image")
    val image: String,
    @SerialName("title")
    val title: String,
    @SerialName("content")
    val content: String
)
