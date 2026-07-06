package com.moveup.semicolonltd.data.remote.api

import com.moveup.semicolonltd.data.remote.dto.MatchDetailsResponseDto
import com.moveup.semicolonltd.data.remote.dto.MatchListResponseDto
import com.moveup.semicolonltd.data.remote.dto.PaginatedMatchResponseDto
import com.moveup.semicolonltd.data.remote.dto.PlaygroundListResponseDto
import com.moveup.semicolonltd.data.remote.dto.CategoryResponseDto
import com.moveup.semicolonltd.data.remote.dto.PaginatedPlaygroundResponseDto
import com.moveup.semicolonltd.data.remote.dto.UserDto

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class ApiService(private val client: HttpClient) {
    
    suspend fun getUsers(): List<UserDto> {
        return client.get("users").body()
    }
    
    suspend fun getUserById(id: Int): UserDto {
        return client.get("users/$id").body()
    }
    
    suspend fun getNearbyMatches(latitude: Double, longitude: Double): MatchListResponseDto {
        return client.get("matches/nearest") {
            url.parameters.append("lat", latitude.toString())
            url.parameters.append("lng", longitude.toString())
        }.body()
    }
    
    suspend fun getAllMatches(page: Int = 1, query: String? = null, sortBy: String? = null, sortOrder: String? = null, playersPerSide: Int? = null, price: String? = null, startTime: String? = null, endTime: String? = null, limit: Int? = null, latitude: Double? = null, longitude: Double? = null): PaginatedMatchResponseDto {
        return client.get("matches/index") {
            url.parameters.append("page", page.toString())
            query?.let { url.parameters.append("query", it.toString()) }
            sortBy?.let { url.parameters.append("sortby", it.toString()) }
            sortOrder?.let { url.parameters.append("sort_order", it.toString()) }
            playersPerSide?.let { url.parameters.append("players_per_side", it.toString()) }
            price?.let { url.parameters.append("price", it.toString()) }
            startTime?.let { url.parameters.append("start_time", it.toString()) }
            endTime?.let { url.parameters.append("end_time", it.toString()) }
            limit?.let { url.parameters.append("limit", it.toString()) }
            latitude?.let { url.parameters.append("lat", it.toString()) }
            longitude?.let { url.parameters.append("lng", it.toString()) }
        }.body()
    }
    
    suspend fun searchMatches(query: String, latitude: Double? = null, longitude: Double? = null, page: Int = 1, limit: Int? = null): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto {
        return client.get("matches/search") {
            url.parameters.append("query", query.toString())
            latitude?.let { url.parameters.append("latitude", it.toString()) }
            longitude?.let { url.parameters.append("longitude", it.toString()) }
            url.parameters.append("page", page.toString())
            limit?.let { url.parameters.append("limit", it.toString()) }
        }.body()
    }
    
    suspend fun getMatchDetails(id: String): MatchDetailsResponseDto {
        return client.get("matches/show/$id").body()
    }

    suspend fun getUpcomingMatchesForPlayground(playgroundId: String, page: Int = 1, limit: Int = 5): PaginatedMatchResponseDto {
        return client.get("matches/upcommingmatches/$playgroundId") {
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
        }.body()
    }
    
    suspend fun getNearbyPlaygrounds(latitude: Double, longitude: Double): PlaygroundListResponseDto {
        return client.get("playground/nearest") {
            url.parameters.append("lat", latitude.toString())
            url.parameters.append("lng", longitude.toString())
        }.body()
    }
    

    suspend fun getAllPlaygrounds(page: Int = 1, limit: Int = 20, longitude: Double? = null, latitude: Double? = null, name: String? = null, address: String? = null, city: String? = null, categoryId: Int? = null, ownerId: Int? = null, accessibility: String? = null, sortOrder: String? = null): PaginatedPlaygroundResponseDto {
        return client.get("playground") {
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
            longitude?.let { url.parameters.append("longitude", it.toString()) }
            latitude?.let { url.parameters.append("latitude", it.toString()) }
            name?.let { url.parameters.append("name", it.toString()) }
            address?.let { url.parameters.append("address", it.toString()) }
            city?.let { url.parameters.append("city", it.toString()) }
            categoryId?.let { url.parameters.append("category_id", it.toString()) }
            ownerId?.let { url.parameters.append("owner_id", it.toString()) }
            accessibility?.let { url.parameters.append("accessibility", it.toString()) }
            sortOrder?.let { url.parameters.append("sort_order", it.toString()) }
        }.body()
    }

    suspend fun searchPlaygrounds(query: String, longitude: Double? = null, latitude: Double? = null, page: Int = 1, limit: Int = 20): PaginatedPlaygroundResponseDto {
        return client.get("playground/search") {
            url.parameters.append("query", query.toString())
            longitude?.let { url.parameters.append("longitude", it.toString()) }
            latitude?.let { url.parameters.append("latitude", it.toString()) }
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
        }.body()
    }

    suspend fun getPlaygroundDetails(id: String): com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto {
        return client.get("playground/show/$id").body()
    }

    suspend fun getMyActivePlaygrounds(token: String): PaginatedPlaygroundResponseDto {
        return client.get("playground/my-active-playground").body()
    }

    suspend fun getMyInactivePlaygrounds(token: String): PaginatedPlaygroundResponseDto {
        return client.get("playground/my-inactive-playground").body()
    }

    suspend fun deactivatePlayground(token: String, id: String): com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto {
        return client.get("playground/deactivite/$id") {
            header("Authorization", token)
        }.body()
    }

    suspend fun activatePlayground(token: String, id: String): com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto {
        return client.get("playground/activate/$id") {
            header("Authorization", token)
        }.body()
    }

    suspend fun deletePlayground(token: String, id: String): com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto {
        return client.get("playground/delete/$id") {
            header("Authorization", token)
        }.body()
    }

    suspend fun getCategories(sortOrder: String = "desc"): CategoryResponseDto {
        return client.get("categories") {
            url.parameters.append("sort_order", sortOrder.toString())
        }.body()
    }
    
    suspend fun getProfile(token: String): com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto {
        return client.get("auth/profile") {
            header("Authorization", token)
        }.body()
    }

    suspend fun getLocations(): com.moveup.semicolonltd.data.remote.dto.LocationsResponseDto {
        return client.get("locations").body()
    }
    
    suspend fun getAverageRating(token: String): com.moveup.semicolonltd.data.remote.dto.AverageRatingResponseDto {
        return client.get("auth/average-rating") {
            header("Authorization", token)
        }.body()
    }
    
    suspend fun getProfileById(userId: Int): com.moveup.semicolonltd.data.remote.dto.ProfileByIdResponseDto {
        return client.get("auth/profile_by_id/$userId").body()
    }
    
    suspend fun getAverageRatingById(userId: Int): com.moveup.semicolonltd.data.remote.dto.AverageRatingByIdResponseDto {
        return client.get("auth/average_rating_by_id/$userId").body()
    }
    
    suspend fun signupPlayer(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String? = null): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/signupplayer") {
            setBody(MultiPartFormDataContent(formData {
                fields.forEach { (key, value) -> append(key, value) }
                imageBytes?.let { bytes ->
                    append("image", bytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"${imageFilename ?: "image.jpg"}\"")
                    })
                }
            }))
        }.body()
    }

    suspend fun signupPlaygroundMaster(fields: Map<String, String>, imageBytes: ByteArray?, imageFilename: String? = null): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/signupplaygroundmaster") {
            setBody(MultiPartFormDataContent(formData {
                fields.forEach { (key, value) -> append(key, value) }
                imageBytes?.let { bytes ->
                    append("image", bytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"${imageFilename ?: "image.jpg"}\"")
                    })
                }
            }))
        }.body()
    }

    suspend fun createMatch(token: String, playgroundId: String, date: String, playersPerSide: Int, startTime: String, endTime: String, price: String, currency: String, gender: String, name: String, paidOnline: Int, refund: Int, about: String): MatchDetailsResponseDto {
        return client.post("matches/create") {
            header("Authorization", token)
            url.parameters.append("playground_id", playgroundId.toString())
            url.parameters.append("date", date.toString())
            url.parameters.append("players_per_side", playersPerSide.toString())
            url.parameters.append("start_time", startTime.toString())
            url.parameters.append("end_time", endTime.toString())
            url.parameters.append("price", price.toString())
            url.parameters.append("currency", currency.toString())
            url.parameters.append("gender", gender.toString())
            url.parameters.append("name", name.toString())
            url.parameters.append("paid_online", paidOnline.toString())
            url.parameters.append("refund", refund.toString())
            url.parameters.append("About", about.toString())
        }.body()
    }


    suspend fun getUpcomingMatches(token: String, userId: Int, limit: Int = 4): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto {
        return client.get("auth/upcomming-matches/$userId") {
            header("Authorization", token)
            url.parameters.append("limit", limit.toString())
        }.body()
    }

    suspend fun getPlayedMatches(userId: Int, limit: Int = 10, page: Int = 1): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto {
        return client.get("auth/played-matches/$userId") {
            url.parameters.append("limit", limit.toString())
            url.parameters.append("page", page.toString())
        }.body()
    }

    suspend fun getReviews(reviewableId: Int, reviewableType: String = "user"): com.moveup.semicolonltd.data.remote.dto.UserReviewsResponseDto {
        return client.get("reviews/index") {
            url.parameters.append("reviewable_id", reviewableId.toString())
            url.parameters.append("reviewable_type", reviewableType.toString())
        }.body()
    }

    suspend fun login(request: com.moveup.semicolonltd.data.remote.dto.LoginRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/login") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun validateRequest(request: com.moveup.semicolonltd.data.remote.dto.ValidateRequestDto): com.moveup.semicolonltd.data.remote.dto.ValidateResponseDto {
        return client.post("auth/validate-request") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun forgetPassword(request: com.moveup.semicolonltd.data.remote.dto.ForgetPasswordRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/forget-password") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun verifyOtp(request: com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/verify-otp") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun resendOtp(request: com.moveup.semicolonltd.data.remote.dto.ResendOtpRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/resend-otp") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun verifyOtpPassword(request: com.moveup.semicolonltd.data.remote.dto.VerifyOtpRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/verify-otp-password") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun resetPassword(request: com.moveup.semicolonltd.data.remote.dto.ResetPasswordRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/reset-password") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun joinMatch(token: String, request: com.moveup.semicolonltd.data.remote.dto.JoinMatchRequestDto): com.moveup.semicolonltd.data.remote.dto.JoinMatchResponseDto {
        return client.post("matches/join") {
            header("Authorization", token)
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun uploadPlaygroundMedia(token: String, imageBytes: ByteArray, imageFilename: String = "media.jpg"): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto {
        return client.post("playground/upload/media") {
            header("Authorization", token)
            setBody(MultiPartFormDataContent(formData {
                append("file", imageBytes, Headers.build {
                    append(HttpHeaders.ContentType, "image/jpeg")
                    append(HttpHeaders.ContentDisposition, "filename=\"$imageFilename\"")
                })
            }))
        }.body()
    }

    suspend fun createPlayground(token: String, params: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto {
        return client.post("playground/create") {
            header("Authorization", token)
            setBody(MultiPartFormDataContent(formData {
                params.forEach { (key, value) -> append(key, value) }
                imageBytes?.let { bytes ->
                    append("image", bytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"${imageFilename ?: "image.jpg"}\"")
                    })
                }
            }))
        }.body()
    }

    suspend fun updatePlayground(token: String, id: String, params: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto {
        return client.post("playground/update/$id") {
            header("Authorization", token)
            setBody(MultiPartFormDataContent(formData {
                params.forEach { (key, value) -> append(key, value) }
                imageBytes?.let { bytes ->
                    append("image", bytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"${imageFilename ?: "image.jpg"}\"")
                    })
                }
            }))
        }.body()
    }

    suspend fun addReview(request: com.moveup.semicolonltd.data.remote.dto.AddReviewRequestDto): com.moveup.semicolonltd.data.remote.dto.AddReviewResponseDto {
        return client.post("reviews/store") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }


    suspend fun getReviews(page: Int = 1, limit: Int = 15, reviewableType: String = "playground", reviewableId: String? = null, userId: Int? = null): com.moveup.semicolonltd.data.remote.dto.PaginatedReviewResponseDto {
        return client.get("reviews/index") {
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
            url.parameters.append("reviewable_type", reviewableType.toString())
            reviewableId?.let { url.parameters.append("reviewable_id", it.toString()) }
            userId?.let { url.parameters.append("user_id", it.toString()) }
        }.body()
    }

    suspend fun sendContactUs(request: com.moveup.semicolonltd.data.remote.dto.ContactUsRequestDto): com.moveup.semicolonltd.data.remote.dto.ContactUsResponseDto {
        return client.post("contact-us") {
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun getNotifications(token: String, page: Int = 1, limit: Int = 10): com.moveup.semicolonltd.data.remote.dto.PaginatedNotificationResponseDto {
        return client.get("auth/notifications") {
            header("Authorization", token)
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
        }.body()
    }
    
    // Stripe Payment endpoint
    suspend fun createPaymentSheet(token: String, request: com.moveup.semicolonltd.data.remote.dto.PaymentRequestDto): com.moveup.semicolonltd.data.remote.dto.PaymentSheetResponseDto {
        return client.post("payment-sheet") {
            header("Authorization", token)
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }
    
    // Settings endpoint
    suspend fun getSettings(): com.moveup.semicolonltd.data.remote.dto.SettingsResponseDto {
        return client.get("settings").body()
    }

    // Update Profile endpoint
    suspend fun updateProfile(token: String, fields: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): com.moveup.semicolonltd.data.remote.dto.ProfileResponseDto {
        return client.post("auth/update-profile") {
            header("Authorization", token)
            setBody(MultiPartFormDataContent(formData {
                fields.forEach { (key, value) -> append(key, value) }
                imageBytes?.let { bytes ->
                    append("image", bytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"${imageFilename ?: "profile.jpg"}\"")
                    })
                }
            }))
        }.body()
    }

    suspend fun getWalletTransactions(token: String, page: Int = 1, limit: Int = 15): com.moveup.semicolonltd.data.remote.dto.PaginatedWalletResponseDto {
        return client.get("wallet/transactions") {
            header("Authorization", token)
            url.parameters.append("page", page.toString())
            url.parameters.append("limit", limit.toString())
        }.body()
    }

    suspend fun getWalletBalance(token: String): com.moveup.semicolonltd.data.remote.dto.WalletBalanceResponseDto {
        return client.get("wallet/balance") {
            header("Authorization", token)
        }.body()
    }

    suspend fun withdraw(token: String, request: com.moveup.semicolonltd.data.remote.dto.WithdrawRequestDto): com.moveup.semicolonltd.data.remote.dto.WithdrawResponseDto {
        return client.post("payment/withdraw") {
            header("Authorization", token)
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun getStripeConnectStatus(token: String): com.moveup.semicolonltd.data.remote.dto.StripeConnectStatusResponseDto {
        return client.get("payment/connect/status") {
            header("Authorization", token)
        }.body()
    }

    suspend fun getStripeOnboardingLink(token: String): com.moveup.semicolonltd.data.remote.dto.StripeOnboardingResponseDto {
        return client.post("payment/connect/onboard") {
            header("Authorization", token)
        }.body()
    }

    suspend fun getStripeLoginLink(token: String): com.moveup.semicolonltd.data.remote.dto.StripeOnboardingResponseDto {
        return client.get("payment/connect/login-link") {
            header("Authorization", token)
        }.body()
    }

    suspend fun updateNotificationSettings(token: String, request: com.moveup.semicolonltd.data.remote.dto.UpdateNotificationSettingsRequestDto): com.moveup.semicolonltd.data.remote.dto.AuthResponseDto {
        return client.post("auth/update-notification-settings") {
            header("Authorization", token)
            setBody(request)
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun getPolicy(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto {
        return client.get("policy").body()
    }

    suspend fun getTerms(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto {
        return client.get("terms").body()
    }

    suspend fun getAbout(): com.moveup.semicolonltd.data.remote.dto.GenericPageResponseDto {
        return client.get("about").body()
    }

    suspend fun getOrganizerDashboard(token: String): com.moveup.semicolonltd.data.remote.dto.OrganizerDashboardResponseDto {
        return client.get("auth/organizer-dashboard") {
            header("Authorization", token)
        }.body()
    }

    suspend fun getOrganizerMatches(token: String, organizerId: Int, limit: Int = 10, page: Int = 1, name: String? = null): com.moveup.semicolonltd.data.remote.dto.SearchMatchResponseDto {
        return client.get("auth/organized-matches/$organizerId") {
            header("Authorization", token)
            url.parameters.append("limit", limit.toString())
            url.parameters.append("page", page.toString())
            name?.let { url.parameters.append("name", it.toString()) }
        }.body()
    }

    suspend fun getPlaygroundSpecificDashboard(token: String, playgroundId: String, tab: String /* "upcoming" or "history" */): com.moveup.semicolonltd.data.remote.dto.PlaygroundSpecificDashboardResponseDto {
        return client.get("auth/organizer-dashboard/playground/$playgroundId") {
            header("Authorization", token)
            url.parameters.append("tab", tab.toString())
        }.body()
    }

    suspend fun getConnectBalance(token: String): com.moveup.semicolonltd.data.remote.dto.ConnectBalanceResponseDto {
        return client.get("payment/connect/balance") {
            header("Authorization", token)
        }.body()
    }

    suspend fun cancelMatch(token: String, matchId: Int): com.moveup.semicolonltd.data.remote.dto.MatchListResponseDto  {
        return client.get("matches/cancel_match/$matchId") {
            header("Authorization", token)
        }.body()
    }// Reusing response if status/message is same

    companion object {
        const val BASE_URL = "http://move-up.gostcode.com/public/api/"
    }
}
