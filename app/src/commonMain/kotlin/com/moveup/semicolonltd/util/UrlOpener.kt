package com.moveup.semicolonltd.util

/** Opens a URL in the platform's default browser or web viewer. */
expect fun openUrl(url: String)

/** Changes the app's current locale / language. */
expect fun changeAppLanguage(languageCode: String)

/** Saves a GraphicsLayer as an image to the device gallery. */
expect fun saveCardToGallery(
    graphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    fileName: String,
    msgSaved: String,
    msgFailed: String,
    msgErrorFormat: String
)

fun String.formatWith(arg: Any): String {
    return this.replace("%.1f", arg.toString())
               .replace("%d", arg.toString())
               .replace("%f", arg.toString())
}

/** Subscribes to a push notification topic. */
expect fun subscribeToTopic(topic: String)

/** Unsubscribes from a push notification topic. */
expect fun unsubscribeFromTopic(topic: String)
