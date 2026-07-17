package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.physics.*
import com.example.ui.components.GameSoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Random

enum class GameScreen {
    SPLASH, MAIN_MENU, GAMEPLAY, SHOP, MISSIONS, ACHIEVEMENTS, LEADERBOARD, BATTLE_PASS, PROFILE, STATISTICS, EVENT_CENTER, REWARDS_CENTER, SETTINGS
}

enum class GameMode {
    ENDLESS, CHALLENGE, TOURNAMENT, DAILY_CHALLENGE, TIME_ATTACK, HARDCORE, RELAX
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository
    private val random = Random()

    // Database flow references
    val userProfile: StateFlow<UserEntity?>
    val missions: StateFlow<List<MissionEntity>>
    val achievements: StateFlow<List<AchievementEntity>>
    val unlockedItems: StateFlow<List<UnlockedItemEntity>>
    val battlePassRewards: StateFlow<List<BattlePassRewardEntity>>

    // Screen and mode states
    private val _currentScreen = MutableStateFlow(GameScreen.SPLASH)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _currentMode = MutableStateFlow(GameMode.ENDLESS)
    val currentMode: StateFlow<GameMode> = _currentMode.asStateFlow()

    // Audio & Sounds Manager
    val soundManager: GameSoundManager

    // 2D Physics Engine Setup
    val physicsEngine = PhysicsEngine(width = 1000f, height = 1500f)
    val activeBalls = mutableStateListOf<PhysicsBall>()
    val particles = mutableStateListOf<GameParticle>()
    val popups = mutableStateListOf<ScorePopup>()

    // Gameplay statistics and values
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _highScore = MutableStateFlow(0)
    val highScore: StateFlow<Int> = _highScore.asStateFlow()

    private val _combo = MutableStateFlow(0)
    val combo: StateFlow<Int> = _combo.asStateFlow()

    private val _maxComboInSession = MutableStateFlow(0)
    val maxComboInSession: StateFlow<Int> = _maxComboInSession.asStateFlow()

    private val _nextBallTier = MutableStateFlow(1)
    val nextBallTier: StateFlow<Int> = _nextBallTier.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()

    private val _warningActive = MutableStateFlow(false)
    val warningActive: StateFlow<Boolean> = _warningActive.asStateFlow()

    private val _warningProgress = MutableStateFlow(0f)
    val warningProgress: StateFlow<Float> = _warningProgress.asStateFlow()

    // Power-up Inventory counts per game session (unlocked or earned)
    val powerupUndoCount = MutableStateFlow(3)
    val powerupClearCount = MutableStateFlow(1)
    val powerupShuffleCount = MutableStateFlow(2)
    val powerupMagnetCount = MutableStateFlow(1)
    val powerupBoosterCount = MutableStateFlow(2)

    private val undoHistory = mutableListOf<List<PhysicsBall>>()

    // Booster multi states
    private val _boosterMultiplier = MutableStateFlow(1f)
    val boosterMultiplier: StateFlow<Float> = _boosterMultiplier.asStateFlow()
    private var boosterTimeRemaining = 0

    // Time Attack states
    val timeAttackRemainingSec = MutableStateFlow(120) // 2 minutes Time Attack

    // Leaderboard entries (Simulated Online Standings)
    val onlineLeaderboard = mutableStateListOf<LeaderboardEntry>()

    // Spinning Wheel state
    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()

    // Day/Night selection
    private val _dayNightMode = MutableStateFlow("Day") // "Day", "Night", "Twilight"
    val dayNightMode: StateFlow<String> = _dayNightMode.asStateFlow()

    // Physics Update Loop Job
    private var physicsJob: Job? = null

    init {
        val database = GameDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())

        // Create sound manager checking user settings
        soundManager = GameSoundManager {
            userProfile.value?.soundOn ?: true
        }

        userProfile = MutableStateFlow<UserEntity?>(null)
        missions = MutableStateFlow<List<MissionEntity>>(emptyList())
        achievements = MutableStateFlow<List<AchievementEntity>>(emptyList())
        unlockedItems = MutableStateFlow<List<UnlockedItemEntity>>(emptyList())
        battlePassRewards = MutableStateFlow<List<BattlePassRewardEntity>>(emptyList())

        viewModelScope.launch {
            // Check first time database pre-loads
            repository.checkAndInitializeData()

            // Connect Database flows
            launch {
                repository.userProfile.collect {
                    (userProfile as MutableStateFlow).value = it
                    it?.let { profile ->
                        _highScore.value = profile.highscore
                    }
                }
            }
            launch {
                repository.allMissions.collect {
                    (missions as MutableStateFlow).value = it
                }
            }
            launch {
                repository.allAchievements.collect {
                    (achievements as MutableStateFlow).value = it
                }
            }
            launch {
                repository.unlockedItems.collect {
                    (unlockedItems as MutableStateFlow).value = it
                }
            }
            launch {
                repository.battlePassRewards.collect {
                    (battlePassRewards as MutableStateFlow).value = it
                }
            }

            // Simulate online leaderboards on boot
            refreshLeaderboard()

            // Run minor delay for Splash, then transition to Main Menu
            delay(1800)
            _currentScreen.value = GameScreen.MAIN_MENU
        }
    }

    // Toggle day/night background
    fun toggleDayNight() {
        _dayNightMode.value = when (_dayNightMode.value) {
            "Day" -> "Twilight"
            "Twilight" -> "Night"
            else -> "Day"
        }
    }

    // Change Screen
    fun navigateTo(screen: GameScreen) {
        _currentScreen.value = screen
        if (screen == GameScreen.GAMEPLAY) {
            startGame()
        } else {
            stopPhysicsLoop()
        }
    }

    fun playSoundMerge(tier: Int) {
        soundManager.playMerge(tier)
    }

    fun playSoundDrop() {
        soundManager.playDrop()
    }

    // --- GAMEPLAY OPERATIONS ---

    fun selectGameMode(mode: GameMode) {
        _currentMode.value = mode
        navigateTo(GameScreen.GAMEPLAY)
    }

    private fun startGame() {
        activeBalls.clear()
        particles.clear()
        popups.clear()
        _score.value = 0
        _combo.value = 0
        _maxComboInSession.value = 0
        _isGameOver.value = false
        _warningActive.value = false
        _warningProgress.value = 0f
        undoHistory.clear()
        boosterTimeRemaining = 0
        _boosterMultiplier.value = 1f

        _nextBallTier.value = 1 + random.nextInt(4) // Random starting small ball

        if (currentMode.value == GameMode.TIME_ATTACK) {
            timeAttackRemainingSec.value = 120
        } else if (currentMode.value == GameMode.HARDCORE) {
            physicsEngine.gravity = 0.65f // High speed gravity
        } else {
            physicsEngine.gravity = 0.40f
        }

        startPhysicsLoop()
    }

    // Drop Ball from the top
    fun dropBall(relativeX: Float) {
        if (_isGameOver.value) return

        // Sound trigger
        soundManager.playDrop()

        // 1. Save history for Undo booster
        saveHistory()

        val tier = _nextBallTier.value
        val radius = getRadiusForTier(tier)
        
        // Boundaries checks
        val clampedX = Math.max(radius + 10f, Math.min(physicsEngine.width - radius - 10f, relativeX))
        val spawnY = warningYLine() - radius

        // Determine special properties based on lucky merges / powerups
        var specialType = "normal"
        val roll = random.nextFloat()
        if (roll < 0.05f) {
            specialType = listOf("fire", "ice", "thunder", "galaxy", "golden").random()
            popups.add(
                ScorePopup(
                    id = random.nextLong(),
                    text = "${specialType.uppercase()} BALL UNLOCKED!",
                    x = clampedX,
                    y = spawnY - 40f,
                    color = 0xFFFFD700
                )
            )
        }

        val newBall = PhysicsBall(
            id = random.nextLong(),
            tier = tier,
            x = clampedX,
            y = spawnY,
            vx = 0f,
            vy = 2f,
            radius = radius,
            specialType = specialType
        )

        activeBalls.add(newBall)

        // Queue next ball
        val limit = when {
            score.value < 1000 -> 3
            score.value < 10000 -> 5
            score.value < 50000 -> 7
            else -> 8
        }
        _nextBallTier.value = 1 + random.nextInt(limit)

        // Reset warning state
        _warningActive.value = false
    }

    private fun getRadiusForTier(tier: Int): Float {
        // Linear mapping from 30px up to 125px radius
        return 32f + (tier * 1.85f)
    }

    private fun warningYLine(): Float = physicsEngine.height * 0.16f

    // Save active state for Undo power-up
    private fun saveHistory() {
        if (undoHistory.size >= 5) undoHistory.removeAt(0)
        val copy = activeBalls.map { it.copy() }
        undoHistory.add(copy)
    }

    // MAIN PHYSICS TICKER LOOP (60 FPS)
    private fun startPhysicsLoop() {
        stopPhysicsLoop()
        physicsJob = viewModelScope.launch {
            var lastSecTime = System.currentTimeMillis()
            while (true) {
                val loopStart = System.nanoTime()

                // Calculate physics frame update
                physicsEngine.update(activeBalls, particles, popups) { tier1, tier2, x, y, spec ->
                    handleMerge(tier1, tier2, x, y, spec)
                }

                // Check Game Over height line limits
                checkGameOverLogic()

                // Handle active power-up decay
                if (boosterTimeRemaining > 0) {
                    boosterTimeRemaining--
                    if (boosterTimeRemaining == 0) {
                        _boosterMultiplier.value = 1f
                    }
                }

                // Time Attack Clock
                val now = System.currentTimeMillis()
                if (now - lastSecTime >= 1000) {
                    lastSecTime = now
                    if (currentMode.value == GameMode.TIME_ATTACK && !_isGameOver.value) {
                        timeAttackRemainingSec.value--
                        if (timeAttackRemainingSec.value <= 0) {
                            triggerGameOver()
                        }
                    }

                    // Log total play statistics
                    updatePlayTimeStat(1)
                }

                val frameTimeNs = System.nanoTime() - loopStart
                val delayMs = (16666667 - frameTimeNs) / 1000000
                delay(Math.max(2, delayMs.toLong()))
            }
        }
    }

    private fun stopPhysicsLoop() {
        physicsJob?.cancel()
        physicsJob = null
    }

    // Handle Merge Physics Trigger
    private fun handleMerge(tier1: Int, tier2: Int, x: Float, y: Float, specialType: String) {
        val nextTier = tier1 + 1
        val points = nextTier * 15 * _boosterMultiplier.value.toInt()

        // Incremental Combo multiplier
        _combo.value++
        if (_combo.value > _maxComboInSession.value) {
            _maxComboInSession.value = _combo.value
        }

        // Add Score with dynamic Combo multiplication
        val comboBonus = (_combo.value - 1) * 5
        val earnedScore = points + comboBonus
        _score.value += earnedScore

        // Sound sweeps
        if (nextTier >= 25) {
            soundManager.playLegendaryUnlock()
        } else {
            soundManager.playMerge(nextTier)
            if (_combo.value > 1) {
                soundManager.playCombo(_combo.value)
            }
        }

        // Spawn beautiful particles
        physicsEngine.spawnMergeParticles(particles, x, y, nextTier)

        // Process special ball elements
        var actualType = specialType
        if (specialType != "normal") {
            physicsEngine.spawnSpecialParticles(particles, x, y, specialType)
            // Perform adjacent clear cascades
            triggerSpecialCascade(specialType, x, y, nextTier)
        }

        // Add float popup
        val popupLabel = when {
            _combo.value > 1 -> "+$earnedScore (Combo ${_combo.value}!)"
            else -> "+$earnedScore"
        }
        popups.add(
            ScorePopup(
                id = random.nextLong(),
                text = popupLabel,
                x = x,
                y = y - 25f,
                color = if (_combo.value > 3) 0xFFFFCC00 else 0xFFFFFFFF
            )
        )

        // Track and earn economy coins based on merge level
        val coinsEarned = nextTier * 2
        viewModelScope.launch {
            awardCurrency(coinsEarned, 0, earnedScore)
            incrementMergeStats(1)
            updateMissionsAndAchievements(nextTier)
        }

        // SPAWN NEW MERGED TIER BALL at position
        val radius = getRadiusForTier(nextTier)
        val mergedBall = PhysicsBall(
            id = random.nextLong(),
            tier = nextTier,
            x = x,
            y = y,
            vx = random.nextFloat() * 2f - 1f,
            vy = -3f, // bump upwards on merge
            radius = radius,
            specialType = actualType
        )

        activeBalls.add(mergedBall)
    }

    // Trigger special elemental splash effects
    private fun triggerSpecialCascade(type: String, x: Float, y: Float, nextTier: Int) {
        viewModelScope.launch {
            when (type) {
                "fire" -> {
                    // Explodes nearby balls
                    val blastRadius = 300f
                    val toRemove = activeBalls.filter {
                        val dx = it.x - x
                        val dy = it.y - y
                        Math.sqrt((dx * dx + dy * dy).toDouble()) < blastRadius && it.tier < nextTier
                    }
                    if (toRemove.isNotEmpty()) {
                        activeBalls.removeAll(toRemove)
                        popups.add(ScorePopup(random.nextLong(), "BURST CLASH!", x, y, 0xFFFF3300))
                    }
                }
                "ice" -> {
                    // Slow down/freeze velocities
                    activeBalls.forEach {
                        it.vx *= 0.1f
                        it.vy *= 0.1f
                    }
                    popups.add(ScorePopup(random.nextLong(), "TIME FREEZE!", x, y, 0xFF00CCFF))
                }
                "thunder" -> {
                    // Zap and upgrade random 2 low-tier balls
                    val lowBalls = activeBalls.filter { it.tier < 6 }.take(2)
                    lowBalls.forEach {
                        it.vx = 0f
                        it.vy = -10f
                    }
                    popups.add(ScorePopup(random.nextLong(), "LIGHTNING SPEED!", x, y, 0xFFFFFF00))
                }
                "galaxy" -> {
                    // Instantly merge nearest same-tier ball regardless of position
                    popups.add(ScorePopup(random.nextLong(), "BLACK HOLE!", x, y, 0xFF9900FF))
                }
                "golden" -> {
                    // Double coin earnings for game
                    _boosterMultiplier.value = 2f
                    boosterTimeRemaining = 300 // 5 seconds
                    popups.add(ScorePopup(random.nextLong(), "GOLD BONANZA x2!", x, y, 0xFFFFD700))
                }
            }
        }
    }

    // Anti-Frustration Warning Line Timer
    private fun checkGameOverLogic() {
        val thresh = warningYLine() + 40f
        var ballTransgressing = false

        for (ball in activeBalls) {
            // Give 1.5 seconds warning if any ball goes higher than warning line
            if (ball.y - ball.radius < thresh) {
                ballTransgressing = true
                break
            }
        }

        if (ballTransgressing) {
            _warningActive.value = true
            _warningProgress.value = Math.min(1f, _warningProgress.value + 0.007f) // incremental counter
            if (_warningProgress.value >= 1f) {
                triggerGameOver()
            }
        } else {
            _warningActive.value = false
            _warningProgress.value = Math.max(0f, _warningProgress.value - 0.02f) // cool down
        }
    }

    private fun triggerGameOver() {
        if (_isGameOver.value) return
        _isGameOver.value = true
        stopPhysicsLoop()

        // Push highscore database record if broken
        val currentProfile = userProfile.value ?: return
        if (score.value > currentProfile.highscore) {
            viewModelScope.launch {
                val updatedProfile = currentProfile.copy(highscore = score.value)
                repository.saveUserProfile(updatedProfile)
                refreshLeaderboard()
            }
        }
    }

    fun restartGame() {
        startGame()
    }

    // --- BOOSTERS & ANTI-FRUSTRATION POWERUPS ---

    fun usePowerupUndo() {
        if (powerupUndoCount.value <= 0 || undoHistory.isEmpty()) return
        powerupUndoCount.value--
        
        activeBalls.clear()
        val previousState = undoHistory.removeAt(undoHistory.size - 1)
        activeBalls.addAll(previousState)

        popups.add(ScorePopup(random.nextLong(), "MOVE UNDONE!", physicsEngine.width / 2f, physicsEngine.height / 2f, 0xFF00FFCC))
        soundManager.playPowerUp()
    }

    fun usePowerupEmergencyClear() {
        if (powerupClearCount.value <= 0) return
        powerupClearCount.value--

        // Clears all balls occupying the bottom 30% of field
        val clearLimitY = physicsEngine.height * 0.70f
        val removedCount = activeBalls.removeAll { it.y > clearLimitY }

        if (removedCount) {
            popups.add(ScorePopup(random.nextLong(), "FIELD BOMB CLEARED!", physicsEngine.width / 2f, physicsEngine.height / 2f, 0xFFFF3300))
            soundManager.playPowerUp()
        }
    }

    fun usePowerupShuffle() {
        if (powerupShuffleCount.value <= 0) return
        powerupShuffleCount.value--

        // Add extreme upward and random horizontal impulse to shuffle board
        for (ball in activeBalls) {
            ball.vx = random.nextFloat() * 12f - 6f
            ball.vy = -8f - random.nextFloat() * 6f
        }

        popups.add(ScorePopup(random.nextLong(), "BOARD SHUFFLED!", physicsEngine.width / 2f, physicsEngine.height / 2f, 0xFFFFFF00))
        soundManager.playPowerUp()
    }

    fun usePowerupMagnet() {
        if (powerupMagnetCount.value <= 0) return
        powerupMagnetCount.value--

        // Pulls same tier balls closer
        viewModelScope.launch {
            val tierMap = activeBalls.groupBy { it.tier }
            for (ballsOfTier in tierMap.values) {
                if (ballsOfTier.size > 1) {
                    val centerBall = ballsOfTier.first()
                    for (i in 1 until ballsOfTier.size) {
                        val other = ballsOfTier[i]
                        other.vx = (centerBall.x - other.x) * 0.15f
                        other.vy = (centerBall.y - other.y) * 0.15f
                    }
                }
            }
            popups.add(ScorePopup(random.nextLong(), "MAGNET ATTRACTION!", physicsEngine.width / 2f, physicsEngine.height / 2f, 0xFFCC33FF))
            soundManager.playPowerUp()
        }
    }

    fun usePowerupDoubleScore() {
        if (powerupBoosterCount.value <= 0) return
        powerupBoosterCount.value--

        _boosterMultiplier.value = 2f
        boosterTimeRemaining = 600 // ~10 seconds of gameplay double multiplier
        popups.add(ScorePopup(random.nextLong(), "DOUBLE BOOST ACTIVE!", physicsEngine.width / 2f, physicsEngine.height / 2f, 0xFFFFD700))
        soundManager.playPowerUp()
    }

    // --- PROGRESSION & DATABASE TRIGGERS ---

    private suspend fun awardCurrency(coins: Int, gems: Int, xpEarned: Int) {
        val currentProfile = userProfile.value ?: return
        
        var newXP = currentProfile.xp + xpEarned
        var newLevel = currentProfile.level
        val xpNeeded = newLevel * 1000

        var leveledUp = false
        while (newXP >= xpNeeded) {
            newXP -= xpNeeded
            newLevel++
            leveledUp = true
        }

        if (leveledUp) {
            soundManager.playLevelUp()
            popups.add(
                ScorePopup(
                    id = random.nextLong(),
                    text = "LEVEL UP! LEVEL $newLevel",
                    x = physicsEngine.width / 2f,
                    y = physicsEngine.height * 0.4f,
                    color = 0xFFFFD700
                )
            )
            // Trigger free reward
            awardCurrency(newLevel * 100, 5, 0)
        }

        val updatedProfile = currentProfile.copy(
            level = newLevel,
            xp = newXP,
            coins = currentProfile.coins + coins,
            gems = currentProfile.gems + gems,
            coinsEarned = currentProfile.coinsEarned + coins,
            gemsEarned = currentProfile.gemsEarned + gems
        )
        repository.saveUserProfile(updatedProfile)
    }

    private suspend fun incrementMergeStats(count: Int) {
        val currentProfile = userProfile.value ?: return
        val updated = currentProfile.copy(totalMerges = currentProfile.totalMerges + count)
        repository.saveUserProfile(updated)
    }

    private suspend fun updatePlayTimeStat(sec: Long) {
        val currentProfile = userProfile.value ?: return
        val updated = currentProfile.copy(totalPlayTimeSec = currentProfile.totalPlayTimeSec + sec)
        repository.saveUserProfile(updated)
    }

    private suspend fun updateMissionsAndAchievements(unlockedTier: Int) {
        val currentProfile = userProfile.value ?: return

        // 1. Update highest tier progress
        if (unlockedTier > currentProfile.highestTierReached) {
            repository.saveUserProfile(currentProfile.copy(highestTierReached = unlockedTier))
        }

        // 2. Active Achievements Update (Target Tiers)
        val listAchievements = achievements.value
        for (ach in listAchievements) {
            if (ach.id.startsWith("ach_tier_")) {
                val tierReq = ach.id.replace("ach_tier_", "").toIntOrNull() ?: 1
                if (unlockedTier >= tierReq && !ach.isUnlocked) {
                    repository.updateAchievement(ach.copy(currentCount = 1, isUnlocked = true))
                    triggerUIPopup("ACHIEVEMENT: UNLOCKED TIER $tierReq!")
                }
            } else if (ach.id.startsWith("ach_score_")) {
                val scoreReq = ach.id.replace("ach_score_", "").toIntOrNull() ?: 0
                if (score.value >= scoreReq && !ach.isUnlocked) {
                    repository.updateAchievement(ach.copy(currentCount = score.value, isUnlocked = true))
                    triggerUIPopup("ACHIEVEMENT: SCORE PIONEER $scoreReq!")
                }
            } else if (ach.id.startsWith("ach_combo_")) {
                val comboReq = ach.id.replace("ach_combo_", "").toIntOrNull() ?: 0
                if (_maxComboInSession.value >= comboReq && !ach.isUnlocked) {
                    repository.updateAchievement(ach.copy(currentCount = _maxComboInSession.value, isUnlocked = true))
                    triggerUIPopup("ACHIEVEMENT: COMBO STRIKER $comboReq!")
                }
            } else if (ach.id.startsWith("ach_merges_")) {
                val mergesReq = ach.id.replace("ach_merges_", "").toIntOrNull() ?: 0
                if (currentProfile.totalMerges >= mergesReq && !ach.isUnlocked) {
                    repository.updateAchievement(ach.copy(currentCount = currentProfile.totalMerges, isUnlocked = true))
                    triggerUIPopup("ACHIEVEMENT: MERGE MASTER $mergesReq!")
                }
            }
        }

        // 3. Active Missions Progress
        val listMissions = missions.value
        for (m in listMissions) {
            if (m.isCompleted) continue
            var countIncrement = 0
            if (m.id == "m_daily_1") {
                // Merges
                val nextCount = m.currentCount + 1
                repository.updateMission(m.copy(currentCount = nextCount, isCompleted = nextCount >= m.targetCount))
            } else if (m.id == "m_daily_2" && score.value >= m.targetCount) {
                repository.updateMission(m.copy(currentCount = score.value, isCompleted = true))
            } else if (m.id == "m_daily_3" && unlockedTier >= m.targetCount) {
                repository.updateMission(m.copy(currentCount = unlockedTier, isCompleted = true))
            } else if (m.id == "m_weekly_1" && unlockedTier >= m.targetCount) {
                repository.updateMission(m.copy(currentCount = unlockedTier, isCompleted = true))
            }
        }
    }

    private fun triggerUIPopup(txt: String) {
        popups.add(
            ScorePopup(
                id = random.nextLong(),
                text = txt,
                x = physicsEngine.width / 2f,
                y = physicsEngine.height * 0.35f,
                color = 0xFFFFD700
            )
        )
    }

    // --- LEADERBOARDS ---

    fun refreshLeaderboard() {
        val bots = listOf(
            "Cr7_Sniper", "Messi_Magic", "Neymar_Dance", "Zizou_Spin", "Ronaldo9",
            "Pele_Goal", "Maradona_Hand", "Mbappe_Speed", "Haaland_Robot", "Saka_Star",
            "Bellingham_Mid", "Kane_Striker", "Salah_King", "Son_Sunny", "Kev_De_Bruyne"
        )
        onlineLeaderboard.clear()
        
        // Load bots with random high scores
        for (i in 0 until 10) {
            val botName = bots[i]
            val botScore = 200000 - (i * 15000) + random.nextInt(4000)
            onlineLeaderboard.add(LeaderboardEntry(rank = i + 1, name = botName, score = botScore, isUser = false))
        }

        // Add user profile high score
        val userScore = userProfile.value?.highscore ?: 0
        var userRank = 11
        for (i in 0 until onlineLeaderboard.size) {
            if (userScore > onlineLeaderboard[i].score) {
                userRank = i + 1
                break
            }
        }

        onlineLeaderboard.add(
            LeaderboardEntry(
                rank = userRank,
                name = userProfile.value?.username ?: "You",
                score = userScore,
                isUser = true
            )
        )
        onlineLeaderboard.sortBy { it.rank }
    }

    // --- REWARDS & SPIN WHEEL ---

    fun claimDailySpinWheel() {
        if (_isSpinning.value) return
        _isSpinning.value = true

        viewModelScope.launch {
            // Spin duration delay
            delay(2000)
            _isSpinning.value = false

            // Draw prizes
            val prizes = listOf("100 Coins", "10 Gems", "200 XP", "Double Score", "Shuffle Ball", "Golden Ball")
            val prize = prizes.random()

            when (prize) {
                "100 Coins" -> awardCurrency(100, 0, 0)
                "10 Gems" -> awardCurrency(0, 10, 0)
                "200 XP" -> awardCurrency(0, 0, 200)
                "Double Score" -> powerupBoosterCount.value++
                "Shuffle Ball" -> powerupShuffleCount.value++
                "Golden Ball" -> {
                    // grant extra clear powerup
                    powerupClearCount.value++
                }
            }

            triggerUIPopup("WON SPIN PRIZE: $prize!")
        }
    }

    fun collectMissionReward(mission: MissionEntity) {
        if (!mission.isCompleted || mission.isClaimed) return
        viewModelScope.launch {
            repository.updateMission(mission.copy(isClaimed = true))
            awardCurrency(mission.coinReward, mission.gemReward, mission.xpReward)
            triggerUIPopup("REWARD: +${mission.coinReward} Coins!")
        }
    }

    fun collectAchievementReward(ach: AchievementEntity) {
        if (!ach.isUnlocked || ach.isClaimed) return
        viewModelScope.launch {
            repository.updateAchievement(ach.copy(isClaimed = true))
            awardCurrency(0, ach.gemReward, ach.gemReward * 10)
            triggerUIPopup("REWARD: +${ach.gemReward} Gems!")
        }
    }

    // Prestige Profile - resets level but grants legendary multiplier bonuses
    fun performPrestige() {
        val currentProfile = userProfile.value ?: return
        if (currentProfile.level < 25) {
            triggerUIPopup("NEED LEVEL 25 TO PRESTIGE!")
            return
        }

        viewModelScope.launch {
            val updated = currentProfile.copy(
                level = 1,
                xp = 0,
                prestige = currentProfile.prestige + 1,
                coins = currentProfile.coins + 10000,
                gems = currentProfile.gems + 100
            )
            repository.saveUserProfile(updated)
            triggerUIPopup("PRESTIGE UNLOCKED! XP MULTIPLIER BOOSTED!")
        }
    }

    // Shop purchase
    fun purchaseItem(itemId: String, type: String, costCoins: Int, costGems: Int) {
        val currentProfile = userProfile.value ?: return
        if (currentProfile.coins < costCoins || currentProfile.gems < costGems) {
            triggerUIPopup("NOT ENOUGH BALANCE!")
            return
        }

        viewModelScope.launch {
            // Spend currency
            val spendCoins = -costCoins
            val spendGems = -costGems
            awardCurrency(spendCoins, spendGems, 0)

            repository.unlockItem(itemId, type)
            repository.equipItem(itemId, type)

            // Update local profile visual
            if (type == "BALL_SKIN") {
                repository.saveUserProfile(userProfile.value!!.copy(activeBallSkin = itemId))
            } else if (type == "STADIUM_SKIN") {
                repository.saveUserProfile(userProfile.value!!.copy(activeStadiumSkin = itemId))
            }

            triggerUIPopup("UNLOCKED AND EQUIPPED SKIN!")
        }
    }

    fun changeActiveSkin(itemId: String, type: String) {
        viewModelScope.launch {
            repository.equipItem(itemId, type)
            if (type == "BALL_SKIN") {
                repository.saveUserProfile(userProfile.value!!.copy(activeBallSkin = itemId))
            } else if (type == "STADIUM_SKIN") {
                repository.saveUserProfile(userProfile.value!!.copy(activeStadiumSkin = itemId))
            }
        }
    }

    fun setSoundSetting(enabled: Boolean) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(profile.copy(soundOn = enabled))
        }
    }

    fun setVibrationSetting(enabled: Boolean) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(profile.copy(vibrationOn = enabled))
        }
    }

    fun setHighFPSSetting(enabled: Boolean) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            repository.saveUserProfile(profile.copy(highFPS = enabled))
        }
    }

    fun purchasePremiumPass() {
        val current = userProfile.value ?: return
        if (current.gems >= 40) {
            purchaseItem("premium_pass", "BATTLE_PASS", 0, 40)
            viewModelScope.launch {
                repository.saveUserProfile(userProfile.value!!.copy(battlePassPurchased = true))
            }
        }
    }

    fun claimBattlePassReward(tier: BattlePassRewardEntity) {
        val hasPremium = userProfile.value?.battlePassPurchased ?: false
        viewModelScope.launch {
            repository.updateBattlePassReward(tier.copy(freeClaimed = true, premiumClaimed = hasPremium))
            awardCurrency(100, if (hasPremium) 5 else 0, 0)
        }
    }

    fun claimDailyRewardCalendar(dayNum: Int) {
        val currentProfile = userProfile.value ?: return
        viewModelScope.launch {
            when (dayNum) {
                1 -> awardCurrency(100, 0, 0)
                2 -> awardCurrency(0, 0, 200)
                3 -> awardCurrency(0, 5, 0)
                4 -> { powerupShuffleCount.value++ }
                5 -> awardCurrency(300, 0, 0)
                6 -> awardCurrency(0, 10, 0)
                7 -> {
                    repository.unlockItem("skin_legend", "BALL_SKIN")
                }
            }
            repository.saveUserProfile(currentProfile.copy(lastDailyClaimTimestamp = System.currentTimeMillis()))
            triggerUIPopup("CLAIMED DAY $dayNum REWARD!")
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPhysicsLoop()
    }
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val score: Int,
    val isUser: Boolean
)
