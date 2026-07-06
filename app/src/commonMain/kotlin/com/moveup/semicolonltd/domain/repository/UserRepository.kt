package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<Resource<List<User>>>
    suspend fun getUserById(id: Int): Flow<Resource<User>>
    suspend fun insertUser(user: User)
    suspend fun deleteUser(user: User)
    
    suspend fun signupPlayer(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String? = null): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun signupPlaygroundMaster(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String? = null): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    
    suspend fun getLocations(): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.LocationsResponseDto>>
    suspend fun getProfile(token: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto>>
    suspend fun getAverageRating(token: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AverageRatingResponseDto>>
    suspend fun getSettings(): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto>>
    suspend fun getUserReviews(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.UserReviewsResponseDto>>
    suspend fun getUpcomingMatches(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>>
    suspend fun getPlayedMatches(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>>
    suspend fun login(email: String, password: String, deviceToken: String? = null, uuid: String? = null): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun validateRequest(request: com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto>>
    suspend fun verifyOtp(email: String, otp: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun verifyOtpPassword(email: String, otp: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun resendOtp(email: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun forgetPassword(email: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    suspend fun resetPassword(email: String, otp: String, password: String): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>
    
    // New methods for viewing other players' profiles
    suspend fun getProfileById(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileByIdResponseDto>>
    suspend fun getAverageRatingById(userId: Int): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AverageRatingByIdResponseDto>>
    
    // Update profile
    suspend fun updateProfile(token: String, fields: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto>>

    suspend fun updateNotificationSettings(token: String, key: String, value: Boolean): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.AuthResponseDto>>

    suspend fun getOrganizerDashboard(token: String): Flow<Resource<com.moveup.semicolonltd.domain.model.OrganizerDashboard>>
    suspend fun getOrganizerMatches(organizerId: Int, limit: Int = 10, page: Int = 1, name: String? = null): Flow<Resource<com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto>>
    suspend fun getPlaygroundSpecificDashboard(playgroundId: String, tab: String): Flow<Resource<com.moveup.semicolonltd.domain.model.PlaygroundSpecificDashboard>>
}
