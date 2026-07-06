package com.moveup.semicolonltd.di

import android.app.Application
import androidx.room.Room
import com.moveup.semicolonltd.data.local.AppDatabase
import com.moveup.semicolonltd.data.local.dao.MatchDao
import com.moveup.semicolonltd.data.local.dao.UserDao
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class DatabaseModule {

    @Single
    fun provideAppDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "moveup_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Single
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Single
    fun provideMatchDao(database: AppDatabase): MatchDao {
        return database.matchDao()
    }
}
