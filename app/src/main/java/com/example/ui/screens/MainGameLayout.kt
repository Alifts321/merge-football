package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.physics.PhysicsBall
import com.example.physics.GameParticle
import com.example.physics.ScorePopup
import com.example.viewmodel.GameMode
import com.example.viewmodel.GameScreen
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.LeaderboardEntry
import com.example.ui.components.AnimateButton
import com.example.ui.components.CanvasFootball
import com.example.ui.components.GameSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainGameLayout(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activeStadiumSkin = userProfile?.activeStadiumSkin ?: "stadium_classic"
    val currentBgMode by viewModel.dayNightMode.collectAsStateWithLifecycle()

    // Outer Edge-to-Edge Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(getStadiumBackground(activeStadiumSkin, currentBgMode))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Screen Selector Switcher with sleek cross-fades
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
            },
            label = "screen_transitions"
        ) { targetScreen ->
            when (targetScreen) {
                GameScreen.SPLASH -> SplashScreen()
                GameScreen.MAIN_MENU -> MainMenu(viewModel)
                GameScreen.GAMEPLAY -> GameplayScreen(viewModel)
                GameScreen.SHOP -> ShopScreen(viewModel)
                GameScreen.MISSIONS -> MissionsScreen(viewModel)
                GameScreen.ACHIEVEMENTS -> AchievementsScreen(viewModel)
                GameScreen.LEADERBOARD -> LeaderboardScreen(viewModel)
                GameScreen.BATTLE_PASS -> BattlePassScreen(viewModel)
                GameScreen.PROFILE -> ProfileScreen(viewModel)
                GameScreen.STATISTICS -> StatisticsScreen(viewModel)
                GameScreen.EVENT_CENTER -> EventCenterScreen(viewModel)
                GameScreen.REWARDS_CENTER -> RewardsCenterScreen(viewModel)
                GameScreen.SETTINGS -> SettingsScreen(viewModel)
            }
        }
    }
}

// -------------------------------------------------------------
// DYNAMIC STADIUM BACKGROUND GENERATOR
// -------------------------------------------------------------
fun getStadiumBackground(skin: String, bgMode: String): Brush {
    val bottomColor = when (skin) {
        "stadium_neon" -> Color(0xFF0F2C24)
        "stadium_retro" -> Color(0xFF3B1F0E)
        "stadium_galaxy" -> Color(0xFF160A2D)
        else -> Color(0xFF112316) // Classic Turf
    }

    val topColor = when (bgMode) {
        "Night" -> Color(0xFF070B11)
        "Twilight" -> Color(0xFF1E102C)
        else -> Color(0xFF0A1727) // Day Stadium Blue
    }

    return Brush.verticalGradient(
        colors = listOf(topColor, bottomColor)
    )
}

// -------------------------------------------------------------
// 1. SPLASH SCREEN (Dynamic Loading Gateway)
// -------------------------------------------------------------
@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ball_spin"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Glowing Backdrop Circle
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(
                        Brush.radialGradient(listOf(TurfNeonGreen.copy(alpha = 0.4f), Color.Transparent)),
                        CircleShape
                    )
            )

            // Canvas drawn main spinning soccer logo
            CanvasFootball(
                tier = 50,
                modifier = Modifier
                    .size(110.dp)
                    .rotate(rotation)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "MERGE FOOTBALL",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "ULTIMATE LEGENDS",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TrophyGold,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(60.dp))

        // Premium Loading status bar
        LinearProgressIndicator(
            color = TurfNeonGreen,
            trackColor = StadiumCardSlate,
            modifier = Modifier
                .width(200.dp)
                .height(6.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Loading Stadium Atmosphere...",
            fontSize = 12.sp,
            color = Color.LightGray
        )
    }
}

// -------------------------------------------------------------
// 2. MAIN MENU (Responsive Stadium Hub)
// -------------------------------------------------------------
@Composable
fun MainMenu(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val dayNightMode by viewModel.dayNightMode.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TOP BAR: Profile Level Status & Currencies
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(StadiumCardSlate)
                    .clickable { viewModel.navigateTo(GameScreen.PROFILE) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(TurfNeonGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${userProfile?.level ?: 1}",
                        color = StadiumDarkSlate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = userProfile?.username ?: "Striker",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "XP: ${userProfile?.xp ?: 0}/${(userProfile?.level ?: 1) * 1000}",
                        color = Color.LightGray,
                        fontSize = 10.sp
                    )
                }
            }

            // Coins & Gems readout
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyBadge(amount = userProfile?.coins ?: 0, icon = Icons.Filled.Star, color = TrophyGold)
                CurrencyBadge(amount = userProfile?.gems ?: 0, icon = Icons.Filled.Bolt, color = ElectricBlue)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // HERO TITLE LOGO
        Text(
            text = "MERGE FOOTBALL",
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = 1.sp
        )
        Text(
            text = "ULTIMATE LEGENDS",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TrophyGold,
            letterSpacing = 5.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // DYNAMIC PREVIEW BASKET SPINNING CARDS
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(Brush.radialGradient(listOf(ElectricBlue.copy(0.2f), Color.Transparent)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            CanvasFootball(tier = 45, modifier = Modifier.size(100.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        // CHOOSE MODE GRID & PLAY BUTTON
        Text(
            text = "Select Arena Challenge Mode",
            color = TurfNeonGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            items(GameMode.values()) { mode ->
                val isSelected = viewModel.currentMode.collectAsStateWithLifecycle().value == mode
                AnimateButton(
                    onClick = { viewModel.selectGameMode(mode) },
                    modifier = Modifier.testTag("mode_select_${mode.name.lowercase()}")
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) TurfNeonGreen.copy(0.15f) else StadiumCardSlate
                        ),
                        modifier = Modifier
                            .width(130.dp)
                            .height(100.dp)
                            .border(
                                2.dp,
                                if (isSelected) TurfNeonGreen else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    GameMode.ENDLESS -> Icons.Filled.SportsSoccer
                                    GameMode.CHALLENGE -> Icons.Filled.EmojiEvents
                                    GameMode.TOURNAMENT -> Icons.Filled.WorkspacePremium
                                    GameMode.DAILY_CHALLENGE -> Icons.Filled.CalendarMonth
                                    GameMode.TIME_ATTACK -> Icons.Filled.Timer
                                    GameMode.HARDCORE -> Icons.Filled.Bolt
                                    GameMode.RELAX -> Icons.Filled.Favorite
                                },
                                contentDescription = mode.name,
                                tint = if (isSelected) TurfNeonGreen else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = mode.name.replace("_", " "),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECONDARY ACTION NAVIGATION FOOTER BAR
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MenuFooterIcon(Icons.Filled.ShoppingBag, "Shop", GameScreen.SHOP, viewModel)
                MenuFooterIcon(Icons.Filled.Assignment, "Missions", GameScreen.MISSIONS, viewModel)
                MenuFooterIcon(Icons.Filled.EmojiEvents, "Trophies", GameScreen.ACHIEVEMENTS, viewModel)
                MenuFooterIcon(Icons.Filled.Leaderboard, "Ranks", GameScreen.LEADERBOARD, viewModel)
                MenuFooterIcon(Icons.Filled.CardGiftcard, "Pass", GameScreen.BATTLE_PASS, viewModel)
                MenuFooterIcon(Icons.Filled.Brightness6, "Atmosphere", null, viewModel) {
                    viewModel.toggleDayNight()
                }
                MenuFooterIcon(Icons.Filled.Settings, "Config", GameScreen.SETTINGS, viewModel)
            }
        }
    }
}

@Composable
fun CurrencyBadge(amount: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(StadiumCardSlate)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "$amount", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun MenuFooterIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    target: GameScreen?,
    viewModel: GameViewModel,
    customAction: (() -> Unit)? = null
) {
    AnimateButton(
        onClick = {
            if (customAction != null) {
                customAction()
            } else if (target != null) {
                viewModel.navigateTo(target)
            }
        },
        modifier = Modifier.testTag("footer_nav_${label.lowercase()}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = TurfNeonGreen, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// -------------------------------------------------------------
// 3. GAMEPLAY SCREEN (60 FPS Physics Field)
// -------------------------------------------------------------
@Composable
fun GameplayScreen(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val score by viewModel.score.collectAsStateWithLifecycle()
    val combo by viewModel.combo.collectAsStateWithLifecycle()
    val nextBallTier by viewModel.nextBallTier.collectAsStateWithLifecycle()
    val isGameOver by viewModel.isGameOver.collectAsStateWithLifecycle()
    val warningActive by viewModel.warningActive.collectAsStateWithLifecycle()
    val warningProgress by viewModel.warningProgress.collectAsStateWithLifecycle()

    val undoCount by viewModel.powerupUndoCount.collectAsStateWithLifecycle()
    val clearCount by viewModel.powerupClearCount.collectAsStateWithLifecycle()
    val shuffleCount by viewModel.powerupShuffleCount.collectAsStateWithLifecycle()
    val magnetCount by viewModel.powerupMagnetCount.collectAsStateWithLifecycle()
    val boosterCount by viewModel.powerupBoosterCount.collectAsStateWithLifecycle()
    val boosterMultiplier by viewModel.boosterMultiplier.collectAsStateWithLifecycle()

    val timeAttackSec by viewModel.timeAttackRemainingSec.collectAsStateWithLifecycle()
    val activeStadiumSkin = userProfile?.activeStadiumSkin ?: "stadium_classic"

    val activeBalls = viewModel.activeBalls
    val particles = viewModel.particles
    val popups = viewModel.popups

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gameplay_root_container")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // TOP PANEL - Score status, Mode & High score
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(StadiumCardSlate)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = viewModel.currentMode.collectAsStateWithLifecycle().value.name.replace("_", " "),
                        color = TrophyGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$score",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    if (boosterMultiplier > 1f) {
                        Text("DOUBLE BOOSTED x2!", color = TrophyGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Next Ball queue view
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NEXT", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                        shape = CircleShape,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CanvasFootball(tier = nextBallTier, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }

            // TIME ATTACK COUNTER INDICATOR
            if (viewModel.currentMode.collectAsStateWithLifecycle().value == GameMode.TIME_ATTACK) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PowerCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "TIME LEFT: ${timeAttackSec}s",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // ACTIVE PITCH PHYSICAL DROPPING ZONE CONTAINER
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(3.dp, getFieldBorderColor(activeStadiumSkin), RoundedCornerShape(16.dp))
                    .background(getFieldGrassColor(activeStadiumSkin))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            // Scale tap X into physics engine bounds (0 to 1000)
                            val logicalX = (offset.x / size.width) * 1000f
                            viewModel.dropBall(logicalX)
                        }
                    }
                    .testTag("physics_playing_canvas")
            ) {
                val boxWidth = maxWidth
                val boxHeight = maxHeight

                // Render Background Football Field Markings (Center circle, penalty boxes etc.)
                FieldMarkingsOverlay(boxWidth, boxHeight, activeStadiumSkin)

                // Render WARNING LINE & Progress
                val warningY = boxHeight * 0.16f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .graphicsLayer { translationY = warningY.toPx() }
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    if (warningActive) Color.Red else Color.White.copy(0.4f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                if (warningActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(warningY)
                            .background(Color.Red.copy(0.12f * warningProgress))
                    )
                }

                // RENDER PHYSICAL BALLS AS CANVAS LAYERS
                activeBalls.forEach { ball ->
                    val renderX = (ball.x / 1000f) * boxWidth.value
                    val renderY = (ball.y / 1500f) * boxHeight.value
                    val renderRadius = (ball.radius / 1000f) * boxWidth.value

                    CanvasFootball(
                        tier = ball.tier,
                        specialType = ball.specialType,
                        modifier = Modifier
                            .size((renderRadius * 2).dp)
                            .graphicsLayer {
                                translationX = (renderX - renderRadius).dp.toPx()
                                translationY = (renderY - renderRadius).dp.toPx()
                            }
                    )
                }

                // RENDER VISUAL EMITTED PARTICLES
                particles.forEach { p ->
                    val renderX = (p.x / 1000f) * boxWidth.value
                    val renderY = (p.y / 1500f) * boxHeight.value
                    Box(
                        modifier = Modifier
                            .size((p.size / 1000f * boxWidth.value).dp)
                            .graphicsLayer {
                                translationX = renderX.dp.toPx()
                                translationY = renderY.dp.toPx()
                                alpha = p.alpha
                            }
                            .background(Color(p.color), CircleShape)
                    )
                }

                // RENDER FLOATING SCORE POPUPS
                popups.forEach { pop ->
                    val renderX = (pop.x / 1000f) * boxWidth.value
                    val renderY = (pop.y / 1500f) * boxHeight.value
                    Text(
                        text = pop.text,
                        color = Color(pop.color),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.graphicsLayer {
                            translationX = renderX.dp.toPx()
                            translationY = renderY.dp.toPx()
                            alpha = pop.alpha
                        }
                    )
                }

                // COMBO POPUP OVERLAY IN CENTER OF SCREEN
                if (combo > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 20.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TrophyGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "COMBO x$combo",
                                color = StadiumDarkSlate,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BOTTOM HUD - Powerup capabilities buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PowerupButton(Icons.Filled.Undo, "Undo", undoCount, viewModel) { viewModel.usePowerupUndo() }
                PowerupButton(Icons.Filled.DeleteSweep, "Clear", clearCount, viewModel) { viewModel.usePowerupEmergencyClear() }
                PowerupButton(Icons.Filled.Shuffle, "Shuffle", shuffleCount, viewModel) { viewModel.usePowerupShuffle() }
                PowerupButton(Icons.Filled.FilterTiltShift, "Magnet", magnetCount, viewModel) { viewModel.usePowerupMagnet() }
                PowerupButton(Icons.Filled.DoubleArrow, "Double", boosterCount, viewModel) { viewModel.usePowerupDoubleScore() }
            }
        }

        // GAME OVER FULL SCREEN OVERLAY DIALOG
        if (isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.75f))
                    .clickable { /* Block taps */ },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .border(3.dp, TrophyGold, RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(28.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Cup",
                            tint = TrophyGold,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "GAME OVER",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "FINAL SCORE",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                        Text(
                            text = "$score",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            color = TurfNeonGreen
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        AnimateButton(
                            onClick = { viewModel.restartGame() },
                            modifier = Modifier.fillMaxWidth().testTag("restart_button")
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = TurfNeonGreen),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "PLAY AGAIN",
                                    color = StadiumDarkSlate,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        AnimateButton(
                            onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                            modifier = Modifier.fillMaxWidth().testTag("menu_button")
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = BorderStroke(2.dp, Color.White),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "MAIN MENU",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FieldMarkingsOverlay(w: Dp, h: Dp, skin: String) {
    val lineColor = when (skin) {
        "stadium_neon" -> Color(0xFF00E5FF).copy(0.25f)
        "stadium_retro" -> Color(0xFFFFD700).copy(0.18f)
        "stadium_galaxy" -> Color(0xFFE040FB).copy(0.25f)
        else -> Color.White.copy(0.25f)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f

        // Draw center soccer line
        drawLine(color = lineColor, start = Offset(0f, cy), end = Offset(size.width, cy), strokeWidth = 3f)

        // Center circle
        drawCircle(color = lineColor, radius = size.width * 0.18f, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(color = lineColor, radius = 6f, center = Offset(cx, cy))

        // Top penalty box outline
        drawRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.15f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.7f, size.height * 0.12f),
            style = Stroke(width = 3f)
        )

        // Bottom penalty box outline
        drawRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.15f, size.height * 0.88f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.7f, size.height * 0.12f),
            style = Stroke(width = 3f)
        )
    }
}

fun getFieldGrassColor(skin: String): Color {
    return when (skin) {
        "stadium_neon" -> Color(0xFF071410)
        "stadium_retro" -> Color(0xFF261205)
        "stadium_galaxy" -> Color(0xFF0C021A)
        else -> Color(0xFF132F1A) // Grass Green
    }
}

fun getFieldBorderColor(skin: String): Color {
    return when (skin) {
        "stadium_neon" -> Color(0xFF00E5FF)
        "stadium_retro" -> Color(0xFFFF9100)
        "stadium_galaxy" -> Color(0xFFE040FB)
        else -> TurfNeonGreen
    }
}

@Composable
fun PowerupButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    viewModel: GameViewModel,
    onClick: () -> Unit
) {
    AnimateButton(onClick = onClick, modifier = Modifier.testTag("powerup_${label.lowercase()}")) {
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.size(60.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = icon, contentDescription = label, tint = TurfNeonGreen, modifier = Modifier.size(24.dp))
                    Text(text = "$count", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 4. SHOP SCREEN (Skins, Themes & Power-ups)
// -------------------------------------------------------------
@Composable
fun ShopScreen(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val coins = userProfile?.coins ?: 0
    val gems = userProfile?.gems ?: 0

    val unlockedSkins by viewModel.unlockedItems.collectAsStateWithLifecycle()

    val shopSkins = listOf(
        ShopItem("skin_default", "Default Classic", 0, 0, "BALL_SKIN", 1),
        ShopItem("skin_electric", "Electric Volt", 1500, 0, "BALL_SKIN", 6),
        ShopItem("skin_frost", "Frost Blizzard", 3000, 0, "BALL_SKIN", 12),
        ShopItem("skin_pyro", "Magma Fire", 5000, 25, "BALL_SKIN", 18),
        ShopItem("skin_cosmic", "Cosmic Eclipse", 8000, 50, "BALL_SKIN", 24),
        ShopItem("skin_legend", "Gold Medalist", 15000, 100, "BALL_SKIN", 50),
        ShopItem("stadium_classic", "Turf Field", 0, 0, "STADIUM_SKIN", 1),
        ShopItem("stadium_neon", "Neon Grid", 4000, 20, "STADIUM_SKIN", 5),
        ShopItem("stadium_retro", "Retro Clay", 6000, 30, "STADIUM_SKIN", 10),
        ShopItem("stadium_galaxy", "Void Nebula", 12000, 80, "STADIUM_SKIN", 20)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // HEADER ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("LEGENDARY SHOP", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyBadge(coins, Icons.Filled.Star, TrophyGold)
                CurrencyBadge(gems, Icons.Filled.Bolt, ElectricBlue)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CATEGORY SWITCHER CARDS
        Text("Customize visual styles & arenas", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shopSkins) { item ->
                val isUnlocked = unlockedSkins.any { it.itemId == item.id }
                val isEquipped = when (item.type) {
                    "BALL_SKIN" -> userProfile?.activeBallSkin == item.id
                    "STADIUM_SKIN" -> userProfile?.activeStadiumSkin == item.id
                    else -> false
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.Black.copy(0.3f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.type == "BALL_SKIN") {
                                    CanvasFootball(tier = item.tierPreview, modifier = Modifier.size(38.dp))
                                } else {
                                    Icon(imageVector = Icons.Filled.Landscape, contentDescription = null, tint = TurfNeonGreen, modifier = Modifier.size(32.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = item.type.replace("_", " "), color = Color.LightGray, fontSize = 11.sp)
                            }
                        }

                        // Buy vs Equip Controls
                        if (isUnlocked) {
                            AnimateButton(
                                onClick = { viewModel.changeActiveSkin(item.id, item.type) }
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isEquipped) TurfNeonGreen else Color.Transparent
                                    ),
                                    border = BorderStroke(1.5.dp, TurfNeonGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isEquipped) "EQUIPPED" else "EQUIP",
                                        color = if (isEquipped) StadiumDarkSlate else TurfNeonGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            AnimateButton(
                                onClick = { viewModel.purchaseItem(item.id, item.type, item.costCoins, item.costGems) }
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = TrophyGold),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.costGems > 0) Icons.Filled.Bolt else Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = StadiumDarkSlate,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (item.costGems > 0) "${item.costGems} G" else "${item.costCoins} C",
                                            color = StadiumDarkSlate,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ShopItem(
    val id: String,
    val name: String,
    val costCoins: Int,
    val costGems: Int,
    val type: String,
    val tierPreview: Int
)

// -------------------------------------------------------------
// 5. MISSIONS SCREEN (Challenges & Logins)
// -------------------------------------------------------------
@Composable
fun MissionsScreen(viewModel: GameViewModel) {
    val listMissions by viewModel.missions.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("MISSION HQ", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.REWARDS_CENTER) }) {
                Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = "Logins", tint = TrophyGold, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Complete daily drills to earn resources", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(listMissions) { mission ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (mission.type) {
                                                    "DAILY" -> TurfNeonGreen.copy(0.2f)
                                                    "WEEKLY" -> ElectricBlue.copy(0.2f)
                                                    else -> TrophyGold.copy(0.2f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = mission.type,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (mission.type) {
                                                "DAILY" -> TurfNeonGreen
                                                "WEEKLY" -> ElectricBlue
                                                else -> TrophyGold
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = mission.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(text = mission.description, color = Color.LightGray, fontSize = 11.sp)
                            }

                            // Claim actions
                            if (mission.isClaimed) {
                                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = TurfNeonGreen, modifier = Modifier.size(28.dp))
                            } else if (mission.isCompleted) {
                                AnimateButton(onClick = { viewModel.collectMissionReward(mission) }) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = TurfNeonGreen),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "CLAIM",
                                            color = StadiumDarkSlate,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "${mission.currentCount}/${mission.targetCount}",
                                    color = Color.LightGray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (!mission.isClaimed) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val progress = mission.currentCount.toFloat() / mission.targetCount.toFloat()
                            LinearProgressIndicator(
                                progress = { Math.min(1f, progress) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape),
                                color = TurfNeonGreen,
                                trackColor = Color.Black.copy(0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 6. ACHIEVEMENTS SCREEN (The 100 Hall of Fame)
// -------------------------------------------------------------
@Composable
fun AchievementsScreen(viewModel: GameViewModel) {
    val listAchievements by viewModel.achievements.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("HALL OF ACHIEVEMENTS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(
                text = "${listAchievements.count { it.isUnlocked }}/100",
                color = TrophyGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Uncover 100 strategic milestones", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listAchievements) { ach ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        if (ach.isUnlocked) TrophyGold.copy(0.15f) else Color.DarkGray.copy(0.2f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (ach.isUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (ach.isUnlocked) TrophyGold else Color.Gray,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = ach.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = ach.description, color = Color.LightGray, fontSize = 10.sp)
                            }
                        }

                        // Claim or Reward Details
                        if (ach.isClaimed) {
                            Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = TurfNeonGreen, modifier = Modifier.size(20.dp))
                        } else if (ach.isUnlocked) {
                            AnimateButton(onClick = { viewModel.collectAchievementReward(ach) }) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = TrophyGold),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "CLAIM",
                                        color = StadiumDarkSlate,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(10.dp))
                                Text(text = "+${ach.gemReward}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 7. LEADERBOARDS (Simulated Online Standings)
// -------------------------------------------------------------
@Composable
fun LeaderboardScreen(viewModel: GameViewModel) {
    val rankingList = viewModel.onlineLeaderboard

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("GLOBAL LEADERBOARD", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            AnimateButton(onClick = { viewModel.refreshLeaderboard() }) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh", tint = TurfNeonGreen, modifier = Modifier.size(26.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Live tournament cup divisions", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rankingList) { entry ->
                val isSelf = entry.isUser
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelf) TurfNeonGreen.copy(0.18f) else StadiumCardSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        when (entry.rank) {
                                            1 -> TrophyGold.copy(alpha = 0.25f)
                                            2 -> Color.LightGray.copy(alpha = 0.25f)
                                            3 -> Color(0xFFCD7F32).copy(alpha = 0.25f)
                                            else -> Color.Black.copy(alpha = 0.2f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${entry.rank}",
                                    color = when (entry.rank) {
                                        1 -> TrophyGold
                                        2 -> Color.LightGray
                                        3 -> Color(0xFFCD7F32)
                                        else -> Color.White
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = entry.name,
                                color = if (isSelf) TurfNeonGreen else Color.White,
                                fontWeight = if (isSelf) FontWeight.Black else FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${entry.score}",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(imageVector = Icons.Filled.SportsSoccer, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 8. BATTLE PASS (100-Level Free/Premium Track)
// -------------------------------------------------------------
@Composable
fun BattlePassScreen(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val hasPremium = userProfile?.battlePassPurchased ?: false
    val rewardsList by viewModel.battlePassRewards.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("LEGENDARY BATTLE PASS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasPremium) TrophyGold else StadiumCardSlate)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (hasPremium) "PREMIUM" else "FREE",
                    color = if (hasPremium) StadiumDarkSlate else Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PREMIUM UNLOCK CALL TO ACTION CARD
        if (!hasPremium) {
            Card(
                colors = CardDefaults.cardColors(containerColor = TrophyGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Upgrade to Premium Pass!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = StadiumDarkSlate
                    )
                    Text(
                        text = "Unlock all 100 gold tiers & legendary cosmetic trails.",
                        fontSize = 11.sp,
                        color = StadiumDarkSlate.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimateButton(
                        onClick = { viewModel.purchasePremiumPass() }
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = StadiumDarkSlate),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "UNLOCK FOR 40 GEMS",
                                color = TrophyGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Text("Progress Tier Levels", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rewardsList.take(20)) { tier -> // Take 20 levels as showcase of the full 100 levels
                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(TurfNeonGreen.copy(0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${tier.level}",
                                        color = TurfNeonGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = "Tier Level Reward", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "Free: 100 Coins | Premium: 5 Gems", color = Color.LightGray, fontSize = 11.sp)
                                }
                            }

                            // Claims
                            AnimateButton(
                                onClick = { viewModel.claimBattlePassReward(tier) }
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (tier.freeClaimed) Color.DarkGray else TurfNeonGreen
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (tier.freeClaimed) "CLAIMED" else "CLAIM",
                                        color = if (tier.freeClaimed) Color.Gray else StadiumDarkSlate,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 9. PROFILE & PRESTIGE
// -------------------------------------------------------------
@Composable
fun ProfileScreen(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Avatar Profile Badge
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(Brush.radialGradient(listOf(TurfNeonGreen, Color.Transparent)), CircleShape)
            )
            Icon(imageVector = Icons.Filled.AccountBox, contentDescription = null, tint = TurfNeonGreen, modifier = Modifier.size(80.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = userProfile?.username ?: "Anonymous Striker",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.Stars, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Prestige Tier: ${userProfile?.prestige ?: 0}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TrophyGold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Level & Progress details
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Account Level", color = Color.LightGray, fontSize = 12.sp)
                    Text("Level ${userProfile?.level ?: 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                val progress = (userProfile?.xp ?: 0).toFloat() / ((userProfile?.level ?: 1) * 1000).toFloat()
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = TurfNeonGreen,
                    trackColor = Color.Black.copy(0.3f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${userProfile?.xp ?: 0}/${(userProfile?.level ?: 1) * 1000} XP to next level",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PRESTIGE BUTTON resets Level and adds a star multiplier
        Card(
            colors = CardDefaults.cardColors(containerColor = TurfNeonGreen.copy(0.12f)),
            border = BorderStroke(2.dp, TurfNeonGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Perform Profile Prestige Reset",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = TurfNeonGreen
                )
                Text(
                    text = "Requires Level 25. Resets account to level 1, but awards a permanent +20% coins prestige multipliers.",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                AnimateButton(
                    onClick = { viewModel.performPrestige() }
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TurfNeonGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ACTIVATE PRESTIGE RESET",
                            color = StadiumDarkSlate,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimateButton(
            onClick = { viewModel.navigateTo(GameScreen.STATISTICS) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.BarChart, contentDescription = null, tint = TurfNeonGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("VIEW FULL MATCH STATISTICS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 10. STATISTICS DASHBOARD
// -------------------------------------------------------------
@Composable
fun StatisticsScreen(viewModel: GameViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.PROFILE) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("MATCH RECORD ARCHIVES", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // STATS READOUT CARDS
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            item { StatCard("HighScore", "${profile?.highscore ?: 0}") }
            item { StatCard("Total Merges", "${profile?.totalMerges ?: 0}") }
            item { StatCard("Max Combo Rec", "${profile?.comboRecord ?: 0}") }
            item { StatCard("Max Ball Tier Unlocked", "${profile?.highestTierReached ?: 1}") }
            item { StatCard("Coins Won Total", "${profile?.coinsEarned ?: 0}") }
            item { StatCard("Gems Claimed", "${profile?.gemsEarned ?: 0}") }
            item { StatCard("Active Time", "${(profile?.totalPlayTimeSec ?: 0) / 60}m") }
            item { StatCard("Critical Merges", "${profile?.criticalMergeRecord ?: 0}") }
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = TurfNeonGreen, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
    }
}

// -------------------------------------------------------------
// 11. EVENT CENTER & SPIN WHEEL
// -------------------------------------------------------------
@Composable
fun EventCenterScreen(viewModel: GameViewModel) {
    val isSpinning by viewModel.isSpinning.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // Interactive Spinning animation
    val rotation = remember { Animatable(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("STADIUM SPIN WHEEL", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("Spin daily for unique soccer powerups", color = TurfNeonGreen, fontSize = 12.sp, modifier = Modifier.padding(bottom = 24.dp))

        Box(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer { rotationZ = rotation.value },
            contentAlignment = Alignment.Center
        ) {
            // Draw beautiful multicolored spin slices
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                val colors = listOf(Color(0xFF00E676), Color(0xFF2979FF), Color(0xFFFFD700), Color(0xFFFF1744), Color(0xFF9C27B0), Color(0xFF00E5FF))
                for (i in 0 until 6) {
                    drawArc(
                        color = colors[i],
                        startAngle = i * 60f,
                        sweepAngle = 60f,
                        useCenter = true,
                        size = size
                    )
                }

                // Draw central spinner pin
                drawCircle(color = Color.White, radius = 24f, center = center)
                drawCircle(color = StadiumDarkSlate, radius = 12f, center = center)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AnimateButton(
            onClick = {
                if (!isSpinning) {
                    scope.launch {
                        // Start programmatic deceleration spin animation
                        rotation.animateTo(
                            targetValue = rotation.value + 1440f + (0..360).random(),
                            animationSpec = tween(2000, easing = LinearOutSlowInEasing)
                        )
                        viewModel.claimDailySpinWheel()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(0.7f).testTag("spin_wheel_button")
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSpinning) Color.DarkGray else TurfNeonGreen
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isSpinning) "SPINNING..." else "SPIN FOR PRIZE",
                    color = StadiumDarkSlate,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 12. REWARDS CENTER (7-Day Daily Calendar Calendar)
// -------------------------------------------------------------
@Composable
fun RewardsCenterScreen(viewModel: GameViewModel) {
    val dailyCalendarList = listOf(
        RewardDay(1, "100 Coins", Icons.Filled.Star, false),
        RewardDay(2, "200 XP", Icons.Filled.BarChart, false),
        RewardDay(3, "5 Gems", Icons.Filled.Bolt, false),
        RewardDay(4, "Shuffle powerup", Icons.Filled.Shuffle, false),
        RewardDay(5, "300 Coins", Icons.Filled.Star, false),
        RewardDay(6, "10 Gems", Icons.Filled.Bolt, false),
        RewardDay(7, "ULTIMATE BALL SKIN", Icons.Filled.SportsSoccer, false)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MISSIONS) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("DAILY LOGIN CALENDAR", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Consecutive login strike multipliers", color = TurfNeonGreen, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(dailyCalendarList) { day ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(TurfNeonGreen.copy(0.12f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = day.icon, contentDescription = null, tint = TurfNeonGreen, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Day ${day.dayNum}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = day.prize, color = TrophyGold, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                            }
                        }

                        AnimateButton(
                            onClick = { viewModel.claimDailyRewardCalendar(day.dayNum) }
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = TurfNeonGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "CLAIM",
                                    color = StadiumDarkSlate,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class RewardDay(
    val dayNum: Int,
    val prize: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val claimed: Boolean
)

// -------------------------------------------------------------
// 13. SYSTEM CONFIG/SETTINGS
// -------------------------------------------------------------
@Composable
fun SettingsScreen(viewModel: GameViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val soundOn = userProfile?.soundOn ?: true
    val vibrationOn = userProfile?.vibrationOn ?: true
    val highFPS = userProfile?.highFPS ?: true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimateButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("STADIUM CONFIG", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sound settings card
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("GAME SOUNDS", color = TurfNeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Synthesizer", color = Color.White, fontSize = 14.sp)
                    Switch(
                        checked = soundOn,
                        onCheckedChange = { viewModel.setSoundSetting(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TurfNeonGreen)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Vibration settings
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("FEEDBACK & HAPTICS", color = TurfNeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tactile Click Vibrations", color = Color.White, fontSize = 14.sp)
                    Switch(
                        checked = vibrationOn,
                        onCheckedChange = { viewModel.setVibrationSetting(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TurfNeonGreen)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Performance mode
        Card(
            colors = CardDefaults.cardColors(containerColor = StadiumCardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("PERFORMANCE", color = TurfNeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("60 FPS Mode (Uncapped)", color = Color.White, fontSize = 14.sp)
                    Switch(
                        checked = highFPS,
                        onCheckedChange = { viewModel.setHighFPSSetting(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = TurfNeonGreen)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Merge Football: Ultimate Legends v1.0.0\nProgrammed Offline-First",
            color = Color.Gray,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
