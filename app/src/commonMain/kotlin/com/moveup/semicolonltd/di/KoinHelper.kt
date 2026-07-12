package com.moveup.semicolonltd.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.ksp.generated.module
import org.koin.ksp.generated.defaultModule

expect fun platformModule(): Module

private var koinAlreadyInitialized = false

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (koinAlreadyInitialized) return
    koinAlreadyInitialized = true
    startKoin {
        appDeclaration()
        modules(
            platformModule(),
            NetworkModule().module,
            RepositoryModule().module,
            defaultModule
        )
    }
}
