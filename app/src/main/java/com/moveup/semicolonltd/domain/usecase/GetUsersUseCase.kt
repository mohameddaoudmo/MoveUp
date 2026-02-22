package com.moveup.semicolonltd.domain.usecase

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.model.User
import com.moveup.semicolonltd.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): Flow<Resource<List<User>>> {
        return repository.getUsers()
    }
}
