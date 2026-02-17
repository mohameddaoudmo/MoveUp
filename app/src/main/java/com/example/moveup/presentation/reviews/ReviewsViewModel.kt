package com.example.moveup.presentation.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moveup.core.util.Resource
import com.example.moveup.data.remote.dto.UserDto
import com.example.moveup.data.remote.dto.UserReviewDto
import com.example.moveup.domain.model.Review
import com.example.moveup.domain.model.User
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.Result
import com.example.moveup.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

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
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewsUiState())
    val uiState: StateFlow<ReviewsUiState> = _uiState.asStateFlow()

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
            
            // Hardcoded User ID for demo/testing as auth is not fully integrated in this snippet
            val currentUserId = 20 

            val result = playgroundRepository.addReview(
                userId = currentUserId,
                comment = comment,
                rating = rating,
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
