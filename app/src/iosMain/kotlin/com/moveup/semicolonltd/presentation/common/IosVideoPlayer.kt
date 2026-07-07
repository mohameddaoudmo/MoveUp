package com.moveup.semicolonltd.presentation.common

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.play
import platform.AVFoundation.pause
import platform.AVKit.AVPlayerViewController
import platform.Foundation.NSURL

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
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
    val nsUrl = remember(videoUrl) { NSURL.URLWithString(videoUrl) }
    val player: AVPlayer? = remember(nsUrl) {
        if (nsUrl != null) AVPlayer(uRL = nsUrl) else null
    }

    DisposableEffect(player) {
        if (autoPlay) {
            player?.play()
        }
        onDispose {
            player?.pause()
        }
    }

    if (player != null) {
        UIKitView(
            factory = {
                val playerViewController = AVPlayerViewController()
                playerViewController.player = player
                playerViewController.showsPlaybackControls = showControls
                playerViewController.view
            },
            modifier = modifier.fillMaxSize()
        )
    }
}
