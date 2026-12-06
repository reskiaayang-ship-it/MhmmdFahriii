package com.example

import com.example.model.BattleState
import com.example.model.CultivationRealms
import com.example.model.CultivatorProfile
import com.example.model.EquipmentSlot
import com.example.model.ForgeAndCombatEngine
import com.example.model.computeCombatStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ForgeAndCombatEngineTest {

    @Test
    fun forgeRandomEquipment_producesValidStatsForAllSlots() {
        val rng = Random(42)
        EquipmentSlot.entries.forEach { slot ->
            val item = ForgeAndCombatEngine.forgeRandomEquipment(
                furnaceLevel = 5,
                realmIndex = 2,
                preferredSlot = slot,
                random = rng
            )
            assertEquals(slot, item.slotEnum)
            assertTrue(item.atkBonus >= 1)
            assertTrue(item.hpBonus >= 5)
            assertTrue(item.powerScore >= 10)
            assertTrue(item.name.isNotBlank())
        }
    }

    @Test
    fun computeCombatStats_increasesWithEquipmentAndRealm() {
        val baseProfile = CultivatorProfile(userId = "u1", realmIndex = 0, realmSubStage = 1)
        val baseStats = computeCombatStats(baseProfile, emptyMap(), emptyList())

        val weapon = ForgeAndCombatEngine.forgeRandomEquipment(
            furnaceLevel = 3,
            realmIndex = 1,
            preferredSlot = EquipmentSlot.WEAPON,
            random = Random(7)
        )
        val equippedStats = computeCombatStats(
            baseProfile.copy(realmIndex = 1, realmSubStage = 3),
            mapOf(EquipmentSlot.WEAPON to weapon),
            emptyList()
        )

        assertTrue(equippedStats.combatPower > baseStats.combatPower)
        assertTrue(equippedStats.atk > baseStats.atk)
        assertTrue(equippedStats.maxHp > baseStats.maxHp)
    }

    @Test
    fun battleEngine_resolvesStageEncounterToVictoryWhenStrong() {
        val profile = CultivatorProfile(userId = "u1", realmIndex = 2, realmSubStage = 5)
        val stats = computeCombatStats(profile, emptyMap(), emptyList())
        val encounter = ForgeAndCombatEngine.generateStageEncounter(1)
        var battle = BattleState(
            encounter = encounter,
            playerHp = stats.maxHp,
            playerMaxHp = stats.maxHp,
            enemyHp = encounter.maxHp
        )
        var steps = 0
        while (battle.isVictory == null && steps < 40) {
            battle = ForgeAndCombatEngine.stepBattle(battle, stats, emptyList(), Random(steps))
            steps++
        }
        assertNotNull(battle.isVictory)
        assertEquals(true, battle.isVictory)
    }

    @Test
    fun realmRequirements_scaleStrictlyUpward() {
        val req1 = CultivationRealms.requiredExpForNext(0, 1)
        val req2 = CultivationRealms.requiredExpForNext(0, 5)
        val req3 = CultivationRealms.requiredExpForNext(1, 1)
        assertTrue(req2 > req1)
        assertTrue(req3 > req2)
    }
}
