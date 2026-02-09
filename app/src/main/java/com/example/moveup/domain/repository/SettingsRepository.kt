package com.example.moveup.domain.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.dto.SettingsResponseDto

interface SettingsRepository {
    suspend fun getSettings(): Resource<SettingsResponseDto>
}
