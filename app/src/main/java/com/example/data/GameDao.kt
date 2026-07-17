package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(user: UserEntity)

    // Missions
    @Query("SELECT * FROM missions")
    fun getAllMissionsFlow(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions")
    suspend fun getAllMissions(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<MissionEntity>)

    @Update
    suspend fun updateMission(mission: MissionEntity)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun getAllAchievementsFlow(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    // Shop Unlocks
    @Query("SELECT * FROM unlocked_items")
    fun getUnlockedItemsFlow(): Flow<List<UnlockedItemEntity>>

    @Query("SELECT * FROM unlocked_items")
    suspend fun getUnlockedItems(): List<UnlockedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedItem(item: UnlockedItemEntity)

    @Update
    suspend fun updateUnlockedItem(item: UnlockedItemEntity)

    // Battle Pass
    @Query("SELECT * FROM battle_pass_rewards")
    fun getBattlePassRewardsFlow(): Flow<List<BattlePassRewardEntity>>

    @Query("SELECT * FROM battle_pass_rewards")
    suspend fun getBattlePassRewards(): List<BattlePassRewardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattlePassRewards(rewards: List<BattlePassRewardEntity>)

    @Update
    suspend fun updateBattlePassReward(reward: BattlePassRewardEntity)
}
