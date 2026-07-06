package com.moveup.semicolonltd.presentation.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun shimmerBrush(showShimmer: Boolean = true, targetValue: Float = 1000f): Brush {
    return if (showShimmer) {
        val shimmerColors = listOf(
            Color.LightGray.copy(alpha = 0.6f),
            Color.LightGray.copy(alpha = 0.2f),
            Color.LightGray.copy(alpha = 0.6f),
        )

        val transition = rememberInfiniteTransition(label = "shimmer")
        val translateAnimation = transition.animateFloat(
            initialValue = 0f,
            targetValue = targetValue,
            animationSpec = infiniteRepeatable(
                animation = tween(800), repeatMode = RepeatMode.Restart
            ),
            label = "shimmer"
        )

        Brush.linearGradient(
            colors = shimmerColors,
            start = Offset.Zero,
            end = Offset(x = translateAnimation.value, y = translateAnimation.value)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.Transparent),
            start = Offset.Zero,
            end = Offset.Zero
        )
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(shimmerBrush())
    )
}

// Shimmer skeleton for game cards
@Composable
fun GameCardShimmer() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White) // Mock card background
        ) {
            // Image placeholder (150.dp height)
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            
            // Content placeholder
            Column(modifier = Modifier.padding(12.dp)) {
                // Title and Price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(150.dp)
                            .height(24.dp) // Title height
                            .clip(RoundedCornerShape(4.dp))
                    )
                    ShimmerBox(
                        modifier = Modifier
                            .width(60.dp)
                            .height(24.dp) // Price height
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Info Row (Host, Location, Players)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Host
                    ShimmerBox(modifier = Modifier.size(14.dp).clip(CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    ShimmerBox(modifier = Modifier.width(60.dp).height(12.dp).clip(RoundedCornerShape(4.dp)))
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Location
                    ShimmerBox(modifier = Modifier.size(14.dp).clip(CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    ShimmerBox(modifier = Modifier.width(40.dp).height(12.dp).clip(RoundedCornerShape(4.dp)))

                    Spacer(modifier = Modifier.width(12.dp))

                    // Players
                    ShimmerBox(modifier = Modifier.size(14.dp).clip(CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    ShimmerBox(modifier = Modifier.width(30.dp).height(12.dp).clip(RoundedCornerShape(4.dp)))
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Button placeholder (Clam Spot)
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}


// Shimmer skeleton for playground carousel mimicking the new design
@Composable
fun PlaygroundCarouselShimmer() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp) // Match FeaturedListCarousel height
            .clip(PinchedShape(curveDepth = 80f)) // Applying the shape
    ) {
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 0.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEEEEEE)) // Match background
        ) {
            items(3) { // Show 3 fake items
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                ) {
                    // 1. Full Card Shimmer (mimicking the image background)
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxSize()
                    )

                    // 2. Rating Badge Placeholder (Top Right)
                    ShimmerBox(
                         modifier = Modifier
                             .align(Alignment.TopEnd)
                             .padding(top = 16.dp, end = 16.dp)
                             .width(50.dp)
                             .height(24.dp)
                             .clip(RoundedCornerShape(20.dp))
                    )

                    // 3. Bottom Content Placeholder
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 24.dp)
                    ) {
                        // Title
                        ShimmerBox(
                            modifier = Modifier
                                .width(180.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Location
                        ShimmerBox(
                            modifier = Modifier
                                .width(100.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Button/Chip
                        ShimmerBox(
                            modifier = Modifier
                                .width(60.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(4.dp)) // or circle
                        )
                    }
                }
            }
        }
    }
}

private fun PinchedShape(curveDepth: Float) = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val width = size.width
    val height = size.height

    // --- TOP EDGE ---
    moveTo(0f, 0f)
    quadraticBezierTo(
        x1 = width / 2,
        y1 = curveDepth,
        x2 = width,
        y2 = 0f
    )

    // --- BOTTOM EDGE ---
    lineTo(width, height)
    quadraticBezierTo(
        x1 = width / 2,
        y1 = height - curveDepth,
        x2 = 0f,
        y2 = height
    )

    close()
}

// Shimmer skeleton for playground cards
@Composable
fun PlaygroundCardShimmer() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp) // Match new card height
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // 1. Full Card Shimmer (mimicking the image background)
        ShimmerBox(
             modifier = Modifier.fillMaxSize()
        )

         // 2. Rating Badge Placeholder (Top Right)
        ShimmerBox(
             modifier = Modifier
                 .align(Alignment.TopEnd)
                 .padding(top = 16.dp, end = 16.dp)
                 .width(50.dp)
                 .height(24.dp)
                 .clip(RoundedCornerShape(20.dp))
        )

        // 3. Bottom Content Placeholder
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp)
        ) {
            // Title
            ShimmerBox(
                modifier = Modifier
                    .width(180.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Location
            ShimmerBox(
                modifier = Modifier
                    .width(100.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Button/Chip
            ShimmerBox(
                 modifier = Modifier
                     .width(60.dp)
                     .height(30.dp)
                     .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

// Shimmer skeleton for Sport Selection Items
@Composable
fun SportItemShimmer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Placeholder
        ShimmerBox(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Text Placeholder
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            ShimmerBox(
                modifier = Modifier
                    .width(120.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Subtitle
            ShimmerBox(
                modifier = Modifier
                    .width(80.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

// Wallet Balance Shimmer
@Composable
fun WalletBalanceShimmer() {
    Column {
        ShimmerBox(
            modifier = Modifier
                .width(100.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShimmerBox(
                    modifier = Modifier
                        .width(200.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShimmerBox(
                    modifier = Modifier
                        .width(40.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

// Transaction Item Shimmer
@Composable
fun TransactionItemShimmer() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerBox(modifier = Modifier.size(40.dp).clip(CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            ShimmerBox(modifier = Modifier.width(120.dp).height(20.dp).clip(RoundedCornerShape(4.dp)))
            Spacer(Modifier.height(4.dp))
            ShimmerBox(modifier = Modifier.width(80.dp).height(14.dp).clip(RoundedCornerShape(4.dp)))
        }
        Column(horizontalAlignment = Alignment.End) {
            ShimmerBox(modifier = Modifier.width(60.dp).height(20.dp).clip(RoundedCornerShape(4.dp)))
            Spacer(Modifier.height(4.dp))
            ShimmerBox(modifier = Modifier.width(40.dp).height(14.dp).clip(RoundedCornerShape(4.dp)))
        }
    }
}

// Comment Item Shimmer — mirrors CommentItem layout
@Composable
fun CommentItemShimmer() {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar circle
            ShimmerBox(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                // Name line
                ShimmerBox(
                    modifier = Modifier
                        .width(120.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Role line
                ShimmerBox(
                    modifier = Modifier
                        .width(70.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Comment body line
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(13.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        // Second body line (shorter)
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(13.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}
