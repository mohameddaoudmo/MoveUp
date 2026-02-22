package com.moveup.semicolonltd

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

import android.content.pm.PackageManager
import com.google.android.libraries.places.api.Places

@HiltAndroidApp
class MoveUpApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Places
        try {
            val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            val apiKey = appInfo.metaData.getString("com.google.android.geo.API_KEY")
            if (!apiKey.isNullOrEmpty() && !Places.isInitialized()) {
                Places.initialize(applicationContext, apiKey)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
