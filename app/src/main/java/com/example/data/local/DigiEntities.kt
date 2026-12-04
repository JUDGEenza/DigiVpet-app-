package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class LocalPlayerStats(
    @PrimaryKey val userId: String,
    val displayName: String,
    val tamerRank: String,
    val totalWins: Int,
    val totalLosses: Int,
    val totalBattles: Int,
    val totalMealsFed: Int,
    val totalTrainings: Int,
    val totalEvolutions: Int,
    val unlockedSpeciesCount: Int,
    val activePartnerId: String,
    val lastSyncedMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "partner_state")
data class LocalPartner(
    @PrimaryKey val id: String,
    val userId: String,
    val speciesId: String,
    val nickname: String,
    val stage: String,
    val level: Int,
    val xp: Int,
    val hunger: Int,
    val happiness: Int,
    val energy: Int,
    val hygiene: Int,
    val discipline: Int,
    val strength: Int,
    val agility: Int,
    val defense: Int,
    val wins: Int,
    val losses: Int,
    val battlesFought: Int,
    val trainingCount: Int,
    val mealsFed: Int,
    val careMistakes: Int,
    val poopCount: Int,
    val sleeping: Boolean,
    val sick: Boolean,
    val evolutionsCount: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "battle_logs")
data class LocalBattleLog(
    @PrimaryKey val id: String,
    val userId: String,
    val partnerId: String,
    val partnerSpeciesId: String,
    val partnerName: String,
    val opponentSpeciesId: String,
    val opponentName: String,
    val won: Boolean,
    val damageDealt: Int,
    val damageTaken: Int,
    val xpGained: Int,
    val timestampMillis: Long
)

@Entity(tableName = "digidex_unlocks")
data class LocalDigidexUnlock(
    @PrimaryKey val key: String, // "$userId:$speciesId"
    val userId: String,
    val speciesId: String,
    val timesRaised: Int,
    val bestLevel: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "step_fitness")
data class LocalStepFitness(
    @PrimaryKey val userId: String,
    val todayDateKey: String,
    val todaySteps: Long,
    val lastAppliedSteps: Long,
    val totalLifetimeSteps: Long,
    val dailyGoalSteps: Long,
    val fitnessScore: Int,
    val sensorBaselineDayKey: String,
    val sensorDayStartTotal: Long,
    val stepSource: String,
    val lastStepSyncMillis: Long
)

