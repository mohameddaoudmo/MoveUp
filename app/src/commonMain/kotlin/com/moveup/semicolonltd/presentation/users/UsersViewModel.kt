package com.moveup.semicolonltd.presentation.users

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.usecase.GetUsersUseCase
import org.koin.android.annotation.KoinViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@KoinViewModel
class UsersViewModel constructor(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel() {

    private val _state = mutableStateOf(UsersState())
    val state: State<UsersState> = _state

    init {
        getUsers()
    }

    fun getUsers() {
        viewModelScope.launch {
            getUsersUseCase().onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.value = UsersState(users = result.data ?: emptyList())
                    }
                    is Resource.Error -> {
                        _state.value = UsersState(
                            error = result.message ?: "An unexpected error occurred"
                        )
                    }
                    is Resource.Loading -> {
                        _state.value = UsersState(
                            isLoading = true,
                            users = result.data ?: emptyList()
                        )
                    }
                }
            }.launchIn(viewModelScope)
        }
    }
}
