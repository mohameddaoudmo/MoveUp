package com.moveup.semicolonltd.util

import androidx.compose.runtime.Composable

/**
 * Creates and remembers a platform-specific image picker launcher.
 * Returns a lambda that can be invoked to open the gallery/picker.
 *
 * @param onImageSelected Callback returning the selected image as a [ByteArray].
 */
@Composable
expect fun rememberImagePickerLauncher(
    onImageSelected: (ByteArray) -> Unit
): () -> Unit
