package com.moveup.semicolonltd.di

import com.moveup.semicolonltd.data.repository.*
import com.moveup.semicolonltd.domain.repository.*
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class RepositoryModule {

    @Single
    fun bindUserRepository(impl: UserRepositoryImpl): UserRepository = impl

    @Single
    fun bindMatchRepository(impl: MatchRepositoryImpl): MatchRepository = impl

    @Single
    fun bindPlaygroundRepository(impl: PlaygroundRepositoryImpl): PlaygroundRepository = impl

    @Single
    fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository = impl

    @Single
    fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository = impl

    @Single
    fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository = impl

    @Single
    fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository = impl

    @Single
    fun bindWalletRepository(impl: WalletRepositoryImpl): WalletRepository = impl
}
