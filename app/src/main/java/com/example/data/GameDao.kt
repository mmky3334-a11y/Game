package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    fun getPlayerStats(): Flow<PlayerStats?>

    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    suspend fun getPlayerStatsSync(): PlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerStats(stats: PlayerStats)

    @Query("SELECT * FROM leaderboard_players ORDER BY xp DESC")
    fun getLeaderboard(): Flow<List<LeaderboardPlayer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardPlayers(players: List<LeaderboardPlayer>)

    @Query("DELETE FROM leaderboard_players WHERE name = :name")
    suspend fun deleteLeaderboardPlayer(name: String)
}
