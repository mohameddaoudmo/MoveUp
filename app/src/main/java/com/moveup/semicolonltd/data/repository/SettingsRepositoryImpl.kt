package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto
import com.moveup.semicolonltd.domain.repository.SettingsRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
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
        } catch (e: IOException) {
            Resource.Error("Couldn't reach server. Check your internet connection.")
        } catch (e: HttpException) {
            Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
        }
    }

    override suspend fun getPolicy(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto> {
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

    override suspend fun getTerms(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto> {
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

    override suspend fun getAbout(): Resource<com.example.moveup.data.remote.dto.GenericPageResponseDto> {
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
        return when (e) {
            is IOException -> Resource.Error("Couldn't reach server. Check your internet connection.")
            is HttpException -> Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
            else -> Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
        }
    }
}
