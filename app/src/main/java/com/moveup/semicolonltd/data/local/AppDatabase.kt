package com.moveup.semicolonltd.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.moveup.semicolonltd.data.local.dao.MatchDao
import com.moveup.semicolonltd.data.local.dao.UserDao
import com.moveup.semicolonltd.data.local.entity.MatchEntity
import com.moveup.semicolonltd.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, MatchEntity::class],
    version = 6,  // Incremented to resolve Room schema integrity error
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
}
