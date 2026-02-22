package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto
import com.moveup.semicolonltd.data.remote.dto.ContactUsResponseDto
import com.moveup.semicolonltd.domain.repository.ContactRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val api: ApiService
) : ContactRepository {

    override suspend fun sendContactUs(request: ContactUsRequestDto): Resource<ContactUsResponseDto> {
        return try {
            val response = api.sendContactUs(request)
            if (response.status == 200 || response.message == "success") {
                Resource.Success(response)
            } else {
                Resource.Error(response.message ?: "An unknown error occurred")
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
