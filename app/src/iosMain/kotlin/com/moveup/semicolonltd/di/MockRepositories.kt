package com.moveup.semicolonltd.di

import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.*
import com.moveup.semicolonltd.domain.model.*
import com.moveup.semicolonltd.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private fun <T> notImplResource(): Resource<T> = Resource.Error("Mock iOS Repository – not yet implemented")
private fun <T> notImplResult(): Result<T> = Result.Error(Exception("Mock iOS Repository – not yet implemented"))

// ─────────────────────────────────────────────────────────────────────────────
// CategoryRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockCategoryRepository : CategoryRepository {
    override suspend fun getCategories(): Resource<List<Category>> = notImplResource()
}

// ─────────────────────────────────────────────────────────────────────────────
// ContactRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockContactRepository : ContactRepository {
    override suspend fun sendContactUs(request: ContactUsRequestDto): Resource<ContactUsResponseDto> = notImplResource()
}

// ─────────────────────────────────────────────────────────────────────────────
// MatchRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockMatchRepository : MatchRepository {
    override fun getNearbyMatches(latitude: Double, longitude: Double, limit: Int): Flow<Result<List<Match>>> = emptyFlow()
    override fun getAllMatches(page: Int, filters: MatchFilters): Flow<Result<PaginatedMatches>> = emptyFlow()
    override fun getMatchById(id: String): Flow<Result<Match>> = emptyFlow()
    override fun joinMatch(matchId: Int, teamSide: String): Flow<Result<Match>> = emptyFlow()
    override fun createMatch(
        token: String, playgroundId: String, date: String, playersPerSide: Int,
        startTime: String, endTime: String, price: String, currency: String,
        gender: String, name: String, paidOnline: Int, refund: Int, about: String
    ): Flow<Result<Match>> = emptyFlow()
    override fun getUpcomingMatchesForPlayground(playgroundId: String, limit: Int): Flow<Result<List<Match>>> = emptyFlow()
    override fun cancelMatch(matchId: Int): Flow<Result<Unit>> = emptyFlow()
}

// ─────────────────────────────────────────────────────────────────────────────
// NotificationRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockNotificationRepository : NotificationRepository {
    override fun getNotifications(token: String, page: Int, limit: Int): Flow<Result<PaginatedNotifications>> = emptyFlow()
}

// ─────────────────────────────────────────────────────────────────────────────
// PlaygroundRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockPlaygroundRepository : PlaygroundRepository {
    override fun getNearbyPlaygrounds(latitude: Double, longitude: Double, limit: Int): Flow<Result<List<Playground>>> = emptyFlow()
    override fun getAllPlaygrounds(page: Int, limit: Int, filters: PlaygroundFilters): Flow<Result<PaginatedPlaygrounds>> = emptyFlow()
    override fun searchPlaygrounds(query: String, page: Int, limit: Int): Flow<Result<PaginatedPlaygrounds>> = emptyFlow()
    override fun getPlaygroundDetails(id: String): Flow<Result<Playground>> = emptyFlow()
    override fun getMyActivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>> = emptyFlow()
    override fun getMyInactivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>> = emptyFlow()
    override fun deactivatePlayground(token: String, id: String): Flow<Result<Playground>> = emptyFlow()
    override fun activatePlayground(token: String, id: String): Flow<Result<Playground>> = emptyFlow()
    override fun deletePlayground(token: String, id: String): Flow<Result<Playground>> = emptyFlow()
    override suspend fun uploadMedia(token: String, imageBytes: ByteArray, imageFilename: String): Result<MediaUploadResponseDto> = notImplResult()
    override suspend fun createPlayground(token: String, params: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Result<MediaUploadResponseDto> = notImplResult()
    override suspend fun updatePlayground(token: String, id: String, params: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Result<MediaUploadResponseDto> = notImplResult()
    override fun getReviews(page: Int, limit: Int, reviewableType: String, reviewableId: String?, userId: Int?): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedReviews>> = emptyFlow()
    override fun getUpcomingMatches(playgroundId: String, page: Int, limit: Int): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedMatches>> = emptyFlow()
    override suspend fun addReview(userId: Int, comment: String, rating: String?, reviewableId: Int, reviewableType: String): Result<com.moveup.semicolonltd.domain.model.Review> = notImplResult()
}

// ─────────────────────────────────────────────────────────────────────────────
// SettingsRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockSettingsRepository : SettingsRepository {
    override suspend fun getSettings(): Resource<SettingsResponseDto> = notImplResource()
    override suspend fun getPolicy(): Resource<GenericPageResponseDto> = notImplResource()
    override suspend fun getTerms(): Resource<GenericPageResponseDto> = notImplResource()
    override suspend fun getAbout(): Resource<GenericPageResponseDto> = notImplResource()
}

// ─────────────────────────────────────────────────────────────────────────────
// UserRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockUserRepository : UserRepository {
    override suspend fun getUsers(): Flow<Resource<List<User>>> = emptyFlow()
    override suspend fun getUserById(id: Int): Flow<Resource<User>> = emptyFlow()
    override suspend fun insertUser(user: User) {}
    override suspend fun deleteUser(user: User) {}
    override suspend fun signupPlayer(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun signupPlaygroundMaster(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun getLocations(): Flow<Resource<LocationsResponseDto>> = emptyFlow()
    override suspend fun getProfile(token: String): Flow<Resource<ProfileResponseDto>> = emptyFlow()
    override suspend fun getAverageRating(token: String): Flow<Resource<AverageRatingResponseDto>> = emptyFlow()
    override suspend fun getSettings(): Flow<Resource<SettingsResponseDto>> = emptyFlow()
    override suspend fun getUserReviews(userId: Int): Flow<Resource<UserReviewsResponseDto>> = emptyFlow()
    override suspend fun getUpcomingMatches(userId: Int): Flow<Resource<SearchMatchResponseDto>> = emptyFlow()
    override suspend fun getPlayedMatches(userId: Int): Flow<Resource<SearchMatchResponseDto>> = emptyFlow()
    override suspend fun login(email: String, password: String, deviceToken: String?, uuid: String?): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun validateRequest(request: ValidateRequestDto): Flow<Resource<ValidateResponseDto>> = emptyFlow()
    override suspend fun verifyOtp(email: String, otp: String): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun verifyOtpPassword(email: String, otp: String): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun resendOtp(email: String): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun forgetPassword(email: String): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun resetPassword(email: String, otp: String, password: String): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun getProfileById(userId: Int): Flow<Resource<ProfileByIdResponseDto>> = emptyFlow()
    override suspend fun getAverageRatingById(userId: Int): Flow<Resource<AverageRatingByIdResponseDto>> = emptyFlow()
    override suspend fun updateProfile(token: String, fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Flow<Resource<ProfileResponseDto>> = emptyFlow()
    override suspend fun updateNotificationSettings(token: String, key: String, value: Boolean): Flow<Resource<AuthResponseDto>> = emptyFlow()
    override suspend fun getOrganizerDashboard(token: String): Flow<Resource<OrganizerDashboard>> = emptyFlow()
    override suspend fun getOrganizerMatches(organizerId: Int, limit: Int, page: Int, name: String?): Flow<Resource<SearchMatchResponseDto>> = emptyFlow()
    override suspend fun getPlaygroundSpecificDashboard(playgroundId: String, tab: String): Flow<Resource<PlaygroundSpecificDashboard>> = emptyFlow()
}

// ─────────────────────────────────────────────────────────────────────────────
// WalletRepository
// ─────────────────────────────────────────────────────────────────────────────
class MockWalletRepository : WalletRepository {
    override fun getWalletTransactions(page: Int): Flow<Result<List<WalletTransaction>>> = emptyFlow()
    override fun getWalletBalance(): Flow<Result<WalletBalanceResponseDto>> = emptyFlow()
    override fun withdraw(amount: String): Flow<Result<WithdrawResponseDto>> = emptyFlow()
    override fun getConnectBalance(): Flow<Result<ConnectBalanceResponseDto>> = emptyFlow()
}
