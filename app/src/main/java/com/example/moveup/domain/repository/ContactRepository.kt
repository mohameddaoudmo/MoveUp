package com.example.moveup.domain.repository

import com.example.moveup.data.remote.dto.ContactUsRequestDto
import com.example.moveup.data.remote.dto.ContactUsResponseDto
import com.example.moveup.core.util.Resource

interface ContactRepository {
    suspend fun sendContactUs(request: ContactUsRequestDto): Resource<ContactUsResponseDto>
}
