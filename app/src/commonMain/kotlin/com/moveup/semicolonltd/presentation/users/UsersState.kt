package com.moveup.semicolonltd.presentation.users

import com.moveup.semicolonltd.domain.model.User

data class UsersState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String = ""
)
