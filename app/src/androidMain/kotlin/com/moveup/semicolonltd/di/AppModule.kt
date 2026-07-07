package com.moveup.semicolonltd.di

import android.content.Context
import com.moveup.semicolonltd.util.LocationHelper
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class AppModule {

    @Single
    fun provideLocationHelper(
        context: Context
    ): LocationHelper {
        return com.moveup.semicolonltd.util.AndroidLocationHelper(context)
    }
}
