package com.moveup.semicolonltd.di

import okio.Path.Companion.toPath

import org.koin.core.module.Module
import org.koin.dsl.module
import com.moveup.semicolonltd.domain.repository.*

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
actual fun platformModule(): Module = module {
    single<CategoryRepository> { MockCategoryRepository() }
    single<ContactRepository> { MockContactRepository() }
    single<MatchRepository> { MockMatchRepository() }
    single<NotificationRepository> { MockNotificationRepository() }
    single<PlaygroundRepository> { MockPlaygroundRepository() }
    single<SettingsRepository> { MockSettingsRepository() }
    single<UserRepository> { MockUserRepository() }
    single<WalletRepository> { MockWalletRepository() }
    single<com.moveup.semicolonltd.util.LocationHelper> { com.moveup.semicolonltd.util.IosLocationHelper() }

    single<androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>> {
        androidx.datastore.preferences.core.PreferenceDataStoreFactory.createWithPath(
            produceFile = {
                val documentDirectory: platform.Foundation.NSURL? = platform.Foundation.NSFileManager.defaultManager.URLForDirectory(
                    directory = platform.Foundation.NSDocumentDirectory,
                    inDomain = platform.Foundation.NSUserDomainMask,
                    appropriateForURL = null,
                    create = false,
                    error = null,
                )
                val path = requireNotNull(documentDirectory).path + "/user_preferences.preferences_pb"
                path.toPath()
            }
        )
    }

    single<com.moveup.semicolonltd.data.local.UserPreferencesManager> {
        com.moveup.semicolonltd.data.local.UserPreferencesManager(get())
    }
}
