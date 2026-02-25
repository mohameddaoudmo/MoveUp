package com.moveup.semicolonltd.presentation.match_details
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Review
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.util.GlobalErrorManager
import dagger.hilt.android.lifecycle.HiltViewModel

sealed class MatchDetailsUiState {
    object Idle : MatchDetailsUiState()
    object Loading : MatchDetailsUiState()
    data class Success(
        val match: Match,
        val comments: List<Review> = emptyList(),
        val isCommentsLoading: Boolean = false,
        val commentsError: String? = null,
        val commentText: String = "",
        val isSubmittingComment: Boolean = false,
        val commentSubmissionError: String? = null,
        val chatPage: Int = 1,
        val isChatEndReached: Boolean = false,
        val isChatLoadingMore: Boolean = false
    ) : MatchDetailsUiState()
    data class Error(val message: String) : MatchDetailsUiState()
}
@HiltViewModel
class MatchDetailsViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val playgroundRepository: PlaygroundRepository,
    private val userRepository: com.moveup.semicolonltd.domain.repository.UserRepository,
    private val globalErrorManager: GlobalErrorManager,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _matchDetailsState = MutableStateFlow<MatchDetailsUiState>(MatchDetailsUiState.Idle)
    val matchDetailsState: StateFlow<MatchDetailsUiState> = _matchDetailsState.asStateFlow()

    fun loadMatchDetails(matchId: String) {
        viewModelScope.launch {
            matchRepository.getMatchById(matchId).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _matchDetailsState.value = MatchDetailsUiState.Loading
                    }
                    is Result.Success -> {
                        val match = result.data
                        val matchIdStr = match.id.toString()
                        com.moveup.semicolonltd.util.MatchChatBus.currentActiveMatchId = matchIdStr
                        fetchRatings(match)
                        _matchDetailsState.value = MatchDetailsUiState.Success(match)
                        loadComments(matchIdStr)
                        listenForRealTimeMessages(matchIdStr)
                    }
                    is Result.Error -> {
                        globalErrorManager.showApiError { loadMatchDetails(matchId) }
                        _matchDetailsState.value = MatchDetailsUiState.Error(
                            result.exception.message ?: "Failed to load match details"
                        )
                    }
                }
            }
        }
    }

    private fun listenForRealTimeMessages(matchId: String) {
        viewModelScope.launch {
            com.moveup.semicolonltd.util.MatchChatBus.newMessages.collectLatest { remoteMessage ->
                val msgMatchId = remoteMessage.data["match_id"]
                if (msgMatchId == matchId) {
                    val senderName = remoteMessage.data["user_name"] ?: "User"
                    val commentText = remoteMessage.data["review"] ?: ""
                    val senderImage = remoteMessage.data["user_image"]
                    
                    var senderRole = "Player"
                    val positionJsonString = remoteMessage.data["user_position"]
                    if (!positionJsonString.isNullOrEmpty()) {
                        try {
                            val jsonObject = org.json.JSONObject(positionJsonString)
                            senderRole = jsonObject.optString("name", "Player")
                        } catch (e: Exception) {
                            // Ignored, fallback to "Player"
                        }
                    }

                    val commentIdStr = remoteMessage.data["comment_id"]
                    val commentId = commentIdStr?.toIntOrNull() ?: System.currentTimeMillis().toInt()

                    // Mock a User and Review to append to the list locally
                    val user = com.moveup.semicolonltd.domain.model.User(
                        id = 0, name = senderName, image = senderImage, nickName = null, email = "", role = senderRole,
                        latitude = null, longitude = null, phone = null, dateOfBirth = null, gender = null, balance = null, currency = null,
                        selfRanking = null, gamesPlayed = null, reliabilityScore = null, bio = null, nationality = null, location = senderRole, category = null
                    )
                    
                    val newComment = com.moveup.semicolonltd.domain.model.Review(
                        id = commentId,
                        user = user,
                        rating = 5,
                        comment = commentText,
                        reviewType = "match",
                        createdAt = "Just now",
                        reviewable = null
                    )

                    _matchDetailsState.update { currentState ->
                        if (currentState is MatchDetailsUiState.Success) {
                            // Deduplicate by comment ID
                            val exists = currentState.comments.any { it.id == commentId }
                            if (!exists) {
                                currentState.copy(comments = listOf(newComment) + currentState.comments)
                            } else currentState
                        } else currentState
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        com.moveup.semicolonltd.util.MatchChatBus.currentActiveMatchId = null
    }

    private fun fetchRatings(match: Match) {
        viewModelScope.launch {
            // Fetch ratings for players
            val updatedPlayers = match.players.map { player ->
                async {
                    var newRating = player.averageRating
                    userRepository.getAverageRatingById(player.id).collect { resource ->
                        if (resource is Resource.Success) {
                            // Parse string "4.5" to Double
                            newRating = resource.data?.data?.toDoubleOrNull() ?: player.averageRating
                        }
                    }
                    player.copy(averageRating = newRating)
                }
            }.awaitAll()

            // Update state with new ratings
            _matchDetailsState.update { currentState ->
                if (currentState is MatchDetailsUiState.Success && currentState.match.id == match.id) {
                    currentState.copy(match = currentState.match.copy(players = updatedPlayers))
                } else {
                    currentState
                }
            }
        }
    }

    private fun loadComments(matchId: String) {
        _matchDetailsState.update { currentState ->
            if (currentState is MatchDetailsUiState.Success) {
                currentState.copy(isCommentsLoading = true, commentsError = null)
            } else currentState
        }

        viewModelScope.launch {
            playgroundRepository.getReviews(
                page = 1,
                limit = 50, // Load a good amount of recent messages
                reviewableType = "match",
                reviewableId = matchId
            ).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        _matchDetailsState.update { currentState ->
                            if (currentState is MatchDetailsUiState.Success) {
                                val pagination = result.data.pagination
                                currentState.copy(
                                    isCommentsLoading = false,
                                    comments = result.data.reviews, // newest at top
                                    chatPage = pagination.currentPage,
                                    isChatEndReached = pagination.currentPage >= pagination.totalPages
                                )
                            } else currentState
                        }
                    }
                    is Result.Error -> {
                        _matchDetailsState.update { currentState ->
                            if (currentState is MatchDetailsUiState.Success) {
                                currentState.copy(
                                    isCommentsLoading = false,
                                    commentsError = result.exception.message ?: "Failed to load comments"
                                )
                            } else currentState
                        }
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun loadMoreComments(matchId: String) {
        val currentState = _matchDetailsState.value as? MatchDetailsUiState.Success ?: return
        if (currentState.isChatLoadingMore || currentState.isChatEndReached) return

        _matchDetailsState.update {
            (it as MatchDetailsUiState.Success).copy(isChatLoadingMore = true)
        }

        viewModelScope.launch {
            val nextPage = currentState.chatPage + 1
            playgroundRepository.getReviews(
                page = nextPage,
                limit = 50,
                reviewableType = "match",
                reviewableId = matchId
            ).collectLatest { result ->
                when (result) {
                    is Result.Success -> {
                        _matchDetailsState.update { state ->
                            if (state is MatchDetailsUiState.Success) {
                                val pagination = result.data.pagination
                                // Append older comments to the bottom of the list.
                                // The new batch is older than what we have, so it goes after the current comments.
                                state.copy(
                                    isChatLoadingMore = false,
                                    comments = state.comments + result.data.reviews,
                                    chatPage = pagination.currentPage,
                                    isChatEndReached = pagination.currentPage >= pagination.totalPages
                                )
                            } else state
                        }
                    }
                    is Result.Error -> {
                        _matchDetailsState.update { state ->
                            if (state is MatchDetailsUiState.Success) {
                                state.copy(isChatLoadingMore = false)
                                // Handle error silently or log it
                            } else state
                        }
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun updateCommentText(text: String) {
        _matchDetailsState.update { currentState ->
            if (currentState is MatchDetailsUiState.Success) {
                currentState.copy(commentText = text, commentSubmissionError = null)
            } else currentState
        }
    }

    fun submitComment() {
        val currentState = _matchDetailsState.value
        if (currentState !is MatchDetailsUiState.Success) return
        
        val comment = currentState.commentText.trim()
        val matchId = currentState.match.id
        
        if (comment.isEmpty() || matchId <= 0) return
        
        _matchDetailsState.update { 
            currentState.copy(isSubmittingComment = true, commentSubmissionError = null) 
        }

        viewModelScope.launch {
            // Get user ID
            val userId = userPreferencesManager.userId.firstOrNull()?.toIntOrNull()
            
            if (userId == null) {
                _matchDetailsState.update { 
                    (it as MatchDetailsUiState.Success).copy(
                        isSubmittingComment = false, 
                        commentSubmissionError = "User not logged in."
                    ) 
                }
                return@launch
            }

            val result = playgroundRepository.addReview(
                userId = userId!!,
                comment = comment,
                rating = "5", // Optional/Dummy rating for match chat
                reviewableId = matchId, // Wait, matchId is Int
                reviewableType = "match"
            )

            when (result) {
                is Result.Success -> {
                    // Locally append the new comment and clear the text field
                    _matchDetailsState.update { state ->
                        if (state is MatchDetailsUiState.Success) {
                            val newComment = result.data
                            val exists = state.comments.any { it.id == newComment.id }
                            val updatedComments = if (!exists) {
                                listOf(newComment) + state.comments
                            } else {
                                state.comments
                            }
                            state.copy(
                                isSubmittingComment = false,
                                commentText = "",
                                comments = updatedComments
                            )
                        } else state
                    }
                }
                is Result.Error -> {
                    _matchDetailsState.update { state ->
                        if (state is MatchDetailsUiState.Success) {
                            state.copy(
                                isSubmittingComment = false,
                                commentSubmissionError = result.exception.message ?: "Failed to send message"
                            )
                        } else state
                    }
                }
                is Result.Loading -> {}
            }
        }
    }
}
