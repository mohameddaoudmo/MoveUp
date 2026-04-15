package com.moveup.semicolonltd.presentation.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.common.SvgImage
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int,
    val backgroundColor: Color,
    val waveColor: Color,
    val titleColor: Color,
    val descColor: Color
)

@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit
) {
    // 1. Colors
    val yellowColor = Color(0xFFFFC107)
    val blueColor = Color(0xFF007AFF)
    val whiteColor = Color(0xFFFFFFFF)
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = useDarkIcons
        )
    }

    val pages = listOf(
        OnboardingPage(
            title = stringResource(R.string.title_onboarding_1),
            description = stringResource(R.string.desc_onboarding_1),
            imageRes = R.drawable.fourxfristonborading,

            backgroundColor = whiteColor,
            waveColor = blueColor,
            titleColor = Color.Black,
            descColor = Color.Gray
        ),
        OnboardingPage(
            title = stringResource(R.string.title_onboarding_2),
            description = stringResource(R.string.desc_onboarding_2),
            imageRes = R.drawable.onboradingtwofourx,
            backgroundColor = blueColor,
            waveColor = yellowColor,
            titleColor = whiteColor,
            descColor = whiteColor.copy(alpha = 0.9f)
        ),

        OnboardingPage(
            title = stringResource(R.string.title_onboarding_3),
            description = stringResource(R.string.desc_onboarding_3),
            imageRes = R.drawable.onborading311,
            backgroundColor = yellowColor,
            waveColor = whiteColor,
            titleColor = whiteColor,
            descColor = whiteColor.copy(alpha = 0.9f)
        ),

    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // 2. Animation States
    val targetPage = pages[pagerState.currentPage]

    // Smooth Color Transitions
    val animatedBgColor by animateColorAsState(targetValue = targetPage.backgroundColor, animationSpec = tween(500))
    val animatedWaveColor by animateColorAsState(targetValue = targetPage.waveColor, animationSpec = tween(500))

    // ELASTIC SPRING ANIMATION STATE
    // This controls how "wide" the bulge is.
    // Normal = 100px. Stretched = 150px.
    val bulgeWidthPx = remember { Animatable(100f * density.density) }

    // Trigger the "Elastic Bounce" whenever the page changes
    LaunchedEffect(pagerState.currentPage) {
        // 1. Stretch out fast
        bulgeWidthPx.animateTo(
            targetValue = 140f * density.density,
            animationSpec = tween(durationMillis = 150)
        )
        // 2. Snap back with a spring (bouncy)
        bulgeWidthPx.animateTo(
            targetValue = 100f * density.density,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedBgColor)
            .systemBarsPadding()
    ) {

        // 3. SINGLE PAGER (Combines Image & Text so they sync perfectly)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = true
        ) { index ->
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // TOP: Image Area (70%)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.7f)
                        .padding(top = 40.dp, bottom = 20.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
//                    SvgImage(
//                        url = "https://dev.w3.org/SVG/tools/svgweb/samples/svg-files/android.svg",
//                        modifier = Modifier.size(100.dp)
//                    )
                    Image(
                        painter = painterResource(id = pages[index].imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // BOTTOM: Text Area (30%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.3f)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = pages[index].title,
                        style = MaterialTheme.typography.displaySmall,
                        color = pages[index].titleColor,
                        lineHeight = 40.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = pages[index].description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = pages[index].descColor,
                        modifier = Modifier.fillMaxWidth(0.65f) // Wrap text before hitting the sidebar
                    )
                }
            }
        }

        // 4. THE ELASTIC SIDEBAR (Canvas Overlay)
        // The bulge width is driven by 'bulgeWidthPx.value'
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height

            // Configuration
            val buttonY = height - 150.dp.toPx() // Vertical center of the bulge
            val baseStripWidth = 20.dp.toPx()
            val currentBulgeWidth = bulgeWidthPx.value // Animated value
            val bulgeHeight = 200.dp.toPx()

            val path = Path().apply {
                moveTo(width, 0f)
                lineTo(width - baseStripWidth, 0f)
                lineTo(width - baseStripWidth, buttonY - bulgeHeight / 2)

                // Curve OUT (Top half)
                cubicTo(
                    width - baseStripWidth, buttonY - bulgeHeight / 4,
                    width - currentBulgeWidth, buttonY - bulgeHeight / 4,
                    width - currentBulgeWidth, buttonY
                )
                // Curve IN (Bottom half)
                cubicTo(
                    width - currentBulgeWidth, buttonY + bulgeHeight / 4,
                    width - baseStripWidth, buttonY + bulgeHeight / 4,
                    width - baseStripWidth, buttonY + bulgeHeight / 2
                )

                lineTo(width - baseStripWidth, height)
                lineTo(width, height)
                close()
            }
            drawPath(path = path, color = animatedWaveColor)
        }

        // 5. INDICATORS (Bottom Left)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 50.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(pages.size) { iteration ->
                val isSelected = pagerState.currentPage == iteration
                val width by animateDpAsState(if (isSelected) 30.dp else 10.dp, label = "dot")
                val color = if (isSelected) targetPage.titleColor else targetPage.titleColor.copy(alpha = 0.4f)
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        // 6. NEXT BUTTON (Inside the Elastic Bulge)
        val buttonBgColor = if (pagerState.currentPage == 2) Color.Black else whiteColor
        val iconColor = if (pagerState.currentPage == 2) whiteColor else blueColor

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 150.dp - 32.dp) // Aligns with buttonY in Canvas (150dp - half button size)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.Transparent)
                .border(1.dp,buttonBgColor ,CircleShape)
                .clickable {
                    scope.launch {
                        if (pagerState.currentPage < pages.size - 1) {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        } else {
                            onNavigateToHome()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.action_next),
                tint = buttonBgColor,
                modifier = Modifier.size(32.dp)
            )
        }

        // 7. SKIP BUTTON
        TextButton(
            onClick = onNavigateToHome,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.action_skip),
                color = if (pagerState.currentPage == 0 || pagerState.currentPage == 2) Color.Black else Color.White,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Preview
@Composable
fun OnboardingPreview() {
    OnboardingScreen(onNavigateToHome = {})
}
