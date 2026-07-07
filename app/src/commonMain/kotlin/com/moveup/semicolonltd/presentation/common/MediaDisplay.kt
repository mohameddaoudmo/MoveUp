package com.moveup.semicolonltd.presentation.common

import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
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
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.moveup.semicolonltd.domain.model.Media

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

@Composable
expect fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    enableZoom: Boolean = true,
    showControls: Boolean = true,
    onControllerVisibilityChanged: ((Boolean) -> Unit)? = null,
    onTap: (() -> Unit)? = null,
    onFullScreenClick: (() -> Unit)? = null
)

@Composable
fun MediaDisplay(
    media: Media?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder,
    errorRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder,
    autoPlay: Boolean = false,
    showControls: Boolean = true,
    enableZoom: Boolean = true,
    onImageClick: (() -> Unit)? = null
) {
    Box(modifier = modifier) {
        if (media != null) {
            when (media.type.lowercase()) {
                "image" -> {
                    if (enableZoom) {
                        ZoomableBox(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = media.url,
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
                        AsyncImage(
                            model = media.url,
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
                    val videoModifier = Modifier.fillMaxSize()
                    Box {
                        VideoPlayer(
                            videoUrl = media.url,
                            modifier = videoModifier,
                            autoPlay = autoPlay,
                            showControls = showControls,
                            enableZoom = true,
                            onTap = onImageClick
                        )
                    }
                }
                else -> {
                    Image(
                        painter = painterResource( placeholderRes),
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            Image(
                painter = painterResource( placeholderRes),
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun MediaDisplayFromUrl(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder,
    errorRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder
) {
    if (url != null && url.isNotBlank() && url != "http://move-up.gostcode.com/public/placeholders/user.png") {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource( placeholderRes),
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun MediaThumbnail(
    media: Media?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    videoThumbnails: org.jetbrains.compose.resources.DrawableResource = Res.drawable.videothnmbnail,
    placeholderRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder,
    errorRes: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundplaceholder
) {
    Box(modifier = modifier) {
        if (media != null) {
            when (media.type.lowercase()) {
                "image" -> {
                    AsyncImage(
                        model = media.url,
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                "video" -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource( videoThumbnails),
                            contentDescription = null,
                            contentScale = contentScale,
                            modifier = Modifier.fillMaxSize()
                        )
                        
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
                    Image(
                        painter = painterResource( placeholderRes),
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            Image(
                painter = painterResource( placeholderRes),
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
