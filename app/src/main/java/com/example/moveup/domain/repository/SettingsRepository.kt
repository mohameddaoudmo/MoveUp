package com.example.moveup.domain.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.dto.SettingsResponseDto

interface SettingsRepository {
    suspend fun getSettings(): Resource<SettingsResponseDto>
    suspend fun getPolicy(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto>
    suspend fun getTerms(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto>
    suspend fun getAbout(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto>
}
