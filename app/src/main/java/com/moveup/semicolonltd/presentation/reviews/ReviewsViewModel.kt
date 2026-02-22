package com.moveup.semicolonltd.presentation.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.data.remote.dto.UserDto
import com.moveup.semicolonltd.data.remote.dto.UserReviewDto
import com.moveup.semicolonltd.domain.model.Review
import com.moveup.semicolonltd.domain.model.User
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.moveup.semicolonltd.data.local.UserPreferencesManager

data class ReviewsUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val reviews: List<Review> = emptyList(),
    val headerData: ReviewHeaderData? = null,
    val isSubmitting: Boolean = false,
    val submissionError: String? = null,
    val submissionSuccess: Boolean = false
)

data class ReviewHeaderData(
    val name: String,
    val imageUrl: String?,
    val rating: Double,
    val subtitle: String
)

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    private val playgroundRepository: PlaygroundRepository,
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewsUiState())
    val uiState: StateFlow<ReviewsUiState> = _uiState.asStateFlow()
    
    // Store current User ID from preferences
    private var currentUserId: Int? = null
    private var currentToken: String? = null

    init {
        viewModelScope.launch {
            userPreferencesManager.userId.collectLatest { idString ->
                currentUserId = idString?.toIntOrNull()
            }
        }
        viewModelScope.launch {
            userPreferencesManager.authToken.collectLatest { token ->
                currentToken = token
            }
        }
    }

    fun fetchReviews(type: String, id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                if (type == "playground") {
                    fetchPlaygroundData(id)
                } else if (type == "player") {
                    val userId = id.toIntOrNull()
                    if (userId != null) {
                        fetchPlayerData(userId)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Invalid player ID"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Invalid review type"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun fetchPlaygroundData(id: String) {
        // Launch header fetching
        viewModelScope.launch {
            playgroundRepository.getPlaygroundDetails(id).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        val playground = result.data
                        _uiState.value = _uiState.value.copy(
                            headerData = ReviewHeaderData(
                                name = playground.name,
                                imageUrl = playground.image,
                                rating = playground.averageRating,
                                subtitle = playground.address ?: ""
                            )
                        )
                    }
                    is Result.Error -> {
                        // Log error or ignore for header if reviews succeed?
                    }
                    is Result.Loading -> {}
                }
            }
        }

        // Launch reviews fetching
        viewModelScope.launch {
            playgroundRepository.getReviews(
                page = 1,
                reviewableId = id,
                reviewableType = "playground"
            ).collectLatest { reviewsResult ->
                when (reviewsResult) {
                    is Result.Success -> {
                        val paginatedReviews = reviewsResult.data
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reviews = paginatedReviews.reviews
                        )
                    }
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = reviewsResult.exception.message
                        )
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    private fun fetchPlayerData(id: Int) {
        // Launch header fetching
        viewModelScope.launch {
            userRepository.getProfileById(id).collectLatest { resource ->
                when (resource) {
                    is Resource.Success -> {
                        val user = resource.data?.data?.toDomainModel()

                        // Nested call to get average rating
                        userRepository.getAverageRatingById(id).collectLatest { ratingResource ->
                            val rating = if (ratingResource is Resource.Success) {
                                ratingResource.data?.data?.toDoubleOrNull() ?: 0.0
                            } else {
                                0.0
                            }

                            _uiState.value = _uiState.value.copy(
                                headerData = ReviewHeaderData(
                                    name = user?.name ?: "Unknown Player",
                                    imageUrl = user?.image,
                                    rating = rating,
                                    subtitle = user?.location?:""
                                )
                            )
                        }
                    }
                    is Resource.Error -> {
                        // Non-fatal error for header
                    }
                    is Resource.Loading -> {}
                }
            }
        }

        // Launch reviews fetching
        viewModelScope.launch {
            userRepository.getUserReviews(id).collectLatest { reviewsResource ->
                when (reviewsResource) {
                    is Resource.Success -> {
                        val reviews = reviewsResource.data?.data?.data?.map { it.toDomainModel() }
                            ?: emptyList()
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reviews = reviews
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = reviewsResource.message
                        )
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    fun submitReview(type: String, id: String, comment: String, rating: String) {
        val reviewableId = id.toIntOrNull() ?: return
        
        // Validation
        if (comment.isBlank()) {
            _uiState.value = _uiState.value.copy(submissionError = "Comment cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, submissionError = null, submissionSuccess = false)
            
            var userId = currentUserId
            
            // Fallback for users logged in before the update
            if (userId == null && currentToken != null) {
                try {
                    val res = userRepository.getProfile(currentToken!!)
                        .first { it !is Resource.Loading }
                        
                    if (res is Resource.Success) {
                        userId = res.data?.data?.user?.id
                        userId?.let { 
                            userPreferencesManager.saveUserId(it.toString())
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            val finalUserId = userId

            if (finalUserId == null) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    submissionError = "User not logged in or missing ID."
                )
                return@launch
            }

            val finalRating = if (rating == "0" || rating.isBlank()) null else rating

            val result = playgroundRepository.addReview(
                userId = finalUserId,
                comment = comment,
                rating = finalRating,
                reviewableId = reviewableId,
                reviewableType = if (type == "player") "user" else "playground"
            )

            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        submissionSuccess = true,
                        // Optimistically adds the review to list
                        reviews = listOf(result.data) + _uiState.value.reviews
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        submissionError = result.exception.message ?: "Failed to submit review"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun resetSubmissionState() {
        _uiState.value = _uiState.value.copy(submissionSuccess = false, submissionError = null)
    }

    // Manual mappers to avoid import issues with extension functions
    private fun UserDto.toDomainModel(): User {
        return User(
            id = id,
            name = firstName + " " + lastName ?: name ?: "",
            nickName = nickName,
            email = email,
            role = role?.name ?: "player",
            image = image,
            latitude = latitude?.toDoubleOrNull(),
            longitude = longitude?.toDoubleOrNull(),
            phone = phone,
            dateOfBirth = dateOfBirth,
            gender = gender,
            balance = balance,
            currency = currency,
            selfRanking = selfRanking,
            gamesPlayed = gamesPlayed,
            reliabilityScore = reliabilityScore,
            bio = bio,
            nationality = nationality,
            location = location?.name,
            category = category?.name
        )
    }

    private fun UserReviewDto.toDomainModel(): Review {
        return Review(
            id = id,
            user = user.toDomainModel(),
            rating = rating,
            comment = comment,
            reviewType = reviewType ?: "user",
            createdAt = createdAt ?: "",
            reviewable = null
        )
    }
}
