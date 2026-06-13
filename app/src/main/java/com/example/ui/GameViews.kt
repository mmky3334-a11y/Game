package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import kotlinx.coroutines.delay
import java.util.Locale

// --------------------------------------------------------------------
// STARFIELD SPACE BACKGROUND
// --------------------------------------------------------------------
@Composable
fun StarrySkyBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    val starOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Deep cosmic space gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF07040E), // Ultra-deep dark black
                    Color(0xFF0F0C24), // Nebula Deep Indigo Blue
                    Color(0xFF1B072B)  // Starry deep twilight purple
                )
            )
        )

        // Seeded random distribution to ensure stars appear consistently
        val random = java.util.Random(202613L)
        for (i in 0..45) {
            val baseX = random.nextFloat() * size.width
            val baseY = random.nextFloat() * size.height

            // Slow floating drift effect
            val x = (baseX + starOffset) % size.width
            val y = (baseY + starOffset * 0.4f) % size.height

            val sizeRadius = random.nextFloat() * 6f + 2f
            val finalAlpha = if (i % 2 == 0) starAlpha else (1.1f - starAlpha)

            drawCircle(
                color = Color.White,
                radius = sizeRadius,
                center = Offset(x, y),
                alpha = finalAlpha.coerceIn(0.1f, 1f)
            )

            // Dynamic cosmic color haze around random stars
            if (i % 6 == 0) {
                drawCircle(
                    color = Color(0xFF00ACC1), // Cyber cyan halo
                    radius = sizeRadius * 2.2f,
                    center = Offset(x, y),
                    alpha = (finalAlpha * 0.35f).coerceIn(0f, 1f)
                )
            } else if (i % 8 == 0) {
                drawCircle(
                    color = Color(0xFFE53935), // Crimson red flash
                    radius = sizeRadius * 2.0f,
                    center = Offset(x, y),
                    alpha = (finalAlpha * 0.3f).coerceIn(0f, 1f)
                )
            }
        }
    }
}

// --------------------------------------------------------------------
// NATIVE DRAWN ASTRONAUT CHARACTER
// --------------------------------------------------------------------
@Composable
fun AstronautCharacter(
    color: Color,
    modifier: Modifier = Modifier,
    isAlive: Boolean = true,
    sizeDp: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .size(sizeDp)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle floating / bobbing animation for alive crewmates
        val infiniteTransition = rememberInfiniteTransition(label = "astronaut_float")
        val bobbingY by if (isAlive) {
            infiniteTransition.animateValue(
                initialValue = (-2).dp,
                targetValue = 2.dp,
                typeConverter = Dp.VectorConverter,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "y_bob"
            )
        } else {
            remember { mutableStateOf(0.dp) }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = bobbingY)
        ) {
            val w = size.width
            val h = size.height

            if (isAlive) {
                // 1. Oxygen Tank (Left backpack)
                drawRoundRect(
                    color = color.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.08f, h * 0.28f),
                    size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.44f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = Color.Black,
                    topLeft = Offset(w * 0.08f, h * 0.28f),
                    size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.44f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
                    style = Stroke(width = w * 0.05f)
                )

                // 2. Main Capsule Suit body
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.24f, h * 0.16f),
                    size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.68f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f)
                )
                drawRoundRect(
                    color = Color.Black,
                    topLeft = Offset(w * 0.24f, h * 0.16f),
                    size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.68f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f),
                    style = Stroke(width = w * 0.05f)
                )

                // 3. Legs separating wedge at base
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(w * 0.45f, h * 0.74f),
                    size = androidx.compose.ui.geometry.Size(w * 0.10f, h * 0.12f)
                )

                // 4. Shiny Visor glass (Right-facing)
                drawRoundRect(
                    color = Color(0xFFA1C6E7), // Ice blue glass
                    topLeft = Offset(w * 0.48f, h * 0.26f),
                    size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.24f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = Color.Black,
                    topLeft = Offset(w * 0.48f, h * 0.26f),
                    size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.24f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
                    style = Stroke(width = w * 0.05f)
                )
                // White specular shine highlight
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.54f, h * 0.29f),
                    size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.05f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.02f, w * 0.02f)
                )
            } else {
                // Ejected Ghost Float Mode
                drawRoundRect(
                    color = color.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.24f, h * 0.20f),
                    size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.52f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f)
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.24f, h * 0.20f),
                    size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.52f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f),
                    style = Stroke(width = w * 0.05f)
                )

                // Ghost Tail wisps
                drawCircle(color = color.copy(alpha = 0.4f), radius = w * 0.07f, center = Offset(w * 0.38f, h * 0.82f))
                drawCircle(color = color.copy(alpha = 0.25f), radius = w * 0.05f, center = Offset(w * 0.55f, h * 0.86f))

                // X Eyes
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(w * 0.43f, h * 0.35f),
                    end = Offset(w * 0.51f, h * 0.43f),
                    strokeWidth = w * 0.05f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(w * 0.51f, h * 0.35f),
                    end = Offset(w * 0.43f, h * 0.43f),
                    strokeWidth = w * 0.05f
                )
            }
        }
    }
}

// --------------------------------------------------------------------
// SCREEN 1: HOME MENUS
// --------------------------------------------------------------------
@Composable
fun HomeView(
    viewModel: GameViewModel,
    stats: PlayerStats,
    onJoinClick: () -> Unit
) {
    var showQuickNameDialog by remember { mutableStateOf(false) }
    var nameInputState by remember { mutableStateOf(stats.name) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StarrySkyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // TOP MARQUEE DEVELOPER TAG (@mekkiyt1k)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x3B00ACC1)),
                shape = RoundedCornerShape(12.dp),
                border = borderBrush(),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .testTag("dev_banner")
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified Creator",
                        tint = Color(0xFFFDD835),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "دعم المبرمج: @mekkiyt1k 🚀",
                        color = Color(0xFF00ACC1),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // EPIC LOGO WITH DRAWN AMONG US LOGO
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AstronautCharacter(color = Color(0xFFE53935), sizeDp = 76.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "إمبوستر الـ DZ",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.testTag("app_title")
                    )
                    Text(
                        text = "الخائن الجزائري • العلمة/سطيف 🛸",
                        color = Color(0xFF00ACC1),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // USER STATS AND LEVEL HIGHLIGHT CARD
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC131024)),
                shape = RoundedCornerShape(20.dp),
                border = borderBrush(color = Color(0x7F00ACC1)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_stats_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الملف الشخصي 👤",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stats.name.ifBlank { "لاعب سبيس" },
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = {
                                        nameInputState = stats.name
                                        showQuickNameDialog = true
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Name",
                                        tint = Color(0xFF00ACC1),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Astronaut representing user's level
                        val suitColor = when {
                            stats.xp < 100 -> Color(0xFFECEFF1) // Bronze - white suit
                            stats.xp < 300 -> Color(0xFFFDD835) // Gold - gold suit
                            else -> Color(0xFF00ACC1) // Platinum cyan
                        }
                        AstronautCharacter(color = suitColor, sizeDp = 48.dp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // XP PROGRESS SECTION
                    val currentProgressMax = 100
                    val relativeXp = stats.xp % currentProgressMax
                    val progressRatio = relativeXp.toFloat() / currentProgressMax.toFloat()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "المستوى: ${stats.levelName}",
                            color = Color(0xFFFDD835),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${stats.xp} XP",
                            color = Color(0xFF00ACC1),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Color(0xFF00ACC1),
                        trackColor = Color(0x3B00ACC1)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Small mini-stats grid
                    HorizontalDivider(color = Color(0x1AFFFFFF))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        MiniStatItem("لعب", stats.gamesPlayed.toString())
                        VerticalDivider(color = Color(0x1AFFFFFF), modifier = Modifier.height(24.dp))
                        MiniStatItem("فوز", stats.gamesWon.toString(), color = Color(0xFF43A047))
                        VerticalDivider(color = Color(0x1AFFFFFF), modifier = Modifier.height(24.dp))
                        MiniStatItem("هزيمة", stats.gamesLost.toString(), color = Color(0xFFE53935))
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // PRIMARY GAME BUTTONS
            Button(
                onClick = { viewModel.createRoom() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(8.dp, RoundedCornerShape(14.dp))
                    .testTag("create_room_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "إنشاء غرفة جديدة 🟢",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onJoinClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(8.dp, RoundedCornerShape(14.dp))
                    .testTag("join_room_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Login, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "دخول غرفة بالكود 🔵",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // BOTTOM NAVIGATION ROW (Leaderboard, Settings)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131024)),
                    shape = RoundedCornerShape(14.dp),
                    border = borderBrush(Color(0x3BFFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.navigateTo(Screen.LEADERBOARD) }
                        .testTag("nav_leaderboard")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Leaderboard",
                            tint = Color(0xFFFDD835),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "لوحة الصدارة 🏆",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131024)),
                    shape = RoundedCornerShape(14.dp),
                    border = borderBrush(Color(0x3BFFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.navigateTo(Screen.SETTINGS) }
                        .testTag("nav_settings")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFF00ACC1),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الإعدادات ⚙️",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }

    // MANDATORY QUICK NAME REGISTER POPUP IF IT'S DEFAULT
    if (showQuickNameDialog) {
        AlertDialog(
            onDismissRequest = { showQuickNameDialog = false },
            title = {
                Text(
                    text = "تحديث اسم المغامر 👤",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "اختر كنية محترفة في اللعبة يراها الجميع (منع الفراغات):",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameInputState,
                        onValueChange = { input ->
                            // Validate: no spaces, only clear characters
                            if (!input.contains(" ")) {
                                nameInputState = input
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00ACC1),
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("pop_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInputState.trim().isNotBlank() && nameInputState != "اللاعب_الجديد") {
                            viewModel.updateName(nameInputState.trim())
                            showQuickNameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1))
                ) {
                    Text("حفظ الاسم 💾", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickNameDialog = false }) {
                    Text("إلغاء", color = Color.White)
                }
            },
            containerColor = Color(0xFF131024),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun MiniStatItem(title: String, score: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = score, color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = title, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// --------------------------------------------------------------------
// SCREEN 2: MULTIPLAYER LOBBY (WAITING ROOM)
// --------------------------------------------------------------------
@Composable
fun LobbyView(
    viewModel: GameViewModel,
    roomCode: String,
    players: List<GamePlayer>,
    chatMessages: List<ChatMessage>
) {
    val context = LocalContext.current
    var chatInputFieldState by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StarrySkyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(38.dp))

            // ROOM HEADER & LEAVE CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.exitLobby() },
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFFE53935), CircleShape)
                        .testTag("leave_lobby_btn")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = Color.White)
                }

                Text(
                    text = "غرفة الانتظار 🛸",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                // Dummy setting or spacer
                Spacer(modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // LARGE HIGH-CONTRAST DIGITAL ROOM CODE DISPLAY
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131024)),
                shape = RoundedCornerShape(16.dp),
                border = borderBrush(Color(0xFF00ACC1)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("room_code_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "كود الغرفة المشترك:",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = roomCode,
                        color = Color(0xFFFDD835),
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("RoomCode", roomCode)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "تم نسخ الكود! شاركه مع رفقائك 📲", Toast.LENGTH_SHORT).show()
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = Color(0xFF00ACC1),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نسخ ومشاركة الكود مع الأصدقاء",
                            color = Color(0xFF00ACC1),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // DUAL SECTION: ACTIVE PLAYERS VS REAL-TIME CHAT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Players Grid (Left Side)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x99131024)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "اللاعبين (${players.size})",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(players) { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (p.isLocal) Color(0x1F00ACC1) else Color(0x0FFFFFFF))
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AstronautCharacter(color = Color(p.colorHex), sizeDp = 34.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = p.name,
                                            color = if (p.isLocal) Color(0xFF00ACC1) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (p.isAI) "مساعد AI 🤖" else "مضيف 👑",
                                            color = Color.Gray,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Chat Log (Right Side)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x99131024)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "شات الاتصال المباشر 💬",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val lazyState = rememberScrollState()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                reverseLayout = true
                            ) {
                                items(chatMessages.reversed()) { msg ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        if (msg.isSystem) {
                                            Text(
                                                text = msg.message,
                                                color = Color(msg.colorHex),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0x0F000000), RoundedCornerShape(4.dp))
                                                    .padding(3.dp)
                                            )
                                        } else {
                                            Column {
                                                Text(
                                                    text = msg.sender,
                                                    color = Color(msg.colorHex),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                                Text(
                                                    text = msg.message,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier
                                                        .background(Color(0x19FFFFFF), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Small send message bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = chatInputFieldState,
                                onValueChange = { chatInputFieldState = it },
                                placeholder = { Text("اكتب رسالة...", fontSize = 11.sp) },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 11.sp, color = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("lobby_chat_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00ACC1),
                                    unfocusedBorderColor = Color.Gray,
                                    focusedContainerColor = Color(0xFF090810),
                                    unfocusedContainerColor = Color(0xFF090810)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    if (chatInputFieldState.trim().isNotEmpty()) {
                                        viewModel.sendLobbyMessage(chatInputFieldState.trim())
                                        chatInputFieldState = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFF00ACC1), RoundedCornerShape(10.dp))
                                    .testTag("lobby_send_chat")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // LOWER READY / LAUNCH GAME TRIGGERS
            Button(
                onClick = { viewModel.startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                enabled = players.size >= 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp))
                    .testTag("start_game_launch"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "بدء اللعبة وتوزيع الأدوار 🎮🚀",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --------------------------------------------------------------------
// SCREEN 3: ACTUAL SOCIAL DEDUCTION GAMEPLAY ROUND
// --------------------------------------------------------------------
@Composable
fun GamePlayView(
    viewModel: GameViewModel,
    stage: GameStage,
    category: String,
    secretWord: String,
    timerSeconds: Int,
    players: List<GamePlayer>,
    chatMessages: List<ChatMessage>,
    ejectedMessage: String,
    gameWinner: String,
    xpEarned: Int
) {
    val localPlayer = remember(players) { players.find { it.isLocal } }
    var userClueState by remember { mutableStateOf("") }
    var uiGameChatMsgState by remember { mutableStateOf("") }
    var isChatLogsToggled by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StarrySkyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(38.dp))

            // GAME SCOREBAR & TOP TIMER CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Exit button
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFFE53935).copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = "Home", tint = Color.White)
                }

                // Title stage display
                val stageTitle = when (stage) {
                    GameStage.ROLE_ASSIGNMENT -> "توزيع الأدوار السرية 🎭"
                    GameStage.DESCRIPTION_PHASE -> "تقديم الأوصاف للكلمة 🍲"
                    GameStage.VOTING_PHASE -> "التصويت ضد المتهمين 🗳️"
                    GameStage.EJECTION -> "ركل اللاعب المطرود 🌌"
                    GameStage.GAME_OVER -> "نتائج المعركة الكونية 🏆"
                }
                Text(
                    text = stageTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )

                // Countdown Timer box
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (timerSeconds < 10) Color(0xFFE53935) else Color(0xFF131024)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${timerSeconds}s",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // CENTRAL CORRESPONDING CARD VIEWPORTS BASED ON CURRENT PHASE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (stage) {
                    GameStage.ROLE_ASSIGNMENT -> {
                        RoleAssignmentBlock(localPlayer, category, secretWord)
                    }
                    GameStage.DESCRIPTION_PHASE -> {
                        DescriptionPhaseBlock(
                            localPlayer = localPlayer,
                            category = category,
                            secretWord = secretWord,
                            players = players,
                            userClueState = userClueState,
                            onClueChange = { userClueState = it },
                            onSubmitClick = {
                                viewModel.submitLocalClue(userClueState)
                                userClueState = ""
                            }
                        )
                    }
                    GameStage.VOTING_PHASE -> {
                        VotingPhaseBlock(
                            localPlayer = localPlayer,
                            players = players,
                            chatMessages = chatMessages,
                            chatInputField = uiGameChatMsgState,
                            onChatFieldChange = { uiGameChatMsgState = it },
                            onSendChat = {
                                viewModel.sendGameChatMessage(uiGameChatMsgState)
                                uiGameChatMsgState = ""
                            },
                            onVoteCast = { target ->
                                viewModel.castLocalVote(target)
                            }
                        )
                    }
                    GameStage.EJECTION -> {
                        EjectionBlock(ejectedMessage)
                    }
                    GameStage.GAME_OVER -> {
                        GameOverBlock(
                            winner = gameWinner,
                            secretWord = secretWord,
                            xpEarned = xpEarned,
                            players = players,
                            onBackHome = { viewModel.navigateTo(Screen.HOME) }
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------
// ROLE BLOCK
// --------------------------------------------------------------------
@Composable
fun RoleAssignmentBlock(
    localPlayer: GamePlayer?,
    category: String,
    secretWord: String
) {
    val isImposter = localPlayer?.isImposter == true

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xDD131024)),
        shape = RoundedCornerShape(20.dp),
        border = borderBrush(if (isImposter) Color(0xFFE53935) else Color(0xFF00ACC1)),
        modifier = Modifier
            .fillMaxSize()
            .testTag("role_block")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AstronautCharacter(
                color = if (isImposter) Color(0xFFE53935) else Color(0xFF00ACC1),
                sizeDp = 100.dp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isImposter) {
                Text(
                    text = "أنت هو الخائن: IMPOSTER 🎭",
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "الكلمة السرية مجهولة عندك (???) 🔒!\n\n ركز في أوصاف اللاعبين المواليين واكذب بصياغة عامة هادئة باش تبلعطهم وميكشفوكش!",
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "أنت مسلم في الطاقم: CREWMATE 🛡️",
                    color = Color(0xFF00ACC1),
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "الكلمة السرية المشتركة هي:\n🔴 ${secretWord} 🔴",
                    color = Color(0xFFFDD835),
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "النوع: $category",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "قدم وصفاً جزائريًا ذكيًا يكشف لزملائك أنك تعرف الكلمة، بس ميكونش مكشوف بزاف للخائن الخبيث!",
                    color = Color.White,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --------------------------------------------------------------------
// DESCRIPTION PHASE BLOCK
// --------------------------------------------------------------------
@Composable
fun DescriptionPhaseBlock(
    localPlayer: GamePlayer?,
    category: String,
    secretWord: String,
    players: List<GamePlayer>,
    userClueState: String,
    onClueChange: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xD2131024)),
        shape = RoundedCornerShape(18.dp),
        border = borderBrush(Color(0xFF00ACC1)),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Secret Word reminder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x19FFFFFF), RoundedCornerShape(10.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "النوع: $category",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (localPlayer?.isImposter == true) "الكلمة: مجهولة (???) 🎭" else "الكلمة السرية: $secretWord 🍲",
                    color = Color(0xFFFDD835),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // CLUE SUBMISSION INPUT BOX
            if (localPlayer != null && !localPlayer.hasSubmittedClue && localPlayer.isAlive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x1300ACC1), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "صيغة وصفك الفضائي الجزائري 👇:",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = userClueState,
                        onValueChange = onClueChange,
                        placeholder = { Text("مثال: ماكلة نطيبوها بزاف في العراس و بنينة...", fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00ACC1),
                            unfocusedBorderColor = Color.Gray,
                            focusedContainerColor = Color(0xFF08070D),
                            unfocusedContainerColor = Color(0xFF08070D)
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clue_input_field")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onSubmitClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("submit_clue_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إرسال الوصف للطاقم 🚀", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x2843A047), RoundedCornerShape(10.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ تم إرسال وصفك بنجاح! في انتظار البقية.",
                        color = Color(0xFF43A047),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // LIST OF PLAYERS WITH STATUS & RECEIVED DESCRIPTIONS
            Text(
                text = "جردة أوصاف المغامرين:",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(players) { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x0AFFFFFF), RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (p.hasSubmittedClue) Color(0xFF43A047).copy(alpha = 0.5f) else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AstronautCharacter(color = Color(p.colorHex), sizeDp = 42.dp, isAlive = p.isAlive)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = p.name + if (p.isLocal) " (أنت)" else "",
                                    color = if (p.isLocal) Color(0xFF00ACC1) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (p.hasSubmittedClue) Color(0xFF43A047) else Color(0xFFE53935),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (p.hasSubmittedClue) "كتب الوصف ✓" else "يفكر... 🔍",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (p.hasSubmittedClue) "\"${p.description}\"" else "لم يرسل وصفاً بعد...",
                                color = if (p.hasSubmittedClue) Color.White else Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------
// VOTING PHASE BLOCK WITH INTEGRATED ACCUSATION DEBATE CHAT
// --------------------------------------------------------------------
@Composable
fun VotingPhaseBlock(
    localPlayer: GamePlayer?,
    players: List<GamePlayer>,
    chatMessages: List<ChatMessage>,
    chatInputField: String,
    onChatFieldChange: (String) -> Unit,
    onSendChat: () -> Unit,
    onVoteCast: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Upper Grid: Players list with clues and voting taps
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xD2131024)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "اضغط على المتهم للتصويت ضده 🗳️:",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(players) { p ->
                        val isVotedByMe = localPlayer?.votedFor == p.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isVotedByMe) Color(0x3BE53935) else Color(0x0AFFFFFF)
                                )
                                .border(
                                    1.dp,
                                    if (isVotedByMe) Color(0xFFE53935) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (p.isAlive && p.name != localPlayer?.name && localPlayer?.votedFor == null) {
                                        onVoteCast(p.name)
                                    }
                                }
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AstronautCharacter(color = Color(p.colorHex), sizeDp = 34.dp, isAlive = p.isAlive)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.name + if (p.isLocal) " (أنت)" else "",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "الوصف: \"${p.description}\"",
                                    color = Color.LightGray,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    fontWeight = FontWeight.Light
                                )
                            }
                            
                            // Visual vote ticks count
                            if (p.votesReceived > 0) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE53935), CircleShape)
                                        .size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p.votesReceived.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Lower Grid: Real-time Accusation Debate chat widget
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xE1131024)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "شات النقاش وكشف التبلعيط 🕵️:",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        reverseLayout = true
                    ) {
                        items(chatMessages.reversed()) { m ->
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                                if (m.isSystem) {
                                    Text(
                                        text = m.message,
                                        color = Color(m.colorHex),
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().background(Color(0x0FFFFFFF), RoundedCornerShape(4.dp)).padding(2.dp)
                                    )
                                } else {
                                    Column {
                                        Text(m.sender, color = Color(m.colorHex), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = m.message,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            modifier = Modifier.background(Color(0x10FFFFFF), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInputField,
                        onValueChange = onChatFieldChange,
                        placeholder = { Text("دافع عن نفسك أو اتهم أحداً...", fontSize = 10.sp) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 10.sp, color = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("game_chat_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00ACC1),
                            unfocusedBorderColor = Color.Gray,
                            focusedContainerColor = Color(0xFF090810),
                            unfocusedContainerColor = Color(0xFF090810)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onSendChat,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFF00ACC1), RoundedCornerShape(8.dp))
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.Black, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------
// EJECTION ANIMATION BLOCK
// --------------------------------------------------------------------
@Composable
fun EjectionBlock(
    ejectedMessage: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xEB07050E)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Ejected spinning astronaut animation
            val transition = rememberInfiniteTransition(label = "eject_spin")
            val spinAngle by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "angle"
            )
            val slideOffset by transition.animateFloat(
                initialValue = -30f,
                targetValue = 30f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "slide"
            )

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .offset(x = slideOffset.dp)
            ) {
                // Background star haze
                StarrySkyBackground()
                
                AstronautCharacter(
                    color = Color(0xFFE53935),
                    sizeDp = 80.dp,
                    isAlive = false,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = ejectedMessage,
                color = Color(0xFFFDD835),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                modifier = Modifier.testTag("ejection_text")
            )
        }
    }
}

// --------------------------------------------------------------------
// GAME OVER RESULTS CARD
// --------------------------------------------------------------------
@Composable
fun GameOverBlock(
    winner: String,
    secretWord: String,
    xpEarned: Int,
    players: List<GamePlayer>,
    onBackHome: () -> Unit
) {
    val crewWon = winner == "CREW"

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xDD131024)),
        shape = RoundedCornerShape(20.dp),
        border = borderBrush(if (crewWon) Color(0xFF43A047) else Color(0xFFE53935)),
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_over_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (crewWon) Icons.Default.Verified else Icons.Default.Warning,
                contentDescription = null,
                tint = if (crewWon) Color(0xFF43A047) else Color(0xFFE53935),
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (crewWon) "فوز الطاقم الجزائري! 🏆🥇" else "فوز الخائن الخبيث! 🎭💀",
                color = if (crewWon) Color(0xFF43A047) else Color(0xFFE53935),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "الكلمة السرية الحقيقية كانت: $secretWord",
                color = Color(0xFFFDD835),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // REWARD BADGE
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131024)),
                modifier = Modifier.padding(6.dp),
                border = borderBrush(Color(0xFF00ACC1))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("النقاط المكسوبة 🌌:", color = Color.Gray, fontSize = 11.sp)
                    Text("+$xpEarned XP", color = Color(0xFF00ACC1), fontSize = 24.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Show roles breakdown
            Text(text = "مخطط أدوار اللاعبين:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            players.forEach { p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(vertical = 2.dp)
                        .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AstronautCharacter(color = Color(p.colorHex), sizeDp = 28.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(p.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (p.isImposter) "الخائن 🎭" else "من الطاقم 🛡️",
                        color = if (p.isImposter) Color(0xFFE53935) else Color(0xFF00ACC1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onBackHome,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1)),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
                    .testTag("game_over_back_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("العودة للقاعة الرئيسية 🏠", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// --------------------------------------------------------------------
// SCREEN 4: GAME SETTINGS VIEW
// --------------------------------------------------------------------
@Composable
fun SettingsView(
    viewModel: GameViewModel,
    stats: PlayerStats,
    soundEnabled: Boolean
) {
    var editNameState by remember { mutableStateOf(stats.name) }
    val context = LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StarrySkyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFF131024), CircleShape)
                        .testTag("settings_back_btn")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("إعدادات اللعبة ⚙️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Player customization
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC131024)),
                shape = RoundedCornerShape(18.dp),
                border = borderBrush(Color(0xFF00ACC1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("اسم اللاعب المعتمد:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editNameState,
                        onValueChange = { input ->
                            if (!input.contains(" ")) {
                                editNameState = input
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00ACC1),
                            unfocusedBorderColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_name_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (editNameState.trim().isNotBlank()) {
                                viewModel.updateName(editNameState.trim())
                                Toast.makeText(context, "تم حفظ الاسم بنجاح! 🎉", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1)),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("settings_name_save"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("حفظ الكنية 💾", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Sound and preferences
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC131024)),
                shape = RoundedCornerShape(18.dp),
                border = borderBrush(Color(0x56FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مؤثرات الصوت والموسيقى:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { viewModel.toggleSound() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF00ACC1),
                                checkedTrackColor = Color(0x3B00ACC1)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0x11FFFFFF))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "منطقة الخطر ⚠️:",
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            viewModel.resetPlayerData()
                            editNameState = "اللاعب_الجديد"
                            Toast.makeText(context, "تم تصفير النتائج بنجاح! 🧹", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("تصفير النقاط والـ XP بالكامل", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "الإصدار v1.0.2 • صنع بحب من طرف @mekkiyt1k للأمة الجزائرية 🇩🇿⚙️",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// --------------------------------------------------------------------
// SCREEN 5: LEADERBOARD HIGHSCORES VIEW
// --------------------------------------------------------------------
@Composable
fun LeaderboardView(
    viewModel: GameViewModel,
    leaders: List<LeaderboardPlayer>
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StarrySkyBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.HOME) },
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFF131024), CircleShape)
                        .testTag("leader_back_btn")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "لوحة مجرة الشرف 🏆🌌",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtitle
            Text(
                text = "أبرز مغامطي ولاية سطيف والعلمة في كشف التبلعيط:",
                color = Color.Gray,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC131024)),
                shape = RoundedCornerShape(18.dp),
                border = borderBrush(Color(0xFFFDD835)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("leaderboard_list_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (leaders.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("جاري تحميل لوحة الشرف الأسطورية...", color = Color.White)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(leaders.take(15)) { player ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (player.isLocalPlayer) Color(0x2A00ACC1) else Color(0x09FFFFFF)
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Rank emoji matching rating placement
                                        val rankIndex = leaders.indexOf(player) + 1
                                        val rankMedal = when (rankIndex) {
                                            1 -> "🥇"
                                            2 -> "🥈"
                                            3 -> "🥉"
                                            else -> "⭐"
                                        }

                                        Text(
                                            text = "$rankMedal #$rankIndex",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = Color(0xFFFDD835)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = player.name,
                                            color = if (player.isLocalPlayer) Color(0xFF00ACC1) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        if (player.isLocalPlayer) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF00ACC1), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text("أنت 👤", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${player.xp} XP",
                                            color = Color(0xFF00ACC1),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = player.levelTitle,
                                            color = Color.Gray,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

// --------------------------------------------------------------------
// INNER HELPERS
// --------------------------------------------------------------------
@Composable
fun borderBrush(color: Color = Color(0x28FFFFFF)) = androidx.compose.foundation.BorderStroke(1.dp, color)

fun borderBrush() = androidx.compose.foundation.BorderStroke(
    width = 1.2.dp,
    brush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF00ACC1), Color(0xFFFDD835))
    )
)
