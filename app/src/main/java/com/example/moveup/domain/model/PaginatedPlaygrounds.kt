package com.example.moveup.domain.model

data class PaginatedPlaygrounds(
    val playgrounds: List<Playground>,
    val pagination: Pagination
)
