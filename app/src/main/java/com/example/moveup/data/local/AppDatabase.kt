package com.example.moveup.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.moveup.data.local.dao.MatchDao
import com.example.moveup.data.local.dao.UserDao
import com.example.moveup.data.local.entity.MatchEntity
import com.example.moveup.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, MatchEntity::class],
    version = 5,  // Incremented to include UserEntity location fields
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
}
