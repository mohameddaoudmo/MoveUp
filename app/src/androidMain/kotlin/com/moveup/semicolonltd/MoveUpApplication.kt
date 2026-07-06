package com.moveup.semicolonltd

import android.app.Application
import android.content.pm.PackageManager
import com.google.android.libraries.places.api.Places
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.ksp.generated.*

class MoveUpApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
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

        // Initialize Koin
        startKoin {
            androidLogger()
            androidContext(this@MoveUpApplication)
            modules(
                com.moveup.semicolonltd.di.AppModule().module,
                com.moveup.semicolonltd.di.DataStoreModule().module,
                com.moveup.semicolonltd.di.DatabaseModule().module,
                com.moveup.semicolonltd.di.NetworkModule().module,
                com.moveup.semicolonltd.di.RepositoryModule().module
            )
        }
    }
}
