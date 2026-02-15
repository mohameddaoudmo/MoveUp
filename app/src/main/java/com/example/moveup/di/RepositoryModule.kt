package com.example.moveup.di

import com.example.moveup.data.repository.MatchRepositoryImpl
import com.example.moveup.data.repository.PlaygroundRepositoryImpl
import com.example.moveup.data.repository.UserRepositoryImpl
import com.example.moveup.data.repository.CategoryRepositoryImpl
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.PlaygroundRepository
import com.example.moveup.domain.repository.UserRepository
import com.example.moveup.domain.repository.CategoryRepository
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
        contactRepositoryImpl: com.example.moveup.data.repository.ContactRepositoryImpl
    ): com.example.moveup.domain.repository.ContactRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: com.example.moveup.data.repository.SettingsRepositoryImpl
    ): com.example.moveup.domain.repository.SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: com.example.moveup.data.repository.NotificationRepositoryImpl
    ): com.example.moveup.domain.repository.NotificationRepository
    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        walletRepositoryImpl: com.example.moveup.data.repository.WalletRepositoryImpl
    ): com.example.moveup.domain.repository.WalletRepository
}
