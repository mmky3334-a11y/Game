package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainCompose()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCompose() {
    val viewModel: GameViewModel = viewModel()
    val context = LocalContext.current

    // Gather State
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val playerStats by viewModel.playerStats.collectAsStateWithLifecycle()
    val leaderboardList by viewModel.leaderboardList.collectAsStateWithLifecycle()
    val roomCode by viewModel.roomCode.collectAsStateWithLifecycle()
    val lobbyPlayers by viewModel.lobbyPlayers.collectAsStateWithLifecycle()
    val lobbyChat by viewModel.lobbyChat.collectAsStateWithLifecycle()

    // Game states
    val gameStage by viewModel.gameStage.collectAsStateWithLifecycle()
    val currentCategory by viewModel.currentCategory.collectAsStateWithLifecycle()
    val secretWord by viewModel.secretWord.collectAsStateWithLifecycle()
    val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val ejectedMessage by viewModel.ejectedMessage.collectAsStateWithLifecycle()
    val gameWinner by viewModel.gameWinner.collectAsStateWithLifecycle()
    val xpEarned by viewModel.xpEarned.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()

    // Error handler
    val errorState by viewModel.errorState.collectAsStateWithLifecycle()

    // Dialog state
    var showJoinDialog by remember { mutableStateOf(false) }
    var joinCodeInput by remember { mutableStateOf("") }

    LaunchedEffect(errorState) {
        errorState?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF07050E) // Match dark space background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // SCREEN TRANSITIONS
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_routing"
            ) { screenState ->
                when (screenState) {
                    Screen.HOME -> {
                        HomeView(
                            viewModel = viewModel,
                            stats = playerStats ?: PlayerStats(),
                            onJoinClick = {
                                joinCodeInput = ""
                                showJoinDialog = true
                            }
                        )
                    }
                    Screen.LOBBY -> {
                        LobbyView(
                            viewModel = viewModel,
                            roomCode = roomCode,
                            players = lobbyPlayers,
                            chatMessages = lobbyChat
                        )
                    }
                    Screen.GAME -> {
                        GamePlayView(
                            viewModel = viewModel,
                            stage = gameStage,
                            category = currentCategory,
                            secretWord = secretWord,
                            timerSeconds = timerSeconds,
                            players = lobbyPlayers,
                            chatMessages = lobbyChat,
                            ejectedMessage = ejectedMessage,
                            gameWinner = gameWinner,
                            xpEarned = xpEarned
                        )
                    }
                    Screen.SETTINGS -> {
                        SettingsView(
                            viewModel = viewModel,
                            stats = playerStats ?: PlayerStats(),
                            soundEnabled = soundEnabled
                        )
                    }
                    Screen.LEADERBOARD -> {
                        LeaderboardView(
                            viewModel = viewModel,
                            leaders = leaderboardList
                        )
                    }
                }
            }

            // FLOATING FLOATING QUICK-TOGGLE AUDIO SOUND BADGE (Shown on Home and lobby)
            if (currentScreen == Screen.HOME || currentScreen == Screen.LOBBY) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(20.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleSound() },
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(12.dp))
                            .background(Color(0xFF131024), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF00ACC1), RoundedCornerShape(12.dp))
                            .size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Sound Toggle",
                            tint = if (soundEnabled) Color(0xFF00ACC1) else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // JOIN ROOM WITH CODE POPUP MODAL
    if (showJoinDialog) {
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.MeetingRoom,
                    contentDescription = null,
                    tint = Color(0xFF1E88E5),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "دخول غرفة سريّة 🌌",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "أدخل كود الغرفة المكون من 5 حروف للدخول المباشر مع رفقائك:",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { input ->
                            if (input.length <= 5) {
                                joinCodeInput = input.uppercase(Locale.ROOT)
                            }
                        },
                        singleLine = true,
                        placeholder = { Text("مثال: A7K9X", fontSize = 13.sp, color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF1E88E5),
                            unfocusedBorderColor = Color.Gray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_code_text_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (joinCodeInput.trim().length >= 3) {
                            viewModel.joinRoom(joinCodeInput.trim())
                            showJoinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                    modifier = Modifier.testTag("join_confirm_btn")
                ) {
                    Text("انضمام الآن 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) {
                    Text("إلغاء", color = Color.White)
                }
            },
            containerColor = Color(0xFF131024),
            shape = RoundedCornerShape(16.dp)
        )
    }
}
