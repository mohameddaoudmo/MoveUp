package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto
import com.moveup.semicolonltd.data.remote.dto.ContactUsResponseDto
import com.moveup.semicolonltd.core.util.Resource

interface ContactRepository {
    suspend fun sendContactUs(request: ContactUsRequestDto): Resource<ContactUsResponseDto>
}
