package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameDao: GameDao) {
    val playerStats: Flow<PlayerStats?> = gameDao.getPlayerStats()
    val leaderboard: Flow<List<LeaderboardPlayer>> = gameDao.getLeaderboard()

    suspend fun getPlayerStatsSync(): PlayerStats? {
        return gameDao.getPlayerStatsSync()
    }

    suspend fun savePlayerStats(stats: PlayerStats) {
        gameDao.savePlayerStats(stats)
    }

    suspend fun insertLeaderboardPlayers(players: List<LeaderboardPlayer>) {
        gameDao.insertLeaderboardPlayers(players)
    }

    suspend fun updateLeaderboardForPlayer(playerName: String, xp: Int, levelTitle: String) {
        // Delete any old record for the player name and insert updated
        gameDao.insertLeaderboardPlayers(
            listOf(
                LeaderboardPlayer(
                    name = playerName,
                    xp = xp,
                    levelTitle = levelTitle,
                    isLocalPlayer = true
                )
            )
        )
    }
}
