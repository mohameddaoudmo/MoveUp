//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.pager.HorizontalPager
//import androidx.compose.foundation.pager.rememberPagerState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.LocationOn
//import androidx.compose.material.icons.filled.Star
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.geometry.Size
//import androidx.compose.ui.graphics.*
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalDensity
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.Density
//import androidx.compose.ui.unit.LayoutDirection
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.util.lerp
//import com.example.moveup.R
//import com.example.moveup.presentation.home.PlayerHomeScreen
//import kotlin.math.absoluteValue
//
//// --- 1. Custom Shape for the White Curved Header ---
//class BottomCurveShape : Shape {
//    override fun createOutline(
//        size: Size,
//        layoutDirection: LayoutDirection,
//        density: Density
//    ): Outline {
//        val path = Path().apply {
//            // Start Top-Left
//            moveTo(0f, 0f)
//            // Go to Top-Right
//            lineTo(size.width, 0f)
//            // Go to Bottom-Right
//            lineTo(size.width, size.height - 40f) // End curve slightly higher than bottom
//            // Draw the curve down to the center and up to the left
//            quadraticBezierTo(
//                size.width / 2, size.height + 40f, // Control point (pushes curve down)
//                0f, size.height - 40f // End point
//            )
//            close()
//        }
//        return Outline.Generic(path)
//    }
//}
//
//@Composable
//fun FeaturedPlaygroundsScreen() {
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(Color(0xFFF5F5F5)) // Light gray background for the bottom
//    )
//    {
//        // 2. The Carousel Layer
//        // We place this BEHIND the header so the header curves over it
//        Box(modifier = Modifier.padding(top = 80.dp)) {
//            FeaturedPlaygroundsCarousel()
//        }
//
//        // 3. The Curved Header Layer (Sits on top)
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(140.dp) // Height of the white area
//                .clip(BottomCurveShape())
//                .background(Color.White)
//        ) {
//            Text(
//                text = "Featured Playgrounds",
//                fontSize = 22.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black,
//                modifier = Modifier
//                    .align(Alignment.Center)
//                    .padding(bottom = 20.dp) // Push text up a bit
//            )
//        }
//    }
//}
//
//@Composable
//fun FeaturedPlaygroundsCarousel() {
//    val pagerState = rememberPagerState(pageCount = { 5 }, initialPage = 2)
//    val configuration = LocalConfiguration.current
//    val screenWidth = configuration.screenWidthDp.dp
//    // Card width approx 80% of screen
//    val cardWidth = screenWidth * 0.8f
//    // Padding to center the card
//    val padding = (screenWidth - cardWidth) / 2
//
//    HorizontalPager(
//        state = pagerState,
//        contentPadding = PaddingValues(horizontal = padding),
//        pageSpacing = (-20).dp, // Negative spacing to pull items closer
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(280.dp) // Height of the carousel area
//    ) { page ->
//
//        // Calculate offset relative to center
//        val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
//        val absOffset = pageOffset.absoluteValue
//
//        Box(
//            modifier = Modifier
//                .graphicsLayer {
//                    // A. Scale: Center 1.0, Sides 0.85
//                    val scale = lerp(0.85f, 1f, 1f - absOffset.coerceIn(0f, 1f))
//                    scaleX = scale
//                    scaleY = scale
//
//                    // B. Translation Y: Push sides DOWN to create the "Arch" effect
//                    // The further from center, the lower it goes
//                    translationY = lerp(0f, 100f, absOffset.coerceIn(0f, 1f))
//
//                    // C. Alpha: Fade sides slightly
//                    alpha = lerp(0.5f, 1f, 1f - absOffset.coerceIn(0f, 1f))
//
//                    // D. Rotation: Slight 3D turn
//                    rotationY = pageOffset * 15f
//                }
//                .width(cardWidth)
//                .fillMaxHeight()
//        ) {
//            PlaygroundCard()
//        }
//    }
//}
//
//@Composable
//fun PlaygroundCardItem() {
//    // Exact Colors from image
//    val PillYellow = Color(0xFFFFD54F)
//
//    Card(
//        shape = RoundedCornerShape(16.dp),
//        elevation = CardDefaults.cardElevation(8.dp),
//        modifier = Modifier.fillMaxSize()
//    ) {
//        Box(modifier = Modifier.fillMaxSize()) {
//            // 1. Image
//            Image(
//                painter = painterResource(id = R.drawable.stauduim1), // Replace with your image
//                contentDescription = null,
//                contentScale = ContentScale.Crop,
//                modifier = Modifier.fillMaxSize()
//            )
//
//            // 2. Gradient Overlay (for text readability)
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(
//                        Brush.verticalGradient(
//                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
//                            startY = 300f
//                        )
//                    )
//            )
//
//            // 3. Top Right Badge (6.1 Star)
//            Surface(
//                color = Color.White,
//                shape = RoundedCornerShape(12.dp),
//                modifier = Modifier
//                    .align(Alignment.TopEnd)
//                    .padding(16.dp)
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
//                ) {
//                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
//                    Spacer(modifier = Modifier.width(4.dp))
//                    Text("6.1", fontWeight = FontWeight.Bold, fontSize = 14.sp)
//                }
//            }
//
//            // 4. Bottom Content
//            Column(
//                modifier = Modifier
//                    .align(Alignment.BottomStart)
//                    .padding(20.dp)
//            ) {
//                Text(
//                    text = "Riverside Sports\nGround",
//                    style = MaterialTheme.typography.titleLarge.copy(
//                        fontWeight = FontWeight.ExtraBold,
//                        color = Color.White,
//                        fontSize = 24.sp,
//                        lineHeight = 28.sp
//                    )
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(16.dp))
//                    Spacer(modifier = Modifier.width(4.dp))
//                    Text("0.8 Km", color = Color.White, fontSize = 14.sp)
//                }
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                // Yellow "Grass" Pill
//                Button(
//                    onClick = {},
//                    colors = ButtonDefaults.buttonColors(containerColor = PillYellow),
//                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
//                    modifier = Modifier.height(36.dp)
//                ) {
//                    Text("Grass", color = Color.Black, fontWeight = FontWeight.Bold)
//                }
//            }
//        }
//    }
//}
//@Preview
//@Composable
//fun PlayerHomePreview() {
//    FeaturedPlaygroundsScreen()
//}
