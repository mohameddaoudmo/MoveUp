package com.moveup.semicolonltd.di

import org.koin.core.module.Module
import org.koin.dsl.module
import com.moveup.semicolonltd.domain.repository.*

actual fun platformModule(): Module = module {
    single<CategoryRepository> { MockCategoryRepository() }
    single<ContactRepository> { MockContactRepository() }
    single<MatchRepository> { MockMatchRepository() }
    single<NotificationRepository> { MockNotificationRepository() }
    single<PlaygroundRepository> { MockPlaygroundRepository() }
    single<SettingsRepository> { MockSettingsRepository() }
    single<UserRepository> { MockUserRepository() }
    single<WalletRepository> { MockWalletRepository() }
}
