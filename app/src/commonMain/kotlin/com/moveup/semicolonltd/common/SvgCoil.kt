package com.moveup.semicolonltd.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import coil3.compose.LocalPlatformContext
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.svg.SvgDecoder
import coil3.request.ImageRequest

@Composable
fun SvgImage(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val context = LocalPlatformContext.current

    // 1. Configure the ImageLoader to handle SVGs
    val imageLoader = ImageLoader.Builder(context)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()

    // 2. Load the image
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            
            .build(),
        imageLoader = imageLoader, // <--- Pass the specific loader here
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit, // or Crop, FillBounds, etc.
        modifier = modifier
    )
}

