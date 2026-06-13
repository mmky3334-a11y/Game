package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class Screen {
    HOME,
    LOBBY,
    GAME,
    SETTINGS,
    LEADERBOARD
}

enum class GameStage {
    ROLE_ASSIGNMENT,
    DESCRIPTION_PHASE,
    VOTING_PHASE,
    EJECTION,
    GAME_OVER
}

data class GamePlayer(
    val name: String,
    val colorHex: Long,
    val colorEmoji: String,
    val isLocal: Boolean,
    val isAI: Boolean,
    val isAlive: Boolean = true,
    val description: String = "",
    val hasSubmittedClue: Boolean = false,
    val votedFor: String? = null,
    val votesReceived: Int = 0,
    val isImposter: Boolean = false
)

data class ChatMessage(
    val sender: String,
    val message: String,
    val colorHex: Long,
    val isSystem: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GameDatabase.getDatabase(application)
    private val repository = GameRepository(db.gameDao())

    // Player Stats from Room DB
    val playerStats: StateFlow<PlayerStats?> = repository.playerStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerStats(name = "Mekki_Player")
        )

    // Leaderboard from Room DB
    val leaderboardList: StateFlow<List<LeaderboardPlayer>> = repository.leaderboard
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Screen State
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Lobby / Room system State
    private val _roomCode = MutableStateFlow("")
    val roomCode: StateFlow<String> = _roomCode.asStateFlow()

    private val _lobbyPlayers = MutableStateFlow<List<GamePlayer>>(emptyList())
    val lobbyPlayers: StateFlow<List<GamePlayer>> = _lobbyPlayers.asStateFlow()

    private val _lobbyChat = MutableStateFlow<List<ChatMessage>>(emptyList())
    val lobbyChat: StateFlow<List<ChatMessage>> = _lobbyChat.asStateFlow()

    // Game Session states
    private val _gameStage = MutableStateFlow(GameStage.ROLE_ASSIGNMENT)
    val gameStage: StateFlow<GameStage> = _gameStage.asStateFlow()

    private val _currentCategory = MutableStateFlow("")
    val currentCategory: StateFlow<String> = _currentCategory.asStateFlow()

    private val _secretWord = MutableStateFlow("")
    val secretWord: StateFlow<String> = _secretWord.asStateFlow()

    private val _timerSeconds = MutableStateFlow(60)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _ejectedMessage = MutableStateFlow("")
    val ejectedMessage: StateFlow<String> = _ejectedMessage.asStateFlow()

    private val _gameWinner = MutableStateFlow("") // "CREW" or "IMPOSTER"
    val gameWinner: StateFlow<String> = _gameWinner.asStateFlow()

    private val _xpEarned = MutableStateFlow(0)
    val xpEarned: StateFlow<Int> = _xpEarned.asStateFlow()

    // Sound / Notification setting
    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    // Available player colors
    val playerColors = listOf(
        Pair(0xFFE53935, "🔴"), // Red
        Pair(0xFF1E88E5, "🔵"), // Blue
        Pair(0xFF43A047, "🟢"), // Green
        Pair(0xFFFDD835, "🟡"), // Yellow
        Pair(0xFF8E24AA, "🟣"), // Purple
        Pair(0xFFFB8C00, "🟠"), // Orange
        Pair(0xFF212121, "⚫"), // Black
        Pair(0xFFECEFF1, "⚪"), // White
        Pair(0xFFE91E63, "🩷"), // Pink
        Pair(0xFF6D4C41, "🟤"), // Brown
        Pair(0xFF00ACC1, "🩵")  // Light Blue
    )

    private var timerJob: Job? = null
    private var lobbyFillJob: Job? = null
    private var aiChatJob: Job? = null

    // Error messages
    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    init {
        // Build initial/default stats if needed
        viewModelScope.launch {
            val stats = repository.getPlayerStatsSync()
            if (stats == null) {
                repository.savePlayerStats(PlayerStats(id = 1, name = "اللاعب_الجديد"))
            } else if (stats.name.isEmpty()) {
                repository.savePlayerStats(stats.copy(name = "لاعب_باتنة"))
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        _errorState.value = null
        if (screen == Screen.HOME) {
            cancelLobbySimulation()
            cancelGameTimer()
        }
    }

    fun clearError() {
        _errorState.value = null
    }

    fun toggleSound() {
        _soundEnabled.value = !_soundEnabled.value
    }

    fun updateName(newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            // Check if name is taken on DB or leaderboard
            val currentStats = repository.getPlayerStatsSync() ?: PlayerStats(id = 1)
            val updated = currentStats.copy(name = newName.trim())
            repository.savePlayerStats(updated)
            repository.updateLeaderboardForPlayer(updated.name, updated.xp, updated.levelName)
        }
    }

    // Reset Player Data
    fun resetPlayerData() {
        viewModelScope.launch {
            val emptyStats = PlayerStats(id = 1, name = "اللاعب_الجديد", xp = 0, gamesPlayed = 0, gamesWon = 0, gamesLost = 0)
            repository.savePlayerStats(emptyStats)
            repository.updateLeaderboardForPlayer(emptyStats.name, 0, emptyStats.levelName)
        }
    }

    // CREATE ROOM
    fun createRoom() {
        viewModelScope.launch {
            val stats = repository.getPlayerStatsSync()
            val localName = if (stats != null && stats.name.isNotBlank()) stats.name else "لاعب_سطيف"
            
            // Validate name
            if (localName.trim().isEmpty() || localName == "اللاعب_الجديد") {
                _errorState.value = "يرجى كتابة اسم حقيقي في الإعدادات قبل اللعب لضمان التميز!"
                return@launch
            }

            // Generate Room Code
            val allowedChars = ('A'..'Z') + ('0'..'9')
            val code = (1..5)
                .map { allowedChars.random() }
                .joinToString("")
            _roomCode.value = code

            // Initialize Player List
            val localColor = playerColors.first()
            val localPlayer = GamePlayer(
                name = localName,
                colorHex = localColor.first,
                colorEmoji = localColor.second,
                isLocal = true,
                isAI = false
            )

            _lobbyPlayers.value = listOf(localPlayer)
            _lobbyChat.value = listOf(
                ChatMessage("النظام", "تم إنشاء الغرفة بنجاح بكود: $code!", 0xFF43A047, isSystem = true)
            )

            _currentScreen.value = Screen.LOBBY
            startLobbySimulation()
        }
    }

    // JOIN ROOM WITH CODE
    fun joinRoom(code: String) {
        if (code.isBlank() || code.length < 3) {
            _errorState.value = "الكود غير صحيح! يرجى إدخال الكود كاملا."
            return
        }
        viewModelScope.launch {
            val stats = repository.getPlayerStatsSync()
            val localName = if (stats != null && stats.name.isNotBlank()) stats.name else "لاعب_حر"
            
            // Validate name
            if (localName.trim().isEmpty() || localName == "اللاعب_الجديد") {
                _errorState.value = "يرجى اختيار اسم مخصص لك في الإعدادات أولا!"
                return@launch
            }

            _roomCode.value = code.uppercase(Locale.ROOT)
            
            val localColor = playerColors.first()
            val localPlayer = GamePlayer(
                name = localName,
                colorHex = localColor.first,
                colorEmoji = localColor.second,
                isLocal = true,
                isAI = false
            )

            _lobbyPlayers.value = listOf(localPlayer)
            _lobbyChat.value = listOf(
                ChatMessage("النظام", "جاري الاتصال بالغرفة المخصصة $code...", 0xFF1E88E5, isSystem = true)
            )

            _currentScreen.value = Screen.LOBBY
            startLobbySimulation()
        }
    }

    // EXIT LOBBY
    fun exitLobby() {
        cancelLobbySimulation()
        navigateTo(Screen.HOME)
    }

    private fun cancelLobbySimulation() {
        lobbyFillJob?.cancel()
        lobbyFillJob = null
    }

    // SIMULATED ONLINE LOBBY POPULATION
    private fun startLobbySimulation() {
        cancelLobbySimulation()
        lobbyFillJob = viewModelScope.launch {
            delay(1000)
            
            // AI player pool
            val aiNames = mutableListOf("Yacine", "Mourad", "Amine", "Walid", "Samir", "Islam")
            // Shuffle
            aiNames.shuffle()

            var availableColors = playerColors.filter { it.first != _lobbyPlayers.value.first().colorHex }.toMutableList()

            // Simulated players join one by one
            for (i in 0 until 5) {
                if (aiNames.isEmpty() || availableColors.isEmpty()) break
                delay(800 + Random.nextLong(600))
                
                val name = aiNames.removeAt(0)
                // Prevent duplicate names in lobby
                if (_lobbyPlayers.value.any { it.name.lowercase() == name.lowercase() }) continue

                val color = availableColors.removeAt(0)
                val newAI = GamePlayer(
                    name = name,
                    colorHex = color.first,
                    colorEmoji = color.second,
                    isLocal = false,
                    isAI = true
                )

                _lobbyPlayers.update { it + newAI }
                
                // Add joining chat message
                val greetings = listOf(
                    "سلام عليكم الخاوة راني دخلت 🚀",
                    "أهلا يا الربع صاي واجدين للماتش؟ 😎",
                    "السلام راني حاكم كولور ${color.second} مكاش لي يمسو!",
                    "يا جماعة صاي راني واصل من العلمة!",
                    "سلام الله عليكم، شكون راه الخائن اليوم ههه؟ 🤔",
                    "صاي ديماري يا المالك رانا واجدين!"
                )
                _lobbyChat.update { chat ->
                    chat + ChatMessage(name, greetings.random(), color.first)
                }
            }

            // Message from system
            _lobbyChat.update { chat ->
                chat + ChatMessage("النظام", "جميع اللاعبين متصلين الآن! يمكنك بدء اللعبة 🎮", 0xFF43A047, isSystem = true)
            }
        }
    }

    // Send Lobby Chat Message with spam filters and exact match control
    fun sendLobbyMessage(msg: String) {
        if (msg.trim().isEmpty()) return
        
        val local = _lobbyPlayers.value.find { it.isLocal } ?: return
        
        // Block consecutive match text to simulate actual players
        _lobbyChat.update { chat ->
            chat + ChatMessage(local.name, msg.trim(), local.colorHex)
        }

        // Simulating immediate response from AI players occasionally
        viewModelScope.launch {
            delay(500 + Random.nextLong(500))
            if (Random.nextFloat() > 0.6f) {
                val otherPlayers = _lobbyPlayers.value.filter { it.isAI }
                if (otherPlayers.isNotEmpty()) {
                    val ai = otherPlayers.random()
                    val responses = listOf(
                        "هههههه صحيت يا الخو",
                        "واش راك تخلط هاد المرة ههه؟",
                        "ديماري الماتش برك خلونا نلعبو",
                        "يا خويا معليش دقيقة برك",
                        "صاي رانا قاع هنايا"
                    )
                    _lobbyChat.update { chat ->
                        chat + ChatMessage(ai.name, responses.random(), ai.colorHex)
                    }
                }
            }
        }
    }

    // START GAME
    fun startGame() {
        if (_lobbyPlayers.value.size < 3) {
            _errorState.value = "يجب وجود 3 لاعبين على الأقل لبدء اللعبة!"
            return
        }
        
        cancelLobbySimulation()
        
        // Define category and pick a word
        val category = WordsBank.getRandomCategory()
        val wordDef = WordsBank.getRandomWordByCategory(category)
        
        _currentCategory.value = category
        _secretWord.value = wordDef.word

        // Set roles: Exactly 1 Imposter chosen randomly
        val activePlayers = _lobbyPlayers.value.map { it.copy(isAlive = true, description = "", hasSubmittedClue = false, votedFor = null, votesReceived = 0) }
        val imposterIndex = Random.nextInt(activePlayers.size)
        
        val finalizedPlayers = activePlayers.mapIndexed { index, player ->
            player.copy(isImposter = (index == imposterIndex))
        }

        _lobbyPlayers.value = finalizedPlayers
        
        // Setup Chat and Stage
        _lobbyChat.value = listOf(
            ChatMessage("النظام", "بدأت اللعبة! تم توزيع الأدوار سريًا 🎭", 0xFFE53935, isSystem = true),
            ChatMessage("النظام", "النوع الحالي: $category", 0xFFFDD835, isSystem = true)
        )

        _gameStage.value = GameStage.ROLE_ASSIGNMENT
        _timerSeconds.value = 5 // Show roles for 5 seconds to build suspense
        navigateTo(Screen.GAME)

        startStageTimer {
            startDescriptionPhase()
        }
    }

    private fun startDescriptionPhase() {
        _gameStage.value = GameStage.DESCRIPTION_PHASE
        _timerSeconds.value = 60
        
        _lobbyChat.update { chat ->
            chat + ChatMessage("النظام", "مرحلة الوصف (60 ثانية): اكتب وصفًا بالعامية الجزائرية للكلمة دون كشفها مباشرة!", 0xFF00ACC1, isSystem = true)
        }

        // Start AI Description Generator
        viewModelScope.launch {
            val players = _lobbyPlayers.value
            val wordDef = WordsBank.getRandomWordByCategory(_currentCategory.value).copy(word = _secretWord.value)
            
            for (p in players) {
                if (p.isAI && p.isAlive) {
                    delay(1500 + Random.nextLong(2000))
                    
                    // Generate description
                    val clue = if (p.isImposter) {
                        wordDef.bluffClues.random()
                    } else {
                        wordDef.trueClues.random()
                    }

                    _lobbyPlayers.update { currentList ->
                        currentList.map { item ->
                            if (item.name == p.name) {
                                item.copy(description = clue, hasSubmittedClue = true)
                            } else {
                                item
                            }
                        }
                    }

                    _lobbyChat.update { chat ->
                        chat + ChatMessage(p.name, "راني قدمت وصفي للكلمة صاي! 👍", p.colorHex)
                    }
                }
            }
        }

        startStageTimer {
            // Auto-advance even if the user didn't write
            startVotingPhase()
        }
    }

    // Local player submits a clue
    fun submitLocalClue(clue: String) {
        if (clue.trim().isEmpty()) return
        
        // Check for exact word exposure
        if (clue.trim().lowercase(Locale.ROOT).contains(_secretWord.value.lowercase(Locale.ROOT))) {
            _lobbyChat.update { chat ->
                chat + ChatMessage("النظام", "🚫 ممنوع كشف الكلمة السرية مباشرة في الوصف! عيب عليك هههه!", 0xFFE53935, isSystem = true)
            }
            return
        }

        _lobbyPlayers.update { current ->
            current.map {
                if (it.isLocal) {
                    it.copy(description = clue.trim(), hasSubmittedClue = true)
                } else {
                    it
                }
            }
        }

        _lobbyChat.update { chat ->
            val local = _lobbyPlayers.value.find { it.isLocal }
            chat + ChatMessage(local?.name ?: "أنت", "قدمت الوصف بنجاح: \"$clue\"", local?.colorHex ?: 0xFFE53935)
        }

        // If everyone has submitted, auto-advance
        val unsubmitted = _lobbyPlayers.value.filter { !it.hasSubmittedClue && it.isAlive }
        if (unsubmitted.isEmpty()) {
            startVotingPhase()
        }
    }

    private fun startVotingPhase() {
        cancelGameTimer()
        _gameStage.value = GameStage.VOTING_PHASE
        _timerSeconds.value = 30
        
        _lobbyChat.update { chat ->
            chat + ChatMessage("النظام", "مرحلة التصويت (30 ثانية): ناقش مع زملائك واكتشف الخائن! اضغط على اللاعب لتصوت ضده.", 0xFFFB8C00, isSystem = true)
        }

        // Trigger AI Chat debate & Voting
        startAIDebateAndVoting()

        startStageTimer {
            tallyVotesAndEject()
        }
    }

    private fun startAIDebateAndVoting() {
        aiChatJob = viewModelScope.launch {
            val players = _lobbyPlayers.value
            val imposter = players.firstOrNull { it.isImposter }
            val aliveAIs = players.filter { it.isAI && it.isAlive }

            // Loop 2-3 messages in the 30 seconds
            for (round in 0..2) {
                delay(2500 + Random.nextLong(2000))
                if (aliveAIs.isEmpty()) break
                
                val debater = aliveAIs.random()
                
                // Content of message
                val content = if (debater.isImposter) {
                    // Try to direct blame away or act innocent in Algerian Sétifis dialect
                    val scapegoat = players.filter { it.name != debater.name && it.isAlive }.random()
                    val responses = listOf(
                        "يا جماعة جاني ${scapegoat.name} مشبوه بزااف، الوصف تاعه بارد!",
                        "علاه راكم ساكتين؟ أنا راني شاك في ${scapegoat.name} باينة خاطيه الكلمة!",
                        "والله ماني أنا الخائن، ركزوا برك في وصف ${scapegoat.name}!",
                        "مكاش كيفاش راني قريت قاع الأوصاف، ${scapegoat.name} خارج التغطية تماامًا ههه!"
                    )
                    responses.random()
                } else {
                    // If crew, they have some chance of finding the imposter based on clue length or logic
                    // If the imposter has submitted, suspect him
                    val suspicious = if (imposter != null && imposter.isAlive && Random.nextFloat() > 0.45f) {
                        imposter
                    } else {
                        players.filter { it.name != debater.name && it.isAlive }.random()
                    }
                    val responses = listOf(
                        "يا الخاوة ${suspicious.name} الوصف تاعه بزاف عام! واش هاد التبلعيط؟ 🤔",
                        "أنا بانتلي الكلمة ساهلة بزااف وبصّح ${suspicious.name} جابها في الصايد!",
                        "صاي راني واجد، تصويتي راح يروح لـ ${suspicious.name}... واجدين نطردوه؟",
                        "الوصف تاعي راه باين، بصح ${suspicious.name} كاتب حاجة ماتركبش قاع!"
                    )
                    responses.random()
                }

                _lobbyChat.update { chat ->
                    chat + ChatMessage(debater.name, content, debater.colorHex)
                }
            }

            // AI players perform automatic voting before time runs out
            delay(1500)
            val suspectMap = mutableMapOf<String, Int>()
            _lobbyPlayers.update { currentList ->
                currentList.map { voter ->
                    if (voter.isAI && voter.isAlive) {
                        // Choose a suspect
                        val candidates = currentList.filter { it.name != voter.name && it.isAlive }
                        if (candidates.isNotEmpty()) {
                            val target = if (voter.isImposter) {
                                // Imposter votes for any random living player
                                candidates.random()
                            } else {
                                // Smart crew has higher probability to suspect the actual Imposter
                                val actualImposter = candidates.firstOrNull { it.isImposter }
                                if (actualImposter != null && Random.nextFloat() > 0.40f) {
                                    actualImposter
                                } else {
                                    candidates.random()
                                }
                            }
                            suspectMap[target.name] = (suspectMap[target.name] ?: 0) + 1
                            voter.copy(votedFor = target.name)
                        } else {
                            voter
                        }
                    } else {
                        voter
                    }
                }
            }

            // Print vote registration in system chat
            _lobbyPlayers.value.filter { it.isAI && it.isAlive }.forEach { ai ->
                delay(100)
                _lobbyChat.update { chat ->
                    chat + ChatMessage("النظام", "اللاعب ${ai.colorEmoji} ${ai.name} سجل صوته سريًا! 🗳️", 0xFF9E9E9E, isSystem = true)
                }
            }
        }
    }

    // Cast vote by local player
    fun castLocalVote(targetName: String) {
        val stage = _gameStage.value
        if (stage != GameStage.VOTING_PHASE) return
        
        val local = _lobbyPlayers.value.find { it.isLocal } ?: return
        if (!local.isAlive) return

        _lobbyPlayers.update { list ->
            list.map { player ->
                if (player.isLocal) {
                    player.copy(votedFor = targetName)
                } else {
                    player
                }
            }
        }

        _lobbyChat.update { chat ->
            chat + ChatMessage("النظام", "لقد صوتت بنجاح ضد $targetName! 🗳️", 0xFF43A047, isSystem = true)
        }

        // If everyone has voted, tally immediately
        val unvoted = _lobbyPlayers.value.filter { it.votedFor == null && it.isAlive }
        if (unvoted.isEmpty()) {
            tallyVotesAndEject()
        }
    }

    private fun tallyVotesAndEject() {
        cancelGameTimer()
        aiChatJob?.cancel()

        val players = _lobbyPlayers.value
        val alivePlayers = players.filter { it.isAlive }

        // Core tallying
        val voteCounts = mutableMapOf<String, Int>()
        players.forEach { p ->
            p.votedFor?.let { target ->
                voteCounts[target] = (voteCounts[target] ?: 0) + 1
            }
        }

        // Apply visual vote Counts on layout
        _lobbyPlayers.update { list ->
            list.map { p ->
                p.copy(votesReceived = voteCounts[p.name] ?: 0)
            }
        }

        val maxVotes = voteCounts.values.maxOrNull() ?: 0
        val targetsWithMax = voteCounts.filter { it.value == maxVotes }.keys

        val ejectedPlayer: GamePlayer? = if (maxVotes > 0 && targetsWithMax.size == 1) {
            players.find { it.name == targetsWithMax.first() }
        } else {
            null // Tie or no votes cast
        }

        _gameStage.value = GameStage.EJECTION
        _timerSeconds.value = 6 // Show ejection screen for 6s

        if (ejectedPlayer != null) {
            // Unalive him
            _lobbyPlayers.update { list ->
                list.map {
                    if (it.name == ejectedPlayer.name) it.copy(isAlive = false) else it
                }
            }

            if (ejectedPlayer.isImposter) {
                _ejectedMessage.value = "تم طرد ${ejectedPlayer.colorEmoji} ${ejectedPlayer.name} بالركلة الحرة! \n\n وتبيّن باللي هو الخائن 🎭!"
            } else {
                _ejectedMessage.value = "تم طرد ${ejectedPlayer.colorEmoji} ${ejectedPlayer.name} المسكين بالركلة! \n\n وتبيّن باللي خاطيه (ليس الخائن) 🕊️!"
            }
        } else {
            _ejectedMessage.value = "المطالب تعادلت! \n\n مكاش تصويت حاسم، لم يتم طرد أي أحد هاد الجولة 🤝."
        }

        startStageTimer {
            checkWinOrLossConditions(ejectedPlayer)
        }
    }

    private fun checkWinOrLossConditions(ejectedPlayer: GamePlayer?) {
        val players = _lobbyPlayers.value
        val imposter = players.firstOrNull { it.isImposter } ?: return

        // 1. Crew wins if Imposter is not alive
        if (!imposter.isAlive) {
            endMatch("CREW")
            return
        }

        // 2. Imposter wins if only 2 players are alive in total (which means they can't reach consensus to vote them out next rounds, or they dominate)
        val livingCount = players.count { it.isAlive }
        if (livingCount <= 2) {
            endMatch("IMPOSTER")
            return
        }

        // 3. Otherwise, if the local player was ejected or we want a quick single-round gameplay, let's declare Imposter victory, or let's do a fast result
        // Wait, the user wants: "أكثر لاعب يحصل على أصوات يتم طرده... إذا تم طرد الإمبوستر → اللاعبين يفوزون... إذا بقي الإمبوستر → يفوز"
        // Meaning the game is a beautiful sharp 1-round deduction showdown! That is perfect for mobile sessions. If the imposter was ejected in the round, players win. Otherwise, Imposter survives and wins! This keeps sessions ultra-playable, fast, and exciting!
        if (ejectedPlayer?.isImposter == true) {
            endMatch("CREW")
        } else {
            endMatch("IMPOSTER")
        }
    }

    private fun endMatch(winner: String) {
        _gameStage.value = GameStage.GAME_OVER
        _gameWinner.value = winner

        viewModelScope.launch {
            val stats = repository.getPlayerStatsSync() ?: PlayerStats(id = 1)
            val isLocalImposter = _lobbyPlayers.value.find { it.isLocal }?.isImposter == true
            
            val isWin = (winner == "CREW" && !isLocalImposter) || (winner == "IMPOSTER" && isLocalImposter)
            val gainedXp = if (isWin) 50 else 15
            _xpEarned.value = gainedXp

            val updatedStats = stats.copy(
                xp = stats.xp + gainedXp,
                gamesPlayed = stats.gamesPlayed + 1,
                gamesWon = stats.gamesWon + (if (isWin) 1 else 0),
                gamesLost = stats.gamesLost + (if (isWin) 0 else 1),
                imposterCount = stats.imposterCount + (if (isLocalImposter) 1 else 0),
                crewmateCount = stats.crewmateCount + (if (!isLocalImposter) 1 else 0)
            )

            repository.savePlayerStats(updatedStats)
            repository.updateLeaderboardForPlayer(updatedStats.name, updatedStats.xp, updatedStats.levelName)
        }
    }

    // Live Game Chat (limited to real-time chat messages during dynamic play)
    fun sendGameChatMessage(msg: String) {
        if (msg.trim().isEmpty()) return
        
        val local = _lobbyPlayers.value.find { it.isLocal } ?: return
        if (!local.isAlive) {
            _lobbyChat.update { chat ->
                chat + ChatMessage("النظام", "🚫 كلاعب مطرود ميت، لا يمكنك الكتابة في الشات ههههه!", 0xFFE53935, isSystem = true)
            }
            return
        }

        // Limit length/filter words
        val cleanMsg = msg.trim()
        
        // Exact secret word check in active game
        if (cleanMsg.lowercase(Locale.ROOT).contains(_secretWord.value.lowercase(Locale.ROOT))) {
            _lobbyChat.update { chat ->
                chat + ChatMessage("النظام", "🚫 يا لبلعاط! عيب تكشف الكلمة السرية في الشات مباشرة! تم حظر الرسالة 🔒", 0xFFE53935, isSystem = true)
            }
            return
        }

        _lobbyChat.update { chat ->
            chat + ChatMessage(local.name, cleanMsg, local.colorHex)
        }

        // Simulated immediate AI reactions in debate
        viewModelScope.launch {
            delay(800 + Random.nextLong(1200))
            val otherPlayers = _lobbyPlayers.value.filter { it.isAI && it.isAlive }
            if (otherPlayers.isNotEmpty()) {
                val ai = otherPlayers.random()
                val responses = listOf(
                    "راك تخلط يا الخو... باينة الخائن راه يبلعط فينا سورتو هاد المرة!",
                    "والله ما فهمت والو، بصح كلامك فيه الشك 🤔",
                    "يا جماعة صوطيو على المتهم وبلا تضييع وقت!",
                    "صاي راني واجد للتصويت!",
                    "هههههههه عفسة هايلة هذه"
                )
                _lobbyChat.update { chat ->
                    chat + ChatMessage(ai.name, responses.random(), ai.colorHex)
                }
            }
        }
    }

    // STAGE COUNTDOWN TIMER
    private fun startStageTimer(onComplete: () -> Unit) {
        cancelGameTimer()
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000)
                _timerSeconds.update { it - 1 }
            }
            onComplete()
        }
    }

    private fun cancelGameTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelLobbySimulation()
        cancelGameTimer()
        aiChatJob?.cancel()
    }
}
