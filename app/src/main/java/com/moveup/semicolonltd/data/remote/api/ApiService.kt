package com.moveup.semicolonltd.data.remote.api

import com.moveup.semicolonltd.data.remote.dto.MatchDetailsResponseDto
import com.moveup.semicolonltd.data.remote.dto.MatchListResponseDto
import com.moveup.semicolonltd.data.remote.dto.PaginatedMatchResponseDto
import com.moveup.semicolonltd.data.remote.dto.PlaygroundListResponseDto
import com.moveup.semicolonltd.data.remote.dto.CategoryResponseDto
import com.moveup.semicolonltd.data.remote.dto.PaginatedPlaygroundResponseDto
import com.moveup.semicolonltd.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    
    @GET("users")
    suspend fun getUsers(): List<UserDto>
    
    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): UserDto
    
    @GET("matches/nearest")
    suspend fun getNearbyMatches(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double
    ): MatchListResponseDto
    
    @GET("matches/index")
    suspend fun getAllMatches(
        @Query("page") page: Int = 1,
        @Query("query") query: String? = null,
        @Query("sortby") sortBy: String? = null,
        @Query("sort_order") sortOrder: String? = null,
        @Query("players_per_side") playersPerSide: Int? = null,
        @Query("price") price: String? = null,
        @Query("start_time") startTime: String? = null,
        @Query("end_time") endTime: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("lat") latitude: Double? = null,
        @Query("lng") longitude: Double? = null
    ): PaginatedMatchResponseDto
    
    @GET("matches/search")
    suspend fun searchMatches(
        @Query("query") query: String,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int? = null
    ): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto
    
    @GET("matches/show/{id}")
    suspend fun getMatchDetails(
        @Path("id") id: String
    ): MatchDetailsResponseDto

    @GET("matches/upcommingmatches/{id}")
    suspend fun getUpcomingMatchesForPlayground(
        @Path("id") playgroundId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 5
    ): PaginatedMatchResponseDto
    
    @GET("playground/nearest")
    suspend fun getNearbyPlaygrounds(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double
    ): PlaygroundListResponseDto
    

    @GET("playground")
    suspend fun getAllPlaygrounds(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("longitude") longitude: Double? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("name") name: String? = null,
        @Query("address") address: String? = null,
        @Query("city") city: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("owner_id") ownerId: Int? = null,
        @Query("accessibility") accessibility: String? = null,
        @Query("sort_order") sortOrder: String? = null
    ): PaginatedPlaygroundResponseDto

    @GET("playground/search")
    suspend fun searchPlaygrounds(
        @Query("query") query: String,
        @Query("longitude") longitude: Double? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): PaginatedPlaygroundResponseDto

    @GET("playground/show/{id}")
    suspend fun getPlaygroundDetails(
        @Path("id") id: String
    ): com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto

    @GET("playground/my-active-playground")
    suspend fun getMyActivePlaygrounds(
        @retrofit2.http.Header("Authorization") token: String
    ): PaginatedPlaygroundResponseDto

    @GET("playground/my-inactive-playground")
    suspend fun getMyInactivePlaygrounds(
        @retrofit2.http.Header("Authorization") token: String
    ): PaginatedPlaygroundResponseDto

    @retrofit2.http.GET("playground/deactivite/{id}")
    suspend fun deactivatePlayground(
        @retrofit2.http.Header("Authorization") token: String,
        @Path("id") id: String
    ): retrofit2.Response<com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto>

    @retrofit2.http.GET("playground/activate/{id}")
    suspend fun activatePlayground(
        @retrofit2.http.Header("Authorization") token: String,
        @Path("id") id: String
    ): retrofit2.Response<com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto>

    @retrofit2.http.GET("playground/delete/{id}")
    suspend fun deletePlayground(
        @retrofit2.http.Header("Authorization") token: String,
        @Path("id") id: String
    ): retrofit2.Response<com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto>

    @GET("categories")
    suspend fun getCategories(
        @Query("sort_order") sortOrder: String = "desc"
    ): CategoryResponseDto
    
    @retrofit2.http.GET("auth/profile")
    suspend fun getProfile(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto

    @retrofit2.http.GET("locations")
    suspend fun getLocations(): com.moveup.semicolonltd.data.remote.dto.LocationsResponseDto
    
    @retrofit2.http.GET("auth/average-rating")
    suspend fun getAverageRating(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.AverageRatingResponseDto
    
    @retrofit2.http.GET("auth/profile_by_id/{userId}")
    suspend fun getProfileById(
        @retrofit2.http.Path("userId") userId: Int
    ): com.moveup.semicolonltd.data.remote.dto.ProfileByIdResponseDto
    
    @retrofit2.http.GET("auth/average_rating_by_id/{userId}")
    suspend fun getAverageRatingById(
        @retrofit2.http.Path("userId") userId: Int
    ): com.moveup.semicolonltd.data.remote.dto.AverageRatingByIdResponseDto
    
    @retrofit2.http.Multipart
    @retrofit2.http.POST("auth/signupplayer")
    suspend fun signupPlayer(
        @retrofit2.http.PartMap fields: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>,
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part?
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.Multipart
    @retrofit2.http.POST("auth/signupplaygroundmaster")
    suspend fun signupPlaygroundMaster(
        @retrofit2.http.PartMap fields: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>,
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part?
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("matches/create")
    suspend fun createMatch(
        @retrofit2.http.Header("Authorization") token: String,
        @Query("playground_id") playgroundId: String,
        @Query("date") date: String,
        @Query("players_per_side") playersPerSide: Int,
        @Query("start_time") startTime: String,
        @Query("end_time") endTime: String,
        @Query("price") price: String,
        @Query("currency") currency: String,
        @Query("gender") gender: String,
        @Query("name") name: String,
        @Query("paid_online") paidOnline: Int,
        @Query("refund") refund: Int,
        @Query("About") about: String
    ): MatchDetailsResponseDto


    @retrofit2.http.GET("auth/upcomming-matches/{userId}")
    suspend fun getUpcomingMatches(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Path("userId") userId: Int,
        @retrofit2.http.Query("limit") limit: Int = 4
    ): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto

    @retrofit2.http.GET("auth/played-matches/{userId}")
    suspend fun getPlayedMatches(
        @retrofit2.http.Path("userId") userId: Int,
        @retrofit2.http.Query("limit") limit: Int = 10,
        @retrofit2.http.Query("page") page: Int = 1
    ): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto

    @retrofit2.http.GET("reviews/index")
    suspend fun getReviews(
        @retrofit2.http.Query("reviewable_id") reviewableId: Int,
        @retrofit2.http.Query("reviewable_type") reviewableType: String = "user"
    ): com.moveup.semicolonltd.data.remote.dto.UserReviewsResponseDto

    @retrofit2.http.POST("auth/login")
    suspend fun login(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.LoginRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("auth/validate-request")
    suspend fun validateRequest(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto

    @retrofit2.http.POST("auth/forget-password")
    suspend fun forgetPassword(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.ForgetPasswordRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("auth/verify-otp")
    suspend fun verifyOtp(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("auth/resend-otp")
    suspend fun resendOtp(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.ResendOtpRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("auth/verify-otp-password")
    suspend fun verifyOtpPassword(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("auth/reset-password")
    suspend fun resetPassword(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.ResetPasswordRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.POST("matches/join")
    suspend fun joinMatch(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.JoinMatchRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.JoinMatchResponseDto

    @retrofit2.http.Multipart
    @retrofit2.http.POST("playground/upload/media")
    suspend fun uploadPlaygroundMedia(
        @retrofit2.http.Part file: okhttp3.MultipartBody.Part
    ): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto

    @retrofit2.http.Multipart
    @retrofit2.http.POST("playground/create")
    suspend fun createPlayground(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.PartMap params: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>
    ): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto // Reusing response if similar (status, message) or CreatePlaygroundResponse

    @retrofit2.http.Multipart
    @retrofit2.http.POST("playground/update/{id}")
    suspend fun updatePlayground(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Path("id") id: String,
        @retrofit2.http.PartMap params: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>
    ): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto

    @retrofit2.http.POST("reviews/store")
    suspend fun addReview(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.AddReviewRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AddReviewResponseDto


    @retrofit2.http.GET("reviews/index")
    suspend fun getReviews(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 15,
        @Query("reviewable_type") reviewableType: String = "playground",
        @Query("reviewable_id") reviewableId: String? = null,
        @Query("user_id") userId: Int? = null
    ): com.moveup.semicolonltd.data.remote.dto.PaginatedReviewResponseDto

    @retrofit2.http.POST("contact-us")
    suspend fun sendContactUs(
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.ContactUsResponseDto

    @retrofit2.http.GET("auth/notifications")
    suspend fun getNotifications(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("limit") limit: Int = 10
    ): com.moveup.semicolonltd.data.remote.dto.PaginatedNotificationResponseDto
    
    // Stripe Payment endpoint
    @retrofit2.http.POST("payment-sheet")
    suspend fun createPaymentSheet(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.PaymentRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.PaymentSheetResponseDto
    
    // Settings endpoint
    @retrofit2.http.GET("settings")
    suspend fun getSettings(): com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto

    // Update Profile endpoint
    @retrofit2.http.Multipart
    @retrofit2.http.POST("auth/update-profile")
    suspend fun updateProfile(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.PartMap fields: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>,
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part?
    ): com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto

    @retrofit2.http.GET("wallet/transactions")
    suspend fun getWalletTransactions(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("limit") limit: Int = 15
    ): com.moveup.semicolonltd.data.remote.dto.PaginatedWalletResponseDto

    @retrofit2.http.GET("wallet/balance")
    suspend fun getWalletBalance(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.WalletBalanceResponseDto

    @retrofit2.http.POST("payment/withdraw")
    suspend fun withdraw(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.WithdrawRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.WithdrawResponseDto

    @retrofit2.http.GET("payment/connect/status")
    suspend fun getStripeConnectStatus(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.StripeConnectStatusResponseDto

    @retrofit2.http.POST("payment/connect/onboard")
    suspend fun getStripeOnboardingLink(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.StripeOnboardingResponseDto

    @retrofit2.http.GET("payment/connect/login-link")
    suspend fun getStripeLoginLink(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.StripeOnboardingResponseDto

    @retrofit2.http.POST("auth/update-notification-settings")
    suspend fun updateNotificationSettings(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Body request: com.moveup.semicolonltd.data.remote.dto.UpdateNotificationSettingsRequestDto
    ): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto

    @retrofit2.http.GET("policy")
    suspend fun getPolicy(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto

    @retrofit2.http.GET("terms")
    suspend fun getTerms(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto

    @retrofit2.http.GET("about")
    suspend fun getAbout(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto

    @retrofit2.http.GET("auth/organizer-dashboard")
    suspend fun getOrganizerDashboard(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.OrganizerDashboardResponseDto

    @retrofit2.http.GET("auth/organized-matches/{id}")
    suspend fun getOrganizerMatches(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Path("id") organizerId: Int,
        @retrofit2.http.Query("limit") limit: Int = 10,
        @retrofit2.http.Query("page") page: Int = 1,
        @retrofit2.http.Query("name") name: String? = null
    ): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto

    @retrofit2.http.GET("auth/organizer-dashboard/playground/{id}")
    suspend fun getPlaygroundSpecificDashboard(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Path("id") playgroundId: String,
        @retrofit2.http.Query("tab") tab: String // "upcoming" or "history"
    ): com.moveup.semicolonltd.data.remote.dto.PlaygroundSpecificDashboardResponseDto

    @retrofit2.http.GET("payment/connect/balance")
    suspend fun getConnectBalance(
        @retrofit2.http.Header("Authorization") token: String
    ): com.moveup.semicolonltd.data.remote.dto.ConnectBalanceResponseDto

    @retrofit2.http.GET("matches/cancel_match/{id}")
    suspend fun cancelMatch(
        @retrofit2.http.Header("Authorization") token: String,
        @retrofit2.http.Path("id") matchId: Int
    ): com.moveup.semicolonltd.data.remote.dto.MatchListResponseDto // Reusing response if status/message is same

    companion object {
        const val BASE_URL = "http://move-up.gostcode.com/public/api/"
    }
}
