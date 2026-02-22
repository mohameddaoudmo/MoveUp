package com.moveup.semicolonltd.data.local.dao

import androidx.room.*
import com.moveup.semicolonltd.data.local.entity.MatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY distance ASC")
    fun getAllMatches(): Flow<List<MatchEntity>>
    
    @Query("SELECT * FROM matches ORDER BY distance ASC LIMIT :limit")
    fun getNearbyMatches(limit: Int): Flow<List<MatchEntity>>
    
    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Int): MatchEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)
    
    @Delete
    suspend fun deleteMatch(match: MatchEntity)
    
    @Query("DELETE FROM matches")
    suspend fun clearAllMatches()
}
