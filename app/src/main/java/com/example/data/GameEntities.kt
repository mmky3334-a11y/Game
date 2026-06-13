package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStats(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val xp: Int = 0,
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val gamesLost: Int = 0,
    val imposterCount: Int = 0,
    val crewmateCount: Int = 0
) {
    val levelName: String
        get() = when {
            xp < 100 -> "مبتدئ 🥉"
            xp < 300 -> "محترف 🥈"
            else -> "أسطوري 🥇"
        }
}

@Entity(tableName = "leaderboard_players")
data class LeaderboardPlayer(
    @PrimaryKey val name: String,
    val xp: Int,
    val levelTitle: String,
    val isLocalPlayer: Boolean = false
)
