package com.moveup.semicolonltd.util

import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import androidx.compose.ui.graphics.asSkiaBitmap
import org.jetbrains.skia.Image
import org.jetbrains.skia.EncodedImageFormat
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIImage
import platform.UIKit.UIImageWriteToSavedPhotosAlbum
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIAlertActionStyleDefault
import kotlinx.coroutines.launch

actual fun openUrl(url: String) {
    val nsUrl = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(nsUrl)
}

actual fun changeAppLanguage(languageCode: String) {
    // Stub on iOS: System handles localizing standard views.
}

@OptIn(ExperimentalForeignApi::class)
actual fun saveCardToGallery(
    graphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    fileName: String,
    msgSaved: String,
    msgFailed: String,
    msgErrorFormat: String
) {
    coroutineScope.launch {
        try {
            val bitmap = graphicsLayer.toImageBitmap().asSkiaBitmap()
            val image = Image.makeFromBitmap(bitmap)
            val bytes = image.encodeToData(EncodedImageFormat.PNG)?.bytes
            if (bytes != null) {
                val nsData = bytes.usePinned { pinned ->
                    NSData.create(
                        bytes = pinned.addressOf(0),
                        length = bytes.size.toULong()
                    )
                }
                val uiImage = UIImage.imageWithData(nsData)
                if (uiImage != null) {
                    UIImageWriteToSavedPhotosAlbum(uiImage, null, null, null)
                    showIosAlert(msgSaved)
                } else {
                    showIosAlert(msgFailed)
                }
            } else {
                showIosAlert(msgFailed)
            }
        } catch (e: Exception) {
            val errorMsg = msgErrorFormat.replace("%s", e.message ?: "")
            showIosAlert(errorMsg)
            e.printStackTrace()
        }
    }
}

private fun showIosAlert(message: String) {
    val alert = UIAlertController.alertControllerWithTitle(
        title = null,
        message = message,
        preferredStyle = UIAlertControllerStyleAlert
    )
    alert.addAction(
        UIAlertAction.actionWithTitle(
            title = "OK",
            style = UIAlertActionStyleDefault,
            handler = null
        )
    )
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
    rootViewController?.presentViewController(alert, animated = true, completion = null)
}

actual fun subscribeToTopic(topic: String) {
    // Stub on iOS
}

actual fun unsubscribeFromTopic(topic: String) {
    // Stub on iOS
}
