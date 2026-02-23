package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto
import com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto

interface SettingsRepository {
    suspend fun getSettings(): Resource<SettingsResponseDto>
    suspend fun getPolicy(): Resource<GenericPageResponseDto>
    suspend fun getTerms(): Resource<GenericPageResponseDto>
    suspend fun getAbout(): Resource<GenericPageResponseDto>
}
