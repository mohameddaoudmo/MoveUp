package com.moveup.semicolonltd.presentation.common

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.moveup.semicolonltd.domain.model.Media
import kotlinx.coroutines.launch

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FullScreenMediaViewer(
    mediaList: List<Media>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        // Pager state for swipeable media
        val pagerState = rememberPagerState(
            initialPage = initialIndex,
            pageCount = { mediaList.size }
        )
        
        // Coroutine scope for animations
        val scope = rememberCoroutineScope()
        
        // Track zoom/pan per page
        val scaleStates = remember { mutableStateMapOf<Int, Float>() }
        val offsetStates = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Offset>() }
        val controlsVisibilityStates = remember { mutableStateMapOf<Int, Boolean>() }
        
        // Get current page states
        val currentPage = pagerState.currentPage
        val scale = scaleStates[currentPage] ?: 1f
        // Used to disable scroll only when zoomed in
        val userScrollEnabled = scale <= 1f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // HorizontalPager for swipeable media
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                userScrollEnabled = userScrollEnabled 
            ) { page ->
                val pageScale = scaleStates[page] ?: 1f
                val pageOffset = offsetStates[page] ?: androidx.compose.ui.geometry.Offset.Zero
                val mediaItem = mediaList.getOrNull(page)
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = maxOf(1f, minOf(pageScale * zoom, 5f))
                                scaleStates[page] = newScale
                                
                                val maxX = (size.width * (newScale - 1)) / 2
                                val maxY = (size.height * (newScale - 1)) / 2
                                val newOffset = pageOffset + pan
                                offsetStates[page] = androidx.compose.ui.geometry.Offset(
                                    x = newOffset.x.coerceIn(-maxX, maxX),
                                    y = newOffset.y.coerceIn(-maxY, maxY)
                                )
                            }
                        }
                        .pointerInput(page) {
                             detectTapGestures(
                                 onTap = { 
                                     if (mediaItem?.type == "video") {
                                         val current = controlsVisibilityStates[page] ?: true
                                         controlsVisibilityStates[page] = !current
                                     }
                                 }
                             )
                        }
                        .graphicsLayer(
                            scaleX = pageScale,
                            scaleY = pageScale,
                            translationX = pageOffset.x,
                            translationY = pageOffset.y
                        )
                ) {
                    if (mediaItem != null) {
                         if (mediaItem.type == "video") {
                             // Pass autoPlay=true if it's the current page, else false
                             val isCurrentPage = page == currentPage
                             val controlsVisible = controlsVisibilityStates[page] ?: true
                             
                             Box {
                                 VideoPlayer(
                                     videoUrl = mediaItem.url,
                                     modifier = Modifier.fillMaxSize(),
                                     autoPlay = isCurrentPage,
                                     enableZoom = false, // We handle zoom in the parent Box
                                     showControls = controlsVisible,
                                     onControllerVisibilityChanged = { visible ->
                                         controlsVisibilityStates[page] = visible
                                     }
                                 )
                             }
                         } else {
                             AsyncImage(
                                model = mediaItem.url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                         }
                    }
                }
            }
            
            // Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .statusBarsPadding()
                    .zIndex(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
            
            // Thumbnail Slider at Bottom
            if (mediaList.size > 1) {
                BoxWithConstraints(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    val thumbnailScrollState = rememberScrollState()
                    val density = LocalDensity.current
                    
                    // Auto-scroll thumbnail to center on current page
                    LaunchedEffect(currentPage) {
                        val screenWidth = constraints.maxWidth.toFloat()
                        val thumbnailWidth = with(density) { (60.dp + 12.dp).toPx() } // thumbnail size + spacing
                        val targetScroll = (currentPage * thumbnailWidth - screenWidth / 2 + thumbnailWidth / 2).toInt()
                        thumbnailScrollState.animateScrollTo(targetScroll.coerceAtLeast(0))
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(thumbnailScrollState)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 24.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        mediaList.forEachIndexed { index, mediaItem ->
                            val isSelected = index == currentPage
                            
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) Color(0xFF007AFF) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(Color.DarkGray)
                                    .clickable {
                                        // Reset zoom when clicking thumbnail
                                        scaleStates[index] = 1f
                                        offsetStates[index] = androidx.compose.ui.geometry.Offset.Zero
                                        scope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                            ) {
                                MediaThumbnail(
                                    media = mediaItem,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MediaGallerySection(
    media: Media?,
    itemId: String,
    allMedia: List<Media> = emptyList(),
    onMediaClick: () -> Unit = {},
    onThumbnailClick: (Int, Media) -> Unit = { _, _ -> }
) {
    
    Column {
        // Main Media Display
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(280.dp) // Increased height for better video controls visibility
            .padding(16.dp)) {
                
            val sharedTransitionScope = LocalSharedTransitionScope.current
            val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current

            if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                with(sharedTransitionScope) {
                     Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .sharedElement(
                                rememberSharedContentState(key = "game_image_$itemId"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = { _, _ ->
                                    androidx.compose.animation.core.tween(300)
                                }
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black) // Changed to Black for better video viewing experience
                            // Removed .clickable to allow video controls to work
                    ) {
                        MediaDisplay(
                            media = media,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            autoPlay = true, // Enable auto-play for main box
                            showControls = false, // Disable controls in main box to allow zoom/click
                            onImageClick = { if (media?.type == "image") onMediaClick() }
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxSize()
                    // Removed .clickable to allow video controls to work
                ) {
       
                    MediaDisplay(
                        media = media,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        autoPlay = true, // Enable auto-play for main box
                        showControls = false, // Disable controls in main box to allow zoom/click
                        onImageClick = { if (media?.type == "image") onMediaClick() }
                    )
                }
            }
        }

        // Thumbnails Row for all media
        if (allMedia.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                allMedia.forEachIndexed { index, mediaItem ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                            .clickable { onThumbnailClick(index, mediaItem) }
                    ) {
                        // Show thumbnail preview, not full video player
                        MediaThumbnail(
                            media = mediaItem,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

