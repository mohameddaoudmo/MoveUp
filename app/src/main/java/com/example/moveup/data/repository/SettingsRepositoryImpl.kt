package com.example.moveup.data.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.api.ApiService
import com.example.moveup.data.remote.dto.SettingsResponseDto
import com.example.moveup.domain.repository.SettingsRepository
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
}
