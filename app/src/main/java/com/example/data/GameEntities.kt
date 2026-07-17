package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Legendary Striker",
    val level: Int = 1,
    val xp: Int = 0,
    val prestige: Int = 0,
    val coins: Int = 500,
    val gems: Int = 50,
    val highscore: Int = 0,
    val totalPlayTimeSec: Long = 0,
    val totalMerges: Int = 0,
    val highestTierReached: Int = 1,
    val coinsEarned: Int = 500,
    val gemsEarned: Int = 50,
    val comboRecord: Int = 0,
    val criticalMergeRecord: Int = 0,
    val lastDailyClaimTimestamp: Long = 0,
    val lastWeeklyClaimTimestamp: Long = 0,
    val activeBallSkin: String = "default_skin",
    val activeStadiumSkin: String = "stadium_classic",
    val activeTrailSkin: String = "none",
    val activeExplosionEffect: String = "default_pop",
    val soundOn: Boolean = true,
    val vibrationOn: Boolean = true,
    val highFPS: Boolean = true,
    val battlePassPurchased: Boolean = false,
    val battlePassXP: Int = 0
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val type: String, // "DAILY", "WEEKLY", "MONTHLY", "SECRET", "ACHIEVEMENT"
    val currentCount: Int,
    val targetCount: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean,
    val coinReward: Int,
    val gemReward: Int,
    val xpReward: Int
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val currentCount: Int,
    val targetCount: Int,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val gemReward: Int,
    val rarity: String // "COMMON", "RARE", "EPIC", "LEGENDARY"
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "BALL_SKIN", "STADIUM_SKIN", "TRAIL", "EXPLOSION"
    val isEquipped: Boolean = false
)

@Entity(tableName = "battle_pass_rewards")
data class BattlePassRewardEntity(
    @PrimaryKey val level: Int,
    val freeClaimed: Boolean = false,
    val premiumClaimed: Boolean = false
)
