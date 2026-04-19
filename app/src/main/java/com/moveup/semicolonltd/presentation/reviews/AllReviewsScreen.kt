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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.semicolonltd.R
import coil.compose.rememberAsyncImagePainter

// --- Data Model for Preview (if needed) ---
// We will use existing domain.model.Review

// --- Colors ---
val RoleGreen = Color(0xFF2ECC71)
val StarGold = Color(0xFFFFC107)
val StarGrey = Color(0xFFE0E0E0)
val ButtonBlue = Color(0xFF007AFF)
val TextDark = Color(0xFF1D1D1D)
val TextGrey = Color(0xFF666666)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReviewsScreen(
    type: String,
    id: String,
    viewModel: ReviewsViewModel = hiltViewModel(),
    onNavigateToProfile: (Int, String, String?) -> Unit = { _, _, _ -> },
    onNavigateToPlayground: (String) -> Unit = {},
    onBackClick: () -> Unit
) {
    // Fetch data on enter
    LaunchedEffect(key1 = type, key2 = id) {
        viewModel.fetchReviews(type, id)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reviews = uiState.reviews

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Reviews",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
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
                    IconButton(onClick = { /* Share */ }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Share",
                            modifier = Modifier.rotate(-45f) 
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFF9F9F9)
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Profile Header
            item {
                 val headerData = uiState.headerData
                 if (headerData != null) {
                    AllReviewsProfileHeader(
                        name = headerData.name,
                        role = headerData.subtitle,
                        image = headerData.imageUrl ?: "",
                        rating = headerData.rating,
                        onNavigate = {
                            if (type == "player") {
                                onNavigateToProfile(id.toIntOrNull() ?: 0, headerData.name, headerData.imageUrl)
                            } else if (type == "playground") {
                                onNavigateToPlayground(id)
                            }
                        }
                    )
                 }
            }

            // 2. Comments Title
            item {
                Text(
                    text = "Comments (${reviews.size})",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            // 3. List of Reviews
            if (uiState.isLoading) {
                 item {
                     Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                         CircularProgressIndicator()
                     }
                 }
            } else if (reviews.isEmpty()) {
                 item {
                     Text("No reviews yet.", color = TextGrey, modifier = Modifier.padding(16.dp))
                 }
            } else {
                items(reviews) { review ->
                    AllReviewsReviewItem(review, onNavigateToProfile)
                }
            }
        }
    }
}

// --- Composable Components ---

@Composable
fun AllReviewsProfileHeader(name: String, role: String, image: String, rating: Double, onNavigate: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable { onNavigate() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Image
        if (image.isNotEmpty()) {
             coil.compose.AsyncImage(
                model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(image)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.profileofplayer),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = TextDark
        )
        Text(
            text = role,
            color = RoleGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        StarRatingBar(rating = rating.toInt(), onRatingChanged = {})
    }
}

@Composable
fun AllReviewsReviewItem(
    review: com.moveup.semicolonltd.domain.model.Review,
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
            if (!review.user.image.isNullOrEmpty()) {
                coil.compose.AsyncImage(
                    model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                        .data(review.user.image)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.profileofplayer),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))

            // Name & Role
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = review.user.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextDark
                )
                
                Text(
                    text = review.user.role ?: "User", 
                    color = RoleGreen,
                    fontSize = 12.sp
                )
            }

            // Rating Stars
            // Review.rating is Int? based on inspection
            val ratingInt = review.rating ?: 0
            StarRatingBar(rating = ratingInt, onRatingChanged = {})
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Review Text
        Text(
            text = "“${review.comment ?: ""}”",
            color = TextGrey,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color(0xFFEEEEEE))
    }
}

@Composable
fun StarRatingBar(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    maxStars: Int = 5,
    isInteractive: Boolean = false
) {
    Row {
        for (i in 1..maxStars) {
            val isSelected = i <= rating
            val tint = if (isSelected) StarGold else StarGrey
            
            Icon(
                imageVector = Icons.Filled.Star, // Using Filled for both but changing color looks cleaner like image
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(20.dp)
                    .then(
                        if (isInteractive) {
                            Modifier.clickable { onRatingChanged(i) }
                        } else Modifier
                    )
            )
        }
    }
}
