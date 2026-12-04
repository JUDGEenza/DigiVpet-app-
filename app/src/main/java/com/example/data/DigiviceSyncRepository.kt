package com.example.data

import com.example.data.local.DigiDao
import com.example.data.local.LocalBattleLog
import com.example.data.local.LocalDigidexUnlock
import com.example.data.local.LocalPartner
import com.example.data.local.LocalPlayerStats
import com.example.data.local.LocalStepFitness
import com.example.data.remote.DigiviceCloudRepository
import com.example.model.DigimonCatalog
import com.example.model.DigimonStage
import com.example.model.TamerRank
import kotlinx.coroutines.flow.Flow

class DigiviceSyncRepository(
    private val dao: DigiDao,
    private val cloud: DigiviceCloudRepository,
    private val onLocalDataChanged: (suspend () -> Unit)? = null
) {
    fun observePlayerStats(userId: String): Flow<LocalPlayerStats?> =
        dao.observePlayerStats(userId)

    fun observeActivePartner(userId: String): Flow<LocalPartner?> =
        dao.observeActivePartner(userId)

    fun observeBattleLogs(userId: String): Flow<List<LocalBattleLog>> =
        dao.observeBattleLogs(userId)

    fun observeDigidexUnlocks(userId: String): Flow<List<LocalDigidexUnlock>> =
        dao.observeDigidexUnlocks(userId)

    fun observeStepFitness(userId: String): Flow<LocalStepFitness?> =
        dao.observeStepFitness(userId)

    suspend fun getStepFitnessOnce(userId: String): LocalStepFitness? =
        dao.getStepFitnessOnce(userId)

    suspend fun saveStepFitness(stepFitness: LocalStepFitness) {
        dao.upsertStepFitness(stepFitness)
        onLocalDataChanged?.invoke()
    }

    suspend fun bootstrapAndSync(userId: String, displayName: String): Result<Unit> {
        val now = System.currentTimeMillis()
        val localStats = dao.getPlayerStatsOnce(userId)
        val localPartner = dao.getActivePartnerOnce(userId)

        val cloudProfileRes = cloud.fetchTamerProfileOnce()
        val cloudProfile = cloudProfileRes.getOrNull()

        if (cloudProfile != null && (localStats == null || cloudProfile.totalBattles >= localStats.totalBattles)) {
            val restoredStats = LocalPlayerStats(
                userId = userId,
                displayName = cloudProfile.displayName.ifBlank { displayName },
                tamerRank = cloudProfile.tamerRank,
                totalWins = cloudProfile.totalWins.toInt(),
                totalLosses = cloudProfile.totalLosses.toInt(),
                totalBattles = cloudProfile.totalBattles.toInt(),
                totalMealsFed = cloudProfile.totalMealsFed.toInt(),
                totalTrainings = cloudProfile.totalTrainings.toInt(),
                totalEvolutions = cloudProfile.totalEvolutions.toInt(),
                unlockedSpeciesCount = cloudProfile.unlockedSpeciesCount.toInt(),
                activePartnerId = cloudProfile.activePartnerId.ifBlank { "partner_primary" },
                lastSyncedMillis = now,
                updatedAtMillis = now
            )
            dao.upsertPlayerStats(restoredStats)

            val cloudPartner = cloud.fetchPartnerOnce(restoredStats.activePartnerId).getOrNull()
            if (cloudPartner != null) {
                dao.upsertPartner(
                    LocalPartner(
                        id = cloudPartner.id.ifBlank { restoredStats.activePartnerId },
                        userId = userId,
                        speciesId = cloudPartner.speciesId,
                        nickname = cloudPartner.nickname,
                        stage = cloudPartner.stage,
                        level = cloudPartner.level.toInt(),
                        xp = cloudPartner.xp.toInt(),
                        hunger = cloudPartner.hunger.toInt(),
                        happiness = cloudPartner.happiness.toInt(),
                        energy = cloudPartner.energy.toInt(),
                        hygiene = cloudPartner.hygiene.toInt(),
                        discipline = cloudPartner.discipline.toInt(),
                        strength = cloudPartner.strength.toInt(),
                        agility = cloudPartner.agility.toInt(),
                        defense = cloudPartner.defense.toInt(),
                        wins = cloudPartner.wins.toInt(),
                        losses = cloudPartner.losses.toInt(),
                        battlesFought = cloudPartner.battlesFought.toInt(),
                        trainingCount = cloudPartner.trainingCount.toInt(),
                        mealsFed = cloudPartner.mealsFed.toInt(),
                        careMistakes = cloudPartner.careMistakes.toInt(),
                        poopCount = cloudPartner.poopCount.toInt(),
                        sleeping = cloudPartner.sleeping,
                        sick = cloudPartner.sick,
                        evolutionsCount = cloudPartner.evolutionsCount.toInt(),
                        updatedAtMillis = now
                    )
                )
            }

            val cloudDex = cloud.fetchDigidexOnce().getOrNull().orEmpty()
            if (cloudDex.isNotEmpty()) {
                dao.upsertDigidexUnlocks(
                    cloudDex.map {
                        LocalDigidexUnlock(
                            key = "$userId:${it.speciesId}",
                            userId = userId,
                            speciesId = it.speciesId,
                            timesRaised = it.timesRaised.toInt().coerceAtLeast(1),
                            bestLevel = it.bestLevel.toInt().coerceAtLeast(1),
                            updatedAtMillis = now
                        )
                    }
                )
            }

            val cloudBattles = cloud.fetchRecentBattlesOnce().getOrNull().orEmpty()
            if (cloudBattles.isNotEmpty()) {
                dao.insertBattleLogs(
                    cloudBattles.map {
                        LocalBattleLog(
                            id = it.id,
                            userId = userId,
                            partnerId = it.partnerId,
                            partnerSpeciesId = it.partnerSpeciesId,
                            partnerName = it.partnerName,
                            opponentSpeciesId = it.opponentSpeciesId,
                            opponentName = it.opponentName,
                            won = it.won,
                            damageDealt = it.damageDealt.toInt(),
                            damageTaken = it.damageTaken.toInt(),
                            xpGained = it.xpGained.toInt(),
                            timestampMillis = it.createdAt?.toDate()?.time ?: now
                        )
                    }
                )
            }
            onLocalDataChanged?.invoke()
            return Result.success(Unit)
        }

        // Otherwise initialize starter locally if missing and push to cloud
        val starterStats = localStats ?: LocalPlayerStats(
            userId = userId,
            displayName = displayName.ifBlank { "Tamer" },
            tamerRank = TamerRank.ROOKIE_TAMER.name,
            totalWins = 0,
            totalLosses = 0,
            totalBattles = 0,
            totalMealsFed = 0,
            totalTrainings = 0,
            totalEvolutions = 0,
            unlockedSpeciesCount = 1,
            activePartnerId = "partner_primary",
            lastSyncedMillis = 0L,
            updatedAtMillis = now
        )

        val starterSpecies = DigimonCatalog.getById("botamon")
        val starterPartner = localPartner ?: LocalPartner(
            id = starterStats.activePartnerId,
            userId = userId,
            speciesId = starterSpecies.id,
            nickname = starterSpecies.name,
            stage = starterSpecies.stage.name,
            level = 1,
            xp = 0,
            hunger = 80,
            happiness = 85,
            energy = 100,
            hygiene = 100,
            discipline = 50,
            strength = starterSpecies.baseStrength,
            agility = starterSpecies.baseAgility,
            defense = starterSpecies.baseDefense,
            wins = 0,
            losses = 0,
            battlesFought = 0,
            trainingCount = 0,
            mealsFed = 0,
            careMistakes = 0,
            poopCount = 0,
            sleeping = false,
            sick = false,
            evolutionsCount = 0,
            updatedAtMillis = now
        )

        val existingUnlocks = dao.getDigidexUnlocksOnce(userId)
        val starterUnlock = LocalDigidexUnlock(
            key = "$userId:${starterPartner.speciesId}",
            userId = userId,
            speciesId = starterPartner.speciesId,
            timesRaised = 1,
            bestLevel = starterPartner.level,
            updatedAtMillis = now
        )
        if (existingUnlocks.none { it.speciesId == starterPartner.speciesId }) {
            dao.upsertDigidexUnlock(starterUnlock)
        }
        dao.upsertPlayerStats(starterStats)
        dao.upsertPartner(starterPartner)
        onLocalDataChanged?.invoke()

        return syncAllToCloud(userId)
    }

    suspend fun saveLocalAndSync(
        partner: LocalPartner,
        stats: LocalPlayerStats,
        unlockUpdate: LocalDigidexUnlock? = null,
        battleLog: LocalBattleLog? = null,
        pushCloudNow: Boolean = true
    ): Result<Unit> {
        dao.upsertPartner(partner)
        dao.upsertPlayerStats(stats)
        if (unlockUpdate != null) {
            dao.upsertDigidexUnlock(unlockUpdate)
        }
        if (battleLog != null) {
            dao.insertBattleLog(battleLog)
        }
        onLocalDataChanged?.invoke()

        if (!pushCloudNow) return Result.success(Unit)

        val pRes = cloud.upsertPartner(partner)
        val sRes = cloud.upsertTamerProfile(stats)
        if (unlockUpdate != null) {
            cloud.upsertDigidexEntry(unlockUpdate)
        }
        if (battleLog != null) {
            cloud.uploadBattleRecord(battleLog)
        }

        return if (pRes.isSuccess && sRes.isSuccess) {
            val syncedStats = stats.copy(lastSyncedMillis = System.currentTimeMillis())
            dao.upsertPlayerStats(syncedStats)
            Result.success(Unit)
        } else {
            pRes.exceptionOrNull()?.let { Result.failure(it) }
                ?: sRes.exceptionOrNull()?.let { Result.failure(it) }
                ?: Result.failure(IllegalStateException("Cloud sync failed"))
        }
    }

    suspend fun syncAllToCloud(userId: String): Result<Unit> {
        val stats = dao.getPlayerStatsOnce(userId) ?: return Result.success(Unit)
        val partner = dao.getActivePartnerOnce(userId)
        val unlocks = dao.getDigidexUnlocksOnce(userId)

        val sRes = cloud.upsertTamerProfile(stats)
        val pRes = partner?.let { cloud.upsertPartner(it) } ?: Result.success(Unit)
        unlocks.forEach { cloud.upsertDigidexEntry(it) }

        return if (sRes.isSuccess && pRes.isSuccess) {
            dao.upsertPlayerStats(stats.copy(lastSyncedMillis = System.currentTimeMillis()))
            Result.success(Unit)
        } else {
            sRes.exceptionOrNull()?.let { Result.failure(it) }
                ?: pRes.exceptionOrNull()?.let { Result.failure(it) }
                ?: Result.failure(IllegalStateException("Sync failed"))
        }
    }

    suspend fun unlockOrUpdateSpecies(userId: String, speciesId: String, level: Int, incrementTimes: Boolean): LocalDigidexUnlock {
        val existing = dao.getDigidexUnlocksOnce(userId).firstOrNull { it.speciesId == speciesId }
        val now = System.currentTimeMillis()
        val updated = LocalDigidexUnlock(
            key = "$userId:$speciesId",
            userId = userId,
            speciesId = speciesId,
            timesRaised = (existing?.timesRaised ?: 0) + if (incrementTimes || existing == null) 1 else 0,
            bestLevel = maxOf(existing?.bestLevel ?: 1, level),
            updatedAtMillis = now
        )
        dao.upsertDigidexUnlock(updated)
        return updated
    }

    suspend fun getUnlockedCount(userId: String): Int =
        dao.getDigidexUnlocksOnce(userId).size.coerceAtLeast(1)
}
