package com.example

import com.example.audio.DigiviceSoundEffect
import com.example.audio.DigiviceSoundEngine
import com.example.data.local.LocalPartner
import com.example.model.BattleEngine
import com.example.model.DigimonAttribute
import com.example.model.DigimonCatalog
import com.example.model.DigimonStage
import com.example.model.TamerRank
import com.example.ui.sprite.DigimonSprites
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DigiviceDomainUnitTest {

    private fun samplePartner(
        speciesId: String = "botamon",
        stage: DigimonStage = DigimonStage.FRESH,
        level: Int = 1,
        strength: Int = 15,
        agility: Int = 14,
        defense: Int = 12,
        wins: Int = 0,
        trainingCount: Int = 0,
        mealsFed: Int = 0,
        discipline: Int = 50,
        happiness: Int = 80,
        careMistakes: Int = 0
    ) = LocalPartner(
        id = "partner_primary",
        userId = "test_user",
        speciesId = speciesId,
        nickname = DigimonCatalog.getById(speciesId).name,
        stage = stage.name,
        level = level,
        xp = 0,
        hunger = 80,
        happiness = happiness,
        energy = 90,
        hygiene = 100,
        discipline = discipline,
        strength = strength,
        agility = agility,
        defense = defense,
        wins = wins,
        losses = 0,
        battlesFought = wins,
        trainingCount = trainingCount,
        mealsFed = mealsFed,
        careMistakes = careMistakes,
        poopCount = 0,
        sleeping = false,
        sick = false,
        evolutionsCount = 0,
        updatedAtMillis = 1_000L
    )

    @Test
    fun digimonAttribute_multipliersFollowTriangleAndFreeNeutral() {
        assertEquals(1.25f, DigimonAttribute.VACCINE.multiplierAgainst(DigimonAttribute.VIRUS), 0.001f)
        assertEquals(1.25f, DigimonAttribute.VIRUS.multiplierAgainst(DigimonAttribute.DATA), 0.001f)
        assertEquals(1.25f, DigimonAttribute.DATA.multiplierAgainst(DigimonAttribute.VACCINE), 0.001f)

        assertEquals(0.85f, DigimonAttribute.VACCINE.multiplierAgainst(DigimonAttribute.DATA), 0.001f)
        assertEquals(0.85f, DigimonAttribute.DATA.multiplierAgainst(DigimonAttribute.VIRUS), 0.001f)
        assertEquals(0.85f, DigimonAttribute.VIRUS.multiplierAgainst(DigimonAttribute.VACCINE), 0.001f)

        assertEquals(1.0f, DigimonAttribute.FREE.multiplierAgainst(DigimonAttribute.VACCINE), 0.001f)
        assertEquals(1.0f, DigimonAttribute.VACCINE.multiplierAgainst(DigimonAttribute.VACCINE), 0.001f)
    }

    @Test
    fun tamerRank_computesAllTiersAndFallsBackSafely() {
        assertEquals(TamerRank.ROOKIE_TAMER, TamerRank.compute(wins = 0, evolutions = 0, unlocked = 1))
        assertEquals(TamerRank.BRONZE_TAMER, TamerRank.compute(wins = 3, evolutions = 1, unlocked = 1))
        assertEquals(TamerRank.SILVER_TAMER, TamerRank.compute(wins = 5, evolutions = 2, unlocked = 3))
        assertEquals(TamerRank.GOLD_TAMER, TamerRank.compute(wins = 10, evolutions = 4, unlocked = 5))
        assertEquals(TamerRank.MASTER_TAMER, TamerRank.compute(wins = 25, evolutions = 6, unlocked = 12))

        assertEquals(TamerRank.GOLD_TAMER, TamerRank.fromRaw("GOLD_TAMER"))
        assertEquals(TamerRank.ROOKIE_TAMER, TamerRank.fromRaw("INVALID_RANK"))
        assertEquals(TamerRank.ROOKIE_TAMER, TamerRank.fromRaw(null))
    }

    @Test
    fun digimonStage_fromRawFallsBackToFresh() {
        DigimonStage.entries.forEach { stage ->
            assertEquals(stage, DigimonStage.fromRaw(stage.name))
        }
        assertEquals(DigimonStage.FRESH, DigimonStage.fromRaw("UNKNOWN"))
        assertEquals(DigimonStage.FRESH, DigimonStage.fromRaw(null))
    }

    @Test
    fun digimonCatalog_all35SpeciesHaveValidLinksSpritesAndOpponents() {
        val all = DigimonCatalog.allSpecies
        assertEquals(35, all.size)

        val ids = all.map { it.id }.toSet()
        assertEquals("Duplicate species IDs found", 35, ids.size)

        all.forEach { sp ->
            assertTrue("Blank bio for ${sp.id}", sp.bio.isNotBlank())
            assertTrue("Blank signature move for ${sp.id}", sp.signatureMove.isNotBlank())
            assertTrue("Non-positive base stats for ${sp.id}", sp.baseStrength > 0 && sp.baseAgility > 0 && sp.baseDefense > 0)

            sp.evolutions.forEach { evo ->
                assertTrue("Invalid evolution target ${evo.targetSpeciesId} on ${sp.id}", evo.targetSpeciesId in ids)
                assertTrue("Blank summary on ${sp.id} -> ${evo.targetSpeciesId}", evo.requirementSummary.isNotBlank())
            }
            sp.preEvolutions.forEach { pre ->
                assertTrue("Invalid pre-evolution $pre on ${sp.id}", pre in ids)
            }

            val frames = DigimonSprites.getFrames(sp.spriteKey)
            assertEquals("FrameA must have 16 rows for ${sp.id}", 16, frames.frameA.size)
            assertEquals("FrameB must have 16 rows for ${sp.id}", 16, frames.frameB.size)
            frames.frameA.forEach { row -> assertEquals("FrameA row width for ${sp.id}", 16, row.length) }
            frames.frameB.forEach { row -> assertEquals("FrameB row width for ${sp.id}", 16, row.length) }
        }

        DigimonStage.entries.forEach { stage ->
            val opps = DigimonCatalog.getOpponentsForStage(stage)
            assertTrue("Expected opponents for $stage", opps.isNotEmpty())
        }

        for (lvl in 1..30) {
            assertTrue(DigimonCatalog.xpForNextLevel(lvl + 1) > DigimonCatalog.xpForNextLevel(lvl))
        }
    }

    @Test
    fun evolutionMilestones_unlockStandardAndDarkPathsCorrectly() {
        // Fresh Botamon -> Koromon requires Lv.2 & 2 meals
        val youngBotamon = samplePartner(speciesId = "botamon", stage = DigimonStage.FRESH, level = 1, mealsFed = 1)
        assertTrue(DigimonCatalog.readyEvolutions(youngBotamon).isEmpty())

        val readyBotamon = youngBotamon.copy(level = 2, mealsFed = 2)
        val botamonReady = DigimonCatalog.readyEvolutions(readyBotamon)
        assertEquals(listOf("koromon"), botamonReady.map { it.targetSpeciesId })

        // Rookie Agumon: low care mistakes -> Greymon (not Devimon)
        val disciplinedAgumon = samplePartner(
            speciesId = "agumon",
            stage = DigimonStage.ROOKIE,
            level = 8,
            wins = 5,
            trainingCount = 6,
            careMistakes = 1
        )
        val goodTargets = DigimonCatalog.readyEvolutions(disciplinedAgumon).map { it.targetSpeciesId }
        assertTrue("Expected Greymon to be ready", "greymon" in goodTargets)
        assertFalse("Devimon requires 3+ care mistakes", "devimon" in goodTargets)

        // Rookie Agumon: high care mistakes -> Devimon (not Greymon)
        val darkAgumon = samplePartner(
            speciesId = "agumon",
            stage = DigimonStage.ROOKIE,
            level = 8,
            wins = 5,
            trainingCount = 6,
            careMistakes = 4
        )
        val darkTargets = DigimonCatalog.readyEvolutions(darkAgumon).map { it.targetSpeciesId }
        assertTrue("Expected Devimon on dark path", "devimon" in darkTargets)
        assertFalse("Greymon requires <= 2 care mistakes", "greymon" in darkTargets)
    }

    @Test
    fun battleEngine_simulatesValidCombatWithAttributeNotesAndConsistentDamage() {
        val agumon = samplePartner(
            speciesId = "agumon",
            stage = DigimonStage.ROOKIE,
            level = 10,
            strength = 60,
            agility = 50,
            defense = 45
        )
        // Vaccine (Agumon) vs Virus (Devimon) -> Advantage
        val devimon = DigimonCatalog.getById("devimon")
        val advResult = BattleEngine.simulateBattle(agumon, devimon)

        assertTrue(advResult.playerMaxHp > 0)
        assertTrue(advResult.opponentMaxHp > 0)
        assertTrue(advResult.turns.isNotEmpty())
        assertTrue(advResult.turns.size <= 16)
        assertTrue("Expected advantage note, got: ${advResult.attributeNote}", advResult.attributeNote.contains("+25%"))

        val sumDealt = advResult.turns.filter { it.attackerIsPlayer }.sumOf { it.damage }
        val sumTaken = advResult.turns.filter { !it.attackerIsPlayer }.sumOf { it.damage }
        assertEquals(sumDealt, advResult.totalDamageDealt)
        assertEquals(sumTaken, advResult.totalDamageTaken)
        assertTrue(advResult.xpGained > 0)

        var prevPlayerHp = advResult.playerMaxHp
        var prevOppHp = advResult.opponentMaxHp
        advResult.turns.forEach { turn ->
            assertTrue(turn.playerHpAfter in 0..prevPlayerHp)
            assertTrue(turn.opponentHpAfter in 0..prevOppHp)
            assertNotNull(turn.summary)
            prevPlayerHp = turn.playerHpAfter
            prevOppHp = turn.opponentHpAfter
        }

        // Vaccine (Agumon) vs Data (Gabumon) -> Disadvantage
        val gabumon = DigimonCatalog.getById("gabumon")
        val disadvResult = BattleEngine.simulateBattle(agumon, gabumon)
        assertTrue(disadvResult.attributeNote.contains("-15%"))

        // Neutral matchup
        val tentomon = DigimonCatalog.getById("tentomon")
        val neutralResult = BattleEngine.simulateBattle(agumon, tentomon)
        assertEquals("Neutral Attribute Matchup", neutralResult.attributeNote)
    }

    @Test
    fun soundEngine_synthesizesNonEmptyValidPcm16ForEveryDigiviceEffect() {
        DigiviceSoundEffect.entries.forEach { effect ->
            val notes = DigiviceSoundEngine.sequenceFor(effect)
            assertTrue("Expected non-empty note sequence for $effect", notes.isNotEmpty())
            val pcm = DigiviceSoundEngine.synthesizePcm16(effect)
            assertTrue("Expected non-empty PCM buffer for $effect", pcm.isNotEmpty())
            val hasSignal = pcm.any { it != 0.toShort() }
            assertTrue("Expected audible waveform signal for $effect", hasSignal)
        }
    }
}
