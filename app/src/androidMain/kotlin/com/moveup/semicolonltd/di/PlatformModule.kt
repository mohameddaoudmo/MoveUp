package com.moveup.semicolonltd.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.ksp.generated.module

actual fun platformModule(): Module = module {
    // Include all the existing Android Koin modules here
    includes(
        AppModule().module,
        DatabaseModule().module,
        DataStoreModule().module,
        RepositoryModule().module
    )
}
