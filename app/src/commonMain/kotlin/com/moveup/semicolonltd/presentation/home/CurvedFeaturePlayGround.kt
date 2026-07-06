package com.moveup.semicolonltd.presentation.home

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.moveup.semicolonltd.domain.model.Playground
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import org.jetbrains.compose.resources.stringResource




// ---------------------------------------------------------
// 1. The "Pinched" Shape (Hourglass / Inverted Curve)
// ---------------------------------------------------------
fun PinchedShape(curveDepth: Float) = GenericShape { size, _ ->
    val width = size.width
    val height = size.height

    // --- TOP EDGE ---
    // Start at Top-Left (0,0)
    moveTo(0f, 0f)

    // Curve DOWN towards the center
    quadraticBezierTo(
        x1 = width / 2,   // Center horizontal
        y1 = curveDepth,  // Center vertical (Pushed DOWN)
        x2 = width,       // End at Top-Right
        y2 = 0f
    )

    // --- BOTTOM EDGE ---
    // Draw line to Bottom-Right
    lineTo(width, height)

    // Curve UP towards the center
    quadraticBezierTo(
        x1 = width / 2,          // Center horizontal
        y1 = height - curveDepth,// Center vertical (Pushed UP)
        x2 = 0f,                 // End at Bottom-Left
        y2 = height
    )

    close()
}

// ---------------------------------------------------------
// 2. Featured List Carousel (Integration Point)
// ---------------------------------------------------------

@Composable
fun FeaturedListCarousel(
    playgrounds: List<Playground>,
    onPlaygroundClick: (String) -> Unit
) {
    // Calculate curve depth based on density for consistency
    val density = androidx.compose.ui.platform.LocalDensity.current
    val curveDepthPx = with(density) { 30.dp.toPx() }

    // Apply the visual styling to the Box container
    // DO NOT apply .clip() to LazyRow - it breaks scrolling!
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(PinchedShape(curveDepth = curveDepthPx))
            .background(Color(0xFFEEEEEE))
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(playgrounds) { playground ->
                PlaygroundCard(playground, onClick = { onPlaygroundClick(playground.id.toString()) })
            }
        }
    }
}

// ---------------------------------------------------------
// 3. Playground Card with Real Data
// ---------------------------------------------------------
@Composable
fun PlaygroundCard(item: Playground, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .clickable(onClick = onClick)
    )
    {
        // Image Placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray)
        ) {
            // Use media array if available, fallback to image field
            val firstMedia = item.media.firstOrNull()
            if (firstMedia != null) {
                com.moveup.semicolonltd.presentation.common.MediaDisplay(
                    media = firstMedia,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    enableZoom = false // CRITICAL: Disable zoom to prevent scroll conflicts!
                )
            } else {
                // Fallback to old image field for backward compatibility
                val imageUrl = if (item.image == "http://move-up.gostcode.com/public/placeholders/user.png") null else item.image
                com.moveup.semicolonltd.presentation.common.MediaDisplayFromUrl(
                    url = imageUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 300f
                        )
                    )
            )
        }

        // Rating Badge
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.label_playground_rating), // Mock rating
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Bottom Content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = item.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            
            val distanceText = item.distance?.let { String.format(stringResource(Res.string.format_distance_km), it / 1000) } ?: stringResource(Res.string.label_distance_na)
            Text(
                text = "?? $distanceText",
                color = Color.LightGray,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDC846)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(item.grassType, color = Color.Black, fontSize = 12.sp)
            }
        }
    }
}

// Preview to verify locally
@Preview(showBackground = true)
@Composable
fun PreviewPinched() {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        FeaturedListCarousel(emptyList(), {}) 
    }
}

