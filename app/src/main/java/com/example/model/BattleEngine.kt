package com.example.model

import com.example.data.local.LocalPartner
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class BattleTurnLog(
    val round: Int,
    val attackerIsPlayer: Boolean,
    val moveName: String,
    val damage: Int,
    val isCritical: Boolean,
    val playerHpAfter: Int,
    val opponentHpAfter: Int,
    val summary: String
)

data class BattleSimulationResult(
    val playerMaxHp: Int,
    val opponentMaxHp: Int,
    val playerWon: Boolean,
    val turns: List<BattleTurnLog>,
    val totalDamageDealt: Int,
    val totalDamageTaken: Int,
    val xpGained: Int,
    val attributeNote: String
)

object BattleEngine {

    fun simulateBattle(partner: LocalPartner, opponent: DigimonSpecies): BattleSimulationResult {
        val partnerSpecies = DigimonCatalog.getById(partner.speciesId)
        val stageScale = 1.0f + opponent.stage.order * 0.25f
        val opponentLevel = max(1, partner.level + Random.nextInt(-1, 2))

        val playerMaxHp = 90 + partner.level * 18 + partner.defense * 2
        val opponentMaxHp = (85 + opponentLevel * 16 + opponent.baseDefense * 2 * stageScale).roundToInt()

        var playerHp = playerMaxHp
        var opponentHp = opponentMaxHp

        val oppStr = opponent.baseStrength + opponentLevel * 3
        val oppAgi = opponent.baseAgility + opponentLevel * 2
        val oppDef = opponent.baseDefense + opponentLevel * 2

        val pAttrMult = partnerSpecies.attribute.multiplierAgainst(opponent.attribute)
        val oAttrMult = opponent.attribute.multiplierAgainst(partnerSpecies.attribute)

        val attrNote = when {
            pAttrMult > 1.05f -> "${partnerSpecies.attribute.label} > ${opponent.attribute.label} (+25% Advantage!)"
            pAttrMult < 0.95f -> "${partnerSpecies.attribute.label} < ${opponent.attribute.label} (-15% Disadvantage)"
            else -> "Neutral Attribute Matchup"
        }

        val turns = mutableListOf<BattleTurnLog>()
        var round = 1
        var totalDealt = 0
        var totalTaken = 0
        var playerTurn = partner.agility >= oppAgi

        while (playerHp > 0 && opponentHp > 0 && round <= 16) {
            if (playerTurn) {
                val isCrit = Random.nextFloat() < (0.14f + partner.happiness / 500f)
                val critMult = if (isCrit) 1.55f else 1.0f
                val variance = Random.nextDouble(0.88, 1.14).toFloat()
                val rawDmg = ((partner.strength * 1.35f) - (oppDef * 0.42f)) * pAttrMult * critMult * variance
                val dmg = max(10, rawDmg.roundToInt())
                opponentHp = max(0, opponentHp - dmg)
                totalDealt += dmg
                val move = if (isCrit || round % 2 == 1) partnerSpecies.signatureMove else "Digital Strike"
                turns += BattleTurnLog(
                    round = round,
                    attackerIsPlayer = true,
                    moveName = move,
                    damage = dmg,
                    isCritical = isCrit,
                    playerHpAfter = playerHp,
                    opponentHpAfter = opponentHp,
                    summary = "${partner.nickname} used $move! ${if (isCrit) "CRIT! " else ""}-$dmg HP"
                )
            } else {
                val isCrit = Random.nextFloat() < 0.10f
                val critMult = if (isCrit) 1.45f else 1.0f
                val variance = Random.nextDouble(0.85, 1.12).toFloat()
                val rawDmg = ((oppStr * 1.25f) - (partner.defense * 0.45f)) * oAttrMult * critMult * variance
                val dmg = max(8, rawDmg.roundToInt())
                playerHp = max(0, playerHp - dmg)
                totalTaken += dmg
                val move = if (round % 2 == 0) opponent.signatureMove else "Wild Clash"
                turns += BattleTurnLog(
                    round = round,
                    attackerIsPlayer = false,
                    moveName = move,
                    damage = dmg,
                    isCritical = isCrit,
                    playerHpAfter = playerHp,
                    opponentHpAfter = opponentHp,
                    summary = "${opponent.name} used $move! ${if (isCrit) "CRIT! " else ""}-$dmg HP"
                )
            }
            playerTurn = !playerTurn
            round++
        }

        val won = opponentHp <= 0 || (playerHp > opponentHp)
        val baseXp = 32 + opponent.stage.order * 28 + opponentLevel * 8
        val xpGained = if (won) baseXp else (baseXp * 0.4f).roundToInt()

        return BattleSimulationResult(
            playerMaxHp = playerMaxHp,
            opponentMaxHp = opponentMaxHp,
            playerWon = won,
            turns = turns,
            totalDamageDealt = totalDealt,
            totalDamageTaken = totalTaken,
            xpGained = xpGained,
            attributeNote = attrNote
        )
    }
}
