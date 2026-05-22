package com.kabaddiarena.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY id DESC")
    fun getAllMatches(): Flow<List<Match>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatchById(matchId: Long): Match?

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun getMatchWithActions(matchId: Long): Flow<MatchWithActions?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match): Long

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: KabaddiAction): Long

    @Query("DELETE FROM actions WHERE id = :actionId")
    suspend fun deleteActionById(actionId: Long)

    @Query("SELECT * FROM actions WHERE matchId = :matchId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastActionForMatch(matchId: Long): KabaddiAction?

    @Query("SELECT * FROM actions WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getActionsForMatch(matchId: Long): Flow<List<KabaddiAction>>
}
