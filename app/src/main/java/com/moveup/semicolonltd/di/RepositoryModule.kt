package com.moveup.semicolonltd.di

import com.moveup.semicolonltd.data.repository.MatchRepositoryImpl
import com.moveup.semicolonltd.data.repository.PlaygroundRepositoryImpl
import com.moveup.semicolonltd.data.repository.UserRepositoryImpl
import com.moveup.semicolonltd.data.repository.CategoryRepositoryImpl
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.UserRepository
import com.moveup.semicolonltd.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindMatchRepository(
        matchRepositoryImpl: MatchRepositoryImpl
    ): MatchRepository

    @Binds
    @Singleton
    abstract fun bindPlaygroundRepository(
        playgroundRepositoryImpl: PlaygroundRepositoryImpl
    ): PlaygroundRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        categoryRepositoryImpl: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindContactRepository(
        contactRepositoryImpl: com.moveup.semicolonltd.data.repository.ContactRepositoryImpl
    ): com.moveup.semicolonltd.domain.repository.ContactRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: com.moveup.semicolonltd.data.repository.SettingsRepositoryImpl
    ): com.moveup.semicolonltd.domain.repository.SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: com.moveup.semicolonltd.data.repository.NotificationRepositoryImpl
    ): com.moveup.semicolonltd.domain.repository.NotificationRepository
    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        walletRepositoryImpl: com.moveup.semicolonltd.data.repository.WalletRepositoryImpl
    ): com.moveup.semicolonltd.domain.repository.WalletRepository
}
