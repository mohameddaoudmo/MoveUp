package com.example.moveup.presentation.common

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.moveup.R
import com.example.moveup.domain.model.Media

/**
 * Video player composable using ExoPlayer with caching support and fullscreen
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    onFullScreenClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isFullScreen by remember { mutableStateOf(false) }
    
    val exoPlayer = remember {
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
                playWhenReady = false // Don't autoplay
                repeatMode = Player.REPEAT_MODE_OFF
            }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    
    // Show fullscreen dialog if enabled
    if (isFullScreen) {
        androidx.compose.ui.window.Dialog(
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
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            controllerShowTimeoutMs = 3000
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                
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
        // Show inline player ONLY when not in fullscreen
        // This forces re-creation/re-attachment when returning from fullscreen
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                controllerShowTimeoutMs = 3000
                
                // Add fullscreen button listener
                setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                    // Controller visibility changed
                })
                
                // Enable fullscreen button
                setShowNextButton(false)
                setShowPreviousButton(false)
                
                // Listen for fullscreen button clicks
                setFullscreenButtonClickListener { fullScreenRequested ->
                    if (fullScreenRequested) {
                        // User clicked fullscreen
                        onFullScreenClick?.invoke() ?: run {
                            // Use built-in fullscreen - set state directly
                            isFullScreen = true
                        }
                    }
                }
            }
        },
        update = { playerView ->
            playerView.player = exoPlayer
        },
        modifier = modifier
    )
}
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
    onImageClick: (() -> Unit)? = null
) {
    Box(modifier = modifier) {
        if (media != null) {
            when (media.type.lowercase()) {
                "image" -> {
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
                "video" -> {
                    // Play actual video using ExoPlayer
                    VideoPlayer(
                        videoUrl = media.url,
                        modifier = Modifier.fillMaxSize()
                    )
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
                            painter = painterResource(id = placeholderRes),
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
