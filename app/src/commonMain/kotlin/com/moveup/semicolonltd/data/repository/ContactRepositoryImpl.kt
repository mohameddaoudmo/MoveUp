package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto
import com.moveup.semicolonltd.data.remote.dto.ContactUsResponseDto
import com.moveup.semicolonltd.domain.repository.ContactRepository


@org.koin.core.annotation.Single
class ContactRepositoryImpl constructor(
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
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unexpected error occurred")
        }
    }
}
