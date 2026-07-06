package com.moveup.semicolonltd.domain.model

data class PaginatedPlaygrounds(
    val playgrounds: List<Playground>,
    val pagination: Pagination
)
