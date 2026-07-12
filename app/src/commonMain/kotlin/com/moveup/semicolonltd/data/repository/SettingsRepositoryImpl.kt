package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto
import com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto
import com.moveup.semicolonltd.domain.repository.SettingsRepository


@org.koin.core.annotation.Single
class SettingsRepositoryImpl constructor(
    private val api: ApiService
) : SettingsRepository {

    override suspend fun getSettings(): Resource<SettingsResponseDto> {
        return try {
            val response = api.getSettings()
            if (response.status == 200 || response.message == "success" || response.message == "تم التحميل بنجاح") {
                Resource.Success(response)
            } else {
                Resource.Error(response.message)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unexpected error occurred")
        }
    }

    override suspend fun getPolicy(): Resource<GenericPageResponseDto> {
        return try {
            val response = api.getPolicy()
            if (response.status == 200 || response.message == "Loaded Successfully") {
                Resource.Success(response)
            } else {
                Resource.Error(response.message)
            }
        } catch (e: Exception) {
            handleException(e)
        }
    }

    override suspend fun getTerms(): Resource<GenericPageResponseDto> {
        return try {
            val response = api.getTerms()
            if (response.status == 200 || response.message == "Loaded Successfully") {
                Resource.Success(response)
            } else {
                Resource.Error(response.message)
            }
        } catch (e: Exception) {
             handleException(e)
        }
    }

    override suspend fun getAbout(): Resource<GenericPageResponseDto> {
        return try {
            val response = api.getAbout()
            if (response.status == 200 || response.message == "Loaded Successfully") {
                Resource.Success(response)
            } else {
                Resource.Error(response.message)
            }
        } catch (e: Exception) {
             handleException(e)
        }
    }

    private fun <T> handleException(e: Exception): Resource<T> {
        return Resource.Error(e.message ?: "An unexpected error occurred")
    }
}
