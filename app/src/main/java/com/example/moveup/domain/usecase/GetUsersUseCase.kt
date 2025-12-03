package com.example.moveup.domain.usecase

import com.example.moveup.core.util.Resource
import com.example.moveup.domain.model.User
import com.example.moveup.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): Flow<Resource<List<User>>> {
        return repository.getUsers()
    }
}
