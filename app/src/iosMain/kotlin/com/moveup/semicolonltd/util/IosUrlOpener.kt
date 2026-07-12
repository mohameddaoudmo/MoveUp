package com.moveup.semicolonltd.util

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual fun openUrl(url: String) {
    val nsUrl = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(nsUrl)
}

actual fun changeAppLanguage(languageCode: String) {
    // Stub on iOS: System handles localizing standard views.
}

actual fun saveCardToGallery(
    graphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    fileName: String,
    msgSaved: String,
    msgFailed: String,
    msgErrorFormat: String
) {
    // Stub on iOS
}

actual fun subscribeToTopic(topic: String) {
    // Stub on iOS
}

actual fun unsubscribeFromTopic(topic: String) {
    // Stub on iOS
}
