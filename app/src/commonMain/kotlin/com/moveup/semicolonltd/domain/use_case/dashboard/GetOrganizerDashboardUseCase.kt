package com.moveup.semicolonltd.domain.use_case.dashboard

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.model.OrganizerDashboard
import com.moveup.semicolonltd.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetOrganizerDashboardUseCase constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(token: String): Flow<Resource<OrganizerDashboard>> {
        return repository.getOrganizerDashboard(token)
    }
}
