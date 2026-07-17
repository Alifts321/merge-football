package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val gameDao: GameDao) {

    val userProfile: Flow<UserEntity?> = gameDao.getUserProfileFlow()
    val allMissions: Flow<List<MissionEntity>> = gameDao.getAllMissionsFlow()
    val allAchievements: Flow<List<AchievementEntity>> = gameDao.getAllAchievementsFlow()
    val unlockedItems: Flow<List<UnlockedItemEntity>> = gameDao.getUnlockedItemsFlow()
    val battlePassRewards: Flow<List<BattlePassRewardEntity>> = gameDao.getBattlePassRewardsFlow()

    suspend fun getProfileDirect(): UserEntity? {
        return gameDao.getUserProfile()
    }

    suspend fun saveUserProfile(user: UserEntity) {
        gameDao.insertUserProfile(user)
    }

    suspend fun updateMission(mission: MissionEntity) {
        gameDao.updateMission(mission)
    }

    suspend fun updateAchievement(achievement: AchievementEntity) {
        gameDao.updateAchievement(achievement)
    }

    suspend fun unlockItem(itemId: String, itemType: String) {
        gameDao.insertUnlockedItem(UnlockedItemEntity(itemId = itemId, itemType = itemType, isEquipped = false))
    }

    suspend fun equipItem(itemId: String, itemType: String) {
        val items = gameDao.getUnlockedItems()
        for (item in items) {
            if (item.itemType == itemType) {
                gameDao.updateUnlockedItem(item.copy(isEquipped = item.itemId == itemId))
            }
        }
    }

    suspend fun updateBattlePassReward(reward: BattlePassRewardEntity) {
        gameDao.updateBattlePassReward(reward)
    }

    // High quality population logic on startup
    suspend fun checkAndInitializeData() {
        val profile = gameDao.getUserProfile()
        if (profile == null) {
            // First time loading - initialize EVERYTHING!
            val defaultProfile = UserEntity()
            gameDao.insertUserProfile(defaultProfile)

            // Populate default unlocked items (Starter Skins)
            gameDao.insertUnlockedItem(UnlockedItemEntity("default_skin", "BALL_SKIN", isEquipped = true))
            gameDao.insertUnlockedItem(UnlockedItemEntity("stadium_classic", "STADIUM_SKIN", isEquipped = true))

            // Initialize 100 Achievements programmatically
            val initialAchievements = mutableListOf<AchievementEntity>()
            
            // 1. Tiers Reach (50 Achievements)
            for (t in 1..50) {
                val rarity = when {
                    t <= 10 -> "COMMON"
                    t <= 25 -> "RARE"
                    t <= 40 -> "EPIC"
                    t <= 48 -> "LEGENDARY"
                    else -> "DIVINE"
                }
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_tier_$t",
                        title = "Unlock Tier $t",
                        description = "Successfully merge and unlock the ${getBallNameForTier(t)}.",
                        currentCount = 0,
                        targetCount = 1,
                        isUnlocked = t == 1, // Tier 1 starts unlocked
                        isClaimed = false,
                        gemReward = t * 2,
                        rarity = rarity
                    )
                )
            }

            // 2. Score Milestones (10 Achievements)
            val scoreMilestones = listOf(1000, 5000, 10000, 50000, 100000, 500000, 1000000, 5000000, 10000000, 50000000)
            scoreMilestones.forEachIndexed { index, score ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_score_$score",
                        title = "Score Pioneer ${index + 1}",
                        description = "Achieve a high score of $score points in a single session.",
                        currentCount = 0,
                        targetCount = score,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 10,
                        rarity = if (index < 3) "COMMON" else if (index < 6) "RARE" else "EPIC"
                    )
                )
            }

            // 3. Merge Count Milestones (7 Achievements)
            val mergeMilestones = listOf(10, 50, 100, 500, 1000, 5000, 10000)
            mergeMilestones.forEachIndexed { index, mCount ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_merges_$mCount",
                        title = "Merge Enthusiast ${index + 1}",
                        description = "Perform a total of $mCount football merges.",
                        currentCount = 0,
                        targetCount = mCount,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 5,
                        rarity = if (index < 3) "COMMON" else if (index < 5) "RARE" else "EPIC"
                    )
                )
            }

            // 4. Coin Milestones (6 Achievements)
            val coinMilestones = listOf(1000, 10000, 50000, 100000, 500000, 1000000)
            coinMilestones.forEachIndexed { index, coins ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_coins_$coins",
                        title = "Coin Collector ${index + 1}",
                        description = "Accumulate a total of $coins coins.",
                        currentCount = 0,
                        targetCount = coins,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 8,
                        rarity = if (index < 2) "COMMON" else if (index < 4) "RARE" else "EPIC"
                    )
                )
            }

            // 5. Combo Milestones (7 Achievements)
            val comboMilestones = listOf(3, 5, 8, 10, 12, 15, 20)
            comboMilestones.forEachIndexed { index, combo ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_combo_$combo",
                        title = "Combo Striker ${index + 1}",
                        description = "Perform a continuous combo chain of $combo merges.",
                        currentCount = 0,
                        targetCount = combo,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 12,
                        rarity = if (index < 3) "COMMON" else if (index < 5) "RARE" else "EPIC"
                    )
                )
            }

            // 6. Prestige Milestones (6 Achievements)
            val prestigeMilestones = listOf(1, 2, 3, 4, 5, 10)
            prestigeMilestones.forEachIndexed { index, pres ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_prestige_$pres",
                        title = "Prestige Legend ${index + 1}",
                        description = "Prestige your profile $pres times.",
                        currentCount = 0,
                        targetCount = pres,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 25,
                        rarity = "LEGENDARY"
                    )
                )
            }

            // 7. Mission Completion Milestones (7 Achievements)
            val missionMilestones = listOf(1, 5, 10, 20, 50, 100, 200)
            missionMilestones.forEachIndexed { index, mis ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_mission_$mis",
                        title = "Tactician ${index + 1}",
                        description = "Complete a total of $mis daily, weekly, or secret missions.",
                        currentCount = 0,
                        targetCount = mis,
                        isUnlocked = false,
                        isClaimed = false,
                        gemReward = (index + 1) * 6,
                        rarity = if (index < 3) "COMMON" else if (index < 5) "RARE" else "EPIC"
                    )
                )
            }

            // 8. Customization Skin Milestones (7 Achievements)
            val skinMilestones = listOf(1, 3, 5, 10, 15, 20, 30)
            skinMilestones.forEachIndexed { index, skins ->
                initialAchievements.add(
                    AchievementEntity(
                        id = "ach_skin_$skins",
                        title = "Style Master ${index + 1}",
                        description = "Unlock a total of $skins custom visual styles or skins.",
                        currentCount = 0,
                        targetCount = skins,
                        isUnlocked = false, // starts with 2 default skins
                        isClaimed = false,
                        gemReward = (index + 1) * 15,
                        rarity = if (index < 3) "COMMON" else if (index < 5) "RARE" else "EPIC"
                    )
                )
            }

            gameDao.insertAchievements(initialAchievements)

            // Populate active missions (Daily, Weekly, Monthly, Secret, Achievements)
            val initialMissions = listOf(
                MissionEntity("m_daily_1", "Training Session", "Perform 10 merges in any mode today.", "DAILY", 0, 10, false, false, 150, 5, 100),
                MissionEntity("m_daily_2", "Score Champion", "Score 2,500 points in a single run.", "DAILY", 0, 2500, false, false, 200, 8, 150),
                MissionEntity("m_daily_3", "Golden Touch", "Reach Tier 8 in a single game.", "DAILY", 0, 8, false, false, 300, 10, 200),
                MissionEntity("m_weekly_1", "Weekly Workout", "Unlock Tier 15 ball this week.", "WEEKLY", 0, 15, false, false, 1000, 25, 500),
                MissionEntity("m_weekly_2", "Wealthy Goal", "Earn 5,000 coins over the week.", "WEEKLY", 0, 5000, false, false, 1200, 30, 600),
                MissionEntity("m_monthly_1", "Monthly Marathon", "Accumulate a total of 150,000 score.", "MONTHLY", 0, 150000, false, false, 5000, 100, 2000),
                MissionEntity("m_monthly_2", "Master Crafter", "Reach Tier 30 ball this month.", "MONTHLY", 0, 30, false, false, 6000, 120, 2500),
                MissionEntity("m_secret_1", "Super Combo!", "Obtain a combo record of 10 or more.", "SECRET", 0, 10, false, false, 1500, 50, 800),
                MissionEntity("m_secret_2", "Prestige Peak", "Perform your first profile Prestige reset.", "SECRET", 0, 1, false, false, 2000, 80, 1000)
            )
            gameDao.insertMissions(initialMissions)

            // Populate Battle Pass (100 Levels)
            val passLevels = (1..100).map { lvl ->
                BattlePassRewardEntity(level = lvl, freeClaimed = false, premiumClaimed = false)
            }
            gameDao.insertBattlePassRewards(passLevels)
        }
    }

    companion object {
        fun getBallNameForTier(tier: Int): String {
            return when (tier) {
                1 -> "Training Ball"
                2 -> "Street Ball"
                3 -> "Academy Ball"
                4 -> "Local League Ball"
                5 -> "Pro-Kick Ball"
                6 -> "Precision Strike"
                7 -> "Speed Vortex"
                8 -> "Striker Special"
                9 -> "Viper Glide"
                10 -> "Dynamo Kinetic"
                11 -> "Rampage Turf"
                12 -> "Aura Glow"
                13 -> "Apex Edge"
                14 -> "Quantum Spin"
                15 -> "Vanguard Match"
                16 -> "Cosmic Nebula"
                17 -> "Horizon Glitch"
                18 -> "Neo Tracker"
                19 -> "Echo Pulsar"
                20 -> "Ignite Fusion"
                21 -> "Thunder Bolt"
                22 -> "Ice Glacier"
                23 -> "Blaze Ember"
                24 -> "Shadow Eclipse"
                25 -> "Challenger Core"
                26 -> "Champion Elite"
                27 -> "Stadium Prime"
                28 -> "Golden Boot"
                29 -> "Sovereign Grip"
                30 -> "Diamond Aspect"
                31 -> "Prism Flare"
                32 -> "Phoenix Wing"
                33 -> "Tsunami Flow"
                34 -> "Titan Core"
                35 -> "Celestial Orbit"
                36 -> "Void Vortex"
                37 -> "Luminous Halo"
                38 -> "Aether Drift"
                39 -> "Rune Sphere"
                40 -> "Elysian Crown"
                41 -> "World Cup Heritage"
                42 -> "Copa America Pride"
                43 -> "Euro Champion"
                44 -> "Stellar Galaxy"
                45 -> "Sovereign Gold"
                46 -> "Mythic Soccer"
                47 -> "Divine Orb"
                48 -> "Eternal Striker"
                49 -> "Ascended Legend"
                50 -> "Ultimate Golden Legendary Ball"
                else -> "Epic Football $tier"
            }
        }
    }
}
