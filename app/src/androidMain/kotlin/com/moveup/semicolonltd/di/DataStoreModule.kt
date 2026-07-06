package com.moveup.semicolonltd.di

import android.content.Context
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class DataStoreModule {
    
    @Single
    fun provideUserPreferencesManager(
        context: Context
    ): UserPreferencesManager {
        return UserPreferencesManager(context)
    }
}
