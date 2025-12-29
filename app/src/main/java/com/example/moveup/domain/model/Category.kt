package com.example.moveup.domain.model

data class Category(
    val id: Int,
    val name: String,
    val image: String = "",
    val status: Boolean = true
)
