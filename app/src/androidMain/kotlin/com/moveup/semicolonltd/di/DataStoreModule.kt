package com.moveup.semicolonltd.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.moveup.semicolonltd.data.local.UserPreferencesManager
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Module
class DataStoreModule {

    @Single
    fun provideDataStore(context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Single
    fun provideUserPreferencesManager(
        dataStore: DataStore<Preferences>
    ): UserPreferencesManager {
        return UserPreferencesManager(dataStore)
    }
}
