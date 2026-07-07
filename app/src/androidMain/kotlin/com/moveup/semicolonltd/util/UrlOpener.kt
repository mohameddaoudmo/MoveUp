package com.moveup.semicolonltd.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.launch

/**
 * Holds the application context for use in non-composable KMP functions.
 * Must be initialized in Application.onCreate() or MainActivity.onCreate().
 */
object AppContextHolder {
    var appContext: Context? = null
    var activity: android.app.Activity? = null
}

actual fun openUrl(url: String) {
    val context = AppContextHolder.appContext ?: return
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        // Ignore if no app can handle this URL
    }
}

actual fun changeAppLanguage(languageCode: String) {
    val activity = AppContextHolder.activity ?: return
    try {
        val locale = java.util.Locale(languageCode)
        java.util.Locale.setDefault(locale)
        val resources = activity.resources
        val configuration = android.content.res.Configuration(resources.configuration)
        configuration.setLocale(locale)
        @Suppress("DEPRECATION")
        resources.updateConfiguration(configuration, resources.displayMetrics)
        activity.recreate()
    } catch (e: Exception) {
        // Safe fallback
    }
}

actual fun saveCardToGallery(
    graphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    fileName: String,
    msgSaved: String,
    msgFailed: String,
    msgErrorFormat: String
) {
    val context = AppContextHolder.appContext ?: return
    coroutineScope.launch {
        try {
            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/MoveUp")
            }
            
            val uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, outputStream)
                }
                android.widget.Toast.makeText(context, msgSaved, android.widget.Toast.LENGTH_LONG).show()
            } ?: run {
                android.widget.Toast.makeText(context, msgFailed, android.widget.Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            val errorMsg = msgErrorFormat.replace("%s", e.message ?: "")
            android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}

actual fun subscribeToTopic(topic: String) {
    try {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic(topic)
    } catch (e: Exception) {
        // Safe fallback
    }
}

actual fun unsubscribeFromTopic(topic: String) {
    try {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
    } catch (e: Exception) {
        // Safe fallback
    }
}
