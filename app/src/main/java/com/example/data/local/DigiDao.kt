package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DigiDao {
    @Query("SELECT * FROM player_stats WHERE userId = :userId LIMIT 1")
    fun observePlayerStats(userId: String): Flow<LocalPlayerStats?>

    @Query("SELECT * FROM player_stats WHERE userId = :userId LIMIT 1")
    suspend fun getPlayerStatsOnce(userId: String): LocalPlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerStats(stats: LocalPlayerStats)

    @Query("SELECT * FROM partner_state WHERE userId = :userId ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeActivePartner(userId: String): Flow<LocalPartner?>

    @Query("SELECT * FROM partner_state WHERE userId = :userId ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getActivePartnerOnce(userId: String): LocalPartner?

    @Query("SELECT * FROM partner_state ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getMostRecentPartnerOnce(): LocalPartner?

    @Query("SELECT * FROM player_stats ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getMostRecentPlayerStatsOnce(): LocalPlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPartner(partner: LocalPartner)

    @Query("SELECT * FROM battle_logs WHERE userId = :userId ORDER BY timestampMillis DESC LIMIT 40")
    fun observeBattleLogs(userId: String): Flow<List<LocalBattleLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattleLog(log: LocalBattleLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattleLogs(logs: List<LocalBattleLog>)

    @Query("SELECT * FROM digidex_unlocks WHERE userId = :userId")
    fun observeDigidexUnlocks(userId: String): Flow<List<LocalDigidexUnlock>>

    @Query("SELECT * FROM digidex_unlocks WHERE userId = :userId")
    suspend fun getDigidexUnlocksOnce(userId: String): List<LocalDigidexUnlock>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDigidexUnlock(unlock: LocalDigidexUnlock)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDigidexUnlocks(unlocks: List<LocalDigidexUnlock>)

    @Query("SELECT * FROM step_fitness WHERE userId = :userId LIMIT 1")
    fun observeStepFitness(userId: String): Flow<LocalStepFitness?>

    @Query("SELECT * FROM step_fitness WHERE userId = :userId LIMIT 1")
    suspend fun getStepFitnessOnce(userId: String): LocalStepFitness?

    @Query("SELECT * FROM step_fitness ORDER BY lastStepSyncMillis DESC LIMIT 1")
    suspend fun getMostRecentStepFitnessOnce(): LocalStepFitness?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStepFitness(stepFitness: LocalStepFitness)
}
