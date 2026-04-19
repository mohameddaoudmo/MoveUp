package com.moveup.semicolonltd.presentation.reviews

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.domain.model.Review

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    type: String,
    id: String,
    onNavigateToAllReviews: (String, String) -> Unit = { _, _ -> },
    onNavigateToProfile: (Int, String, String?) -> Unit = { _, _, _ -> },
    onNavigateToPlayground: (String) -> Unit = {},
    viewModel: ReviewsViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(type, id) {
        viewModel.fetchReviews(type, id)
    }

    // Input State
    var commentText by remember { mutableStateOf("") }
    var inputRating by remember { mutableIntStateOf(0) }

    // Handle submission success
    LaunchedEffect(uiState.submissionSuccess) {
        if (uiState.submissionSuccess) {
            commentText = ""
            inputRating = 0
            // Optional: Show Toast or Snackbar here
            viewModel.resetSubmissionState()
        }
    }

    Scaffold(
        containerColor = Color(0xFFF9F9F9), // Light gray background
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Reviews",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Handle Share/Send */ }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send, // Using Send icon as placeholder
                            contentDescription = "Share",
                            modifier = Modifier.rotate(-45f) // Tilted like the screenshot
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFF9F9F9)
                )
            )
        },
        bottomBar = {
            // Fixed Submit Button at the bottom
            Button(
                onClick = { 
                    if (inputRating > 0) {
                        viewModel.submitReview(
                            type = type,
                            id = id,
                            comment = commentText,
                            rating = inputRating.toString()
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isSubmitting && commentText.isNotBlank() && inputRating > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF007AFF) // WhatsApp/Messenger Blue
                )
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Text(
                        text = if (commentText.isNotBlank() && inputRating == 0) "give a star review out of 5" else "Submit Comment",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(text = uiState.error ?: "Unknown error", color = Color.Red)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. Profile Header
                item {
                    uiState.headerData?.let { headerData ->
                        ProfileHeaderSection(headerData) {
                            if (type == "player") {
                                onNavigateToProfile(id.toIntOrNull() ?: 0, headerData.name, headerData.imageUrl)
                            } else if (type == "playground") {
                                onNavigateToPlayground(id)
                            }
                        }
                    }
                }

                // 2. Comments Title with View All
                item {
                    Row(
                       modifier = Modifier.fillMaxWidth().clickable { onNavigateToAllReviews(type, id) },
                       horizontalArrangement = Arrangement.SpaceBetween,
                       verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Comments (${uiState.reviews.size})",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black // Assuming TextDark is Color.Black or similar
                        )
                        Text(
                            text = "View All",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF007AFF) // Assuming ButtonBlue is Color(0xFF007AFF)
                        )
                    }
                }

                // 3. List of Reviews
                items(uiState.reviews.take(2)) { review ->
                    ReviewItem(review, onNavigateToProfile)
                }

                // 4. Input Section
                item {
                    LeaveCommentSection(
                        commentText = commentText,
                        onCommentChange = { commentText = it },
                        rating = inputRating,
                        onRatingChange = { inputRating = it }
                    )
                }
            }
        }
    }
}

// --- Components ---

@Composable
fun ProfileHeaderSection(headerData: ReviewHeaderData, onImageClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable { onImageClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Image Placeholder
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(headerData.imageUrl)
                .crossfade(true)
                .build(),
            placeholder = painterResource(id = R.drawable.noaviableplayground),
            error = painterResource(id = R.drawable.noaviableplayground),
            contentDescription = "Profile Pic",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color.Gray)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = headerData.name,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = headerData.subtitle,
            color = Color(0xFF2ECC71), // Green color
            fontSize = 14.sp
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        RatingBar(rating = headerData.rating.toInt(), onRatingChanged = {}, maxStars = 5)
    }
}

@Composable
fun ReviewItem(
    review: Review,
    onUserClick: (Int, String, String?) -> Unit = { _, _, _ -> }
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onUserClick(review.user.id, review.user.name, review.user.image) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(review.user.image)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.profileguest),
                error = painterResource(id = R.drawable.profileguest),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )
            
            Spacer(modifier = Modifier.width(12.dp))

            // Name & Role
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = review.user.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = review.user.location ?: "Player",
                    color = Color(0xFF2ECC71), // Green
                    fontSize = 12.sp
                )
            }

            // Stars
            RatingBar(rating = review.rating ?: 0, onRatingChanged = {})
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Comment Body
        Text(
            text = "“${review.comment ?: ""}”",
            color = Color.Gray,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.LightGray.copy(alpha = 0.3f))
    }
}

@Composable
fun LeaveCommentSection(
    commentText: String,
    onCommentChange: (String) -> Unit,
    rating: Int,
    onRatingChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Leave Comment",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            // Interactive Rating Bar
            RatingBar(
                rating = rating,
                onRatingChanged = onRatingChange,
                isInteractive = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = commentText,
            onValueChange = onCommentChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color.White, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.LightGray,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
            ),
            placeholder = {
                Text("Write your review here...", color = Color.LightGray)
            }
        )
        // Add spacing at bottom so it doesn't get hidden behind the button
        Spacer(modifier = Modifier.height(80.dp)) 
    }
}

@Composable
fun RatingBar(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    maxStars: Int = 5,
    isInteractive: Boolean = false
) {
    Row {
        for (i in 1..maxStars) {
            val isSelected = i <= rating
            val icon = if (isSelected) Icons.Filled.Star else Icons.Filled.Star
            val tint = if (isSelected) Color(0xFFFFC107) else Color(0xFFE0E0E0) // Gold vs Grey

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(20.dp)
                    .then(
                        if (isInteractive) {
                            Modifier.clickable { onRatingChanged(i) }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

// Helper to rotate the send icon
private fun Modifier.rotate(degrees: Float) = this.then(
    Modifier.graphicsLayer(rotationZ = degrees)
)

@Preview(showBackground = true)
@Composable
fun PreviewReviews() {
    // Cannot easily preview Hilt ViewModel and Domain Models without mocks
    // Just showing empty preview for now or mock if feasible.
    // Ideally use a FakeViewModel or pass state directly to a stateless component.
}
