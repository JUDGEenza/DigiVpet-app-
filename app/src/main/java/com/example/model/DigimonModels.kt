package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DigimonStage(val label: String, val order: Int, val maxLevelCap: Int) {
    FRESH("Fresh", 0, 3),
    IN_TRAINING("In-Training", 1, 6),
    ROOKIE("Rookie", 2, 12),
    CHAMPION("Champion", 3, 20),
    ULTIMATE("Ultimate", 4, 30),
    MEGA("Mega", 5, 99);

    companion object {
        fun fromRaw(raw: String?): DigimonStage =
            entries.firstOrNull { it.name == raw } ?: FRESH
    }
}

enum class DigimonAttribute(val label: String) {
    VACCINE("Vaccine"),
    DATA("Data"),
    VIRUS("Virus"),
    FREE("Free");

    fun multiplierAgainst(other: DigimonAttribute): Float = when {
        this == VACCINE && other == VIRUS -> 1.25f
        this == VIRUS && other == DATA -> 1.25f
        this == DATA && other == VACCINE -> 1.25f
        this == VACCINE && other == DATA -> 0.85f
        this == DATA && other == VIRUS -> 0.85f
        this == VIRUS && other == VACCINE -> 0.85f
        else -> 1.0f
    }
}

enum class TamerRank(val title: String, val minScore: Int) {
    ROOKIE_TAMER("Rookie Tamer", 0),
    BRONZE_TAMER("Bronze Tamer", 10),
    SILVER_TAMER("Silver Tamer", 25),
    GOLD_TAMER("Gold Tamer", 50),
    MASTER_TAMER("Master Tamer", 100);

    companion object {
        fun compute(wins: Int, evolutions: Int, unlocked: Int): TamerRank {
            val score = wins * 2 + evolutions * 5 + unlocked * 2
            return entries.lastOrNull { score >= it.minScore } ?: ROOKIE_TAMER
        }

        fun fromRaw(raw: String?): TamerRank =
            entries.firstOrNull { it.name == raw } ?: ROOKIE_TAMER
    }
}

enum class SpriteAnimationState {
    IDLE,
    EATING,
    TRAINING,
    HAPPY,
    SLEEPING,
    SICK,
    ATTACKING,
    HIT,
    EVOLVING
}

data class EvolutionMilestone(
    val targetSpeciesId: String,
    val minLevel: Int,
    val minWins: Int = 0,
    val minTrainings: Int = 0,
    val minMeals: Int = 0,
    val minDiscipline: Int = 0,
    val minHappiness: Int = 0,
    val minStrength: Int = 0,
    val minAgility: Int = 0,
    val minDefense: Int = 0,
    val minCareMistakes: Int = 0,
    val maxCareMistakes: Int? = null,
    val requirementSummary: String
)

data class DigimonSpecies(
    val id: String,
    val name: String,
    val stage: DigimonStage,
    val attribute: DigimonAttribute,
    val type: String,
    val bio: String,
    val signatureMove: String,
    val signatureMoveDesc: String,
    val baseStrength: Int,
    val baseAgility: Int,
    val baseDefense: Int,
    val primaryHex: Long,
    val accentHex: Long,
    val spriteKey: String,
    val preEvolutions: List<String> = emptyList(),
    val evolutions: List<EvolutionMilestone> = emptyList()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class CloudTamerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Tamer",
    val tamerRank: String = TamerRank.ROOKIE_TAMER.name,
    val totalWins: Long = 0L,
    val totalLosses: Long = 0L,
    val totalBattles: Long = 0L,
    val totalMealsFed: Long = 0L,
    val totalTrainings: Long = 0L,
    val totalEvolutions: Long = 0L,
    val unlockedSpeciesCount: Long = 1L,
    val activePartnerId: String = "partner_primary",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDigimonPartner(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speciesId: String = "botamon",
    val nickname: String = "Botamon",
    val stage: String = DigimonStage.FRESH.name,
    val level: Long = 1L,
    val xp: Long = 0L,
    val hunger: Long = 80L,
    val happiness: Long = 80L,
    val energy: Long = 100L,
    val hygiene: Long = 100L,
    val discipline: Long = 50L,
    val strength: Long = 12L,
    val agility: Long = 10L,
    val defense: Long = 10L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val battlesFought: Long = 0L,
    val trainingCount: Long = 0L,
    val mealsFed: Long = 0L,
    val careMistakes: Long = 0L,
    val poopCount: Long = 0L,
    val sleeping: Boolean = false,
    val sick: Boolean = false,
    val evolutionsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBattleRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val partnerId: String = "partner_primary",
    val partnerSpeciesId: String = "",
    val partnerName: String = "",
    val opponentSpeciesId: String = "",
    val opponentName: String = "",
    val won: Boolean = false,
    val damageDealt: Long = 0L,
    val damageTaken: Long = 0L,
    val xpGained: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDigidexEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speciesId: String = "",
    val timesRaised: Long = 1L,
    val bestLevel: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
