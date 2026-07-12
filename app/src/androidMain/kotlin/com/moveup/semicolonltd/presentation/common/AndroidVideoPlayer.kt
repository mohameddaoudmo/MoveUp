package com.moveup.semicolonltd.presentation.common

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures

@OptIn(UnstableApi::class)
@Composable
actual fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier,
    autoPlay: Boolean,
    enableZoom: Boolean,
    showControls: Boolean,
    onControllerVisibilityChanged: ((Boolean) -> Unit)?,
    onTap: (() -> Unit)?,
    onFullScreenClick: (() -> Unit)?
) {
    val context = LocalContext.current
    var isFullScreen by remember { mutableStateOf(false) }
    
    val exoPlayer = remember {
        val cache = VideoCacheManager.getCache(context)
        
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
    
    LaunchedEffect(autoPlay) {
        exoPlayer.playWhenReady = autoPlay
    }
    
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    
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
                ZoomableBox(modifier = Modifier.fillMaxSize()) {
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
                }
                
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
        if (enableZoom) {
            ZoomableBox(
                modifier = modifier,
                onTap = onTap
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
