package com.moveup.semicolonltd.presentation.common

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.domain.model.Media

/**
 * Video player composable using ExoPlayer with caching support and fullscreen
 */
/**
 * Wrapper for zoomable content
 */
@Composable
fun ZoomableBox(
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(0.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = maxOf(1f, minOf(scale * zoom, 5f))
                    
                    val maxX = (size.width * (scale - 1)) / 2
                    val maxY = (size.height * (scale - 1)) / 2
                    
                    val newOffset = offset + pan
                    offset = androidx.compose.ui.geometry.Offset(
                        x = newOffset.x.coerceIn(-maxX, maxX),
                        y = newOffset.y.coerceIn(-maxY, maxY)
                    )
                }
            }
            .then(if (onTap != null) {
                Modifier.pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onTap() }
                    )
                }
            } else Modifier)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            content()
        }
    }
}

/**
 * Video player composable using ExoPlayer with caching support and fullscreen
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    enableZoom: Boolean = true,
    showControls: Boolean = true,
    onControllerVisibilityChanged: ((Boolean) -> Unit)? = null,
    onTap: (() -> Unit)? = null, // Added param
    onFullScreenClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isFullScreen by remember { mutableStateOf(false) }
    
    val exoPlayer = remember {
        // ... (cache logic same)
        // Use shared cache manager instead of creating new instance
        val cache = VideoCacheManager.getCache(context)
        
        // Create cached data source factory
        val cacheDataSourceFactory = androidx.media3.datasource.cache.CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(
                androidx.media3.datasource.DefaultHttpDataSource.Factory()
                    .setUserAgent("MoveUp-Player")
            )
            .setFlags(androidx.media3.datasource.cache.CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(
                androidx.media3.exoplayer.source.DefaultMediaSourceFactory(cacheDataSourceFactory)
            )
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                playWhenReady = autoPlay
                repeatMode = Player.REPEAT_MODE_OFF
            }
    }
    
    // Update playWhenReady if autoPlay changes
    LaunchedEffect(autoPlay) {
        exoPlayer.playWhenReady = autoPlay
    }
    
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    
    // Show fullscreen dialog if enabled
    if (isFullScreen) {
        androidx.compose.ui.window.Dialog(
             // ... (dialog logic same)
            onDismissRequest = { isFullScreen = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                 // In internal fullscreen, force controls? Or respect param? 
                 // Respect param mostly, but usually internal fullscreen needs controls.
                 // For now, simple pass through logic.
                ZoomableBox(modifier = Modifier.fillMaxSize()) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true // Always controls in internal fullscreen
                                controllerShowTimeoutMs = 3000
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                // Close button
                 IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .zIndex(1f)
                ) {
                     Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    } else {
        // Inline player
        if (enableZoom) {
            ZoomableBox(
                modifier = modifier,
                onTap = onTap // Pass tap handler
            ) {
                 PlayerViewContainer(exoPlayer, showControls, onControllerVisibilityChanged, onFullScreenClick) { isFullScreen = true }
            }
        } else {
             Box(
                modifier = modifier.then(
                    if (onTap != null) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(onTap = { onTap() })
                        }
                    } else Modifier
                )
             ) {
                 PlayerViewContainer(exoPlayer, showControls, onControllerVisibilityChanged, onFullScreenClick) { isFullScreen = true }
             }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerViewContainer(
    exoPlayer: ExoPlayer,
    showControls: Boolean,
    onControllerVisibilityChanged: ((Boolean) -> Unit)?,
    onFullScreenClick: (() -> Unit)?,
    onInternalFullScreen: () -> Unit
) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                useController = showControls
                controllerShowTimeoutMs = 3000
                
                setShowNextButton(false)
                setShowPreviousButton(false)
                
                setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                    onControllerVisibilityChanged?.invoke(visibility == android.view.View.VISIBLE)
                })
                
                setFullscreenButtonClickListener { fullScreenRequested ->
                    if (fullScreenRequested) {
                        onFullScreenClick?.invoke() ?: onInternalFullScreen()
                    }
                }
            }
        },
        update = { playerView ->
            playerView.player = exoPlayer
            playerView.useController = showControls
        },
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * Composable that displays media (image or video) based on the media type
 * For videos, uses ExoPlayer for playback
 */
@Composable
fun MediaDisplay(
    media: Media?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderRes: Int = R.drawable.playgroundplaceholder,
    errorRes: Int = R.drawable.playgroundplaceholder,
    autoPlay: Boolean = false,
    showControls: Boolean = true,
    enableZoom: Boolean = true, // NEW: Control zoom gestures
    onImageClick: (() -> Unit)? = null
) {
    Box(modifier = modifier) {
        if (media != null) {
            when (media.type.lowercase()) {
                "image" -> {
                    if (enableZoom) {
                        ZoomableBox(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(media.url)
                                    .crossfade(true)
                                    .placeholder(placeholderRes)
                                    .error(errorRes)
                                    .build(),
                                contentDescription = null,
                                contentScale = contentScale,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (onImageClick != null) {
                                            Modifier.clickable { onImageClick() }
                                        } else Modifier
                                    )
                            )
                        }
                    } else {
                        // No zoom - direct image for carousels/lists
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(media.url)
                                .crossfade(true)
                                .placeholder(placeholderRes)
                                .error(errorRes)
                                .build(),
                            contentDescription = null,
                            contentScale = contentScale,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (onImageClick != null) {
                                        Modifier.clickable { onImageClick() }
                                    } else Modifier
                                )
                        )
                    }
                }
                "video" -> {
                    // Play actual video using ExoPlayer
                    // If controls are hidden, we wrap in a clickable box to handle 'click' (e.g. to open fullscreen)
                    // and allow ZoomableBox to handle gestures
                    val videoModifier = Modifier.fillMaxSize()

                    Box {
                        VideoPlayer(
                            videoUrl = media.url,
                            modifier = videoModifier,
                            autoPlay = autoPlay,
                            showControls = showControls,
                            enableZoom = true, // Always enable internal zoom container
                            onTap = onImageClick // Pass click action to player tap detection
                        )
                    }
                }
                else -> {
                    // Unknown type, show placeholder
                    Image(
                        painter = painterResource(id = placeholderRes),
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            // No media, show placeholder
            Image(
                painter = painterResource(id = placeholderRes),
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Displays media from a URL string (for backward compatibility)
 */
@Composable
fun MediaDisplayFromUrl(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderRes: Int = R.drawable.playgroundplaceholder,
    errorRes: Int = R.drawable.playgroundplaceholder
) {
    if (url != null && url.isNotBlank() && url != "http://move-up.gostcode.com/public/placeholders/user.png") {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .crossfade(true)
                .placeholder(placeholderRes)
                .error(errorRes)
                .build(),
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = placeholderRes),
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

/**
 * Displays media thumbnail (for thumbnails/previews)
 * Shows static preview with play icon for videos instead of full player
 */

@Composable
fun MediaThumbnail(
    media: Media?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    videoThumbnails: Int = R.drawable.videothnmbnail,

    placeholderRes: Int = R.drawable.playgroundplaceholder,
    errorRes: Int = R.drawable.playgroundplaceholder
) {
    Box(modifier = modifier) {
        if (media != null) {
            when (media.type.lowercase()) {
                "image" -> {
                    // Show image normally
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(media.url)
                            .crossfade(true)
                            .placeholder(placeholderRes)
                            .error(errorRes)
                            .build(),
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                "video" -> {
                    // Show placeholder with play icon for video thumbnail
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Background - use placeholder or try to load video thumbnail
                        Image(
                            painter = painterResource(id = videoThumbnails),
                            contentDescription = null,
                            contentScale = contentScale,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Play icon overlay
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                else -> {
                    // Unknown type, show placeholder
                    Image(
                        painter = painterResource(id = placeholderRes),
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            // No media, show placeholder
            Image(
                painter = painterResource(id = placeholderRes),
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
