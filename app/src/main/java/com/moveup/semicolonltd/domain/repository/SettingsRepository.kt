package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto

interface SettingsRepository {
    suspend fun getSettings(): Resource<SettingsResponseDto>
}
