package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PlayerStats::class, LeaderboardPlayer::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "imposter_dz_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Prepopulate
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = database.gameDao()
                        val defaultPlayers = listOf(
                            LeaderboardPlayer("Mourad_Setif 💫", 450, "أسطوري 🥇"),
                            LeaderboardPlayer("Samir_Spahi 🎮", 380, "أسطوري 🥇"),
                            LeaderboardPlayer("Yacine_Setif 🔥", 320, "أسطوري 🥇"),
                            LeaderboardPlayer("Walid_Eulma ⚡", 260, "محترف 🥈"),
                            LeaderboardPlayer("Amine_Spahi 🕵️", 180, "محترف 🥈"),
                            LeaderboardPlayer("Islam_DZ 🚀", 90, "مبتدئ 🥉")
                        )
                        dao.insertLeaderboardPlayers(defaultPlayers)
                        
                        // Seed default player stats if empty
                        if (dao.getPlayerStatsSync() == null) {
                            dao.savePlayerStats(PlayerStats(id = 1, name = "اللاعب الجديد"))
                        }
                    }
                }
            }
        }
    }
}
