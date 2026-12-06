package com.example.model

import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

data class EnemyEncounter(
    val stage: Int,
    val name: String,
    val title: String,
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val rewardStones: Int,
    val rewardQi: Int,
    val rewardEssence: Int,
    val rewardJades: Int,
    val isBoss: Boolean
)

data class CombatLogEntry(
    val id: Long,
    val text: String,
    val isPlayerAction: Boolean,
    val isHighlight: Boolean = false
)

data class BattleState(
    val encounter: EnemyEncounter,
    val playerHp: Int,
    val playerMaxHp: Int,
    val enemyHp: Int,
    val turn: Int = 1,
    val logs: List<CombatLogEntry> = emptyList(),
    val lastPlayerDamagePop: String? = null,
    val lastEnemyDamagePop: String? = null,
    val isVictory: Boolean? = null
)

object ForgeAndCombatEngine {

    private val weaponNames = listOf(
        "Pedang Besi Hitam", "Tombak Angin Utara", "Pedang Giok Hijau",
        "Golok Awan Merah", "Pedang Naga Bintang", "Tombak Petir Abadi", "Pedang Pembelah Surga"
    )
    private val robeNames = listOf(
        "Jubah Kain Kabut", "Zirah Sisik Roh", "Jubah Awan Azure",
        "Jubah Teratai Bumi", "Zirah Emas Surga", "Jubah Keabadian", "Jubah Bintang Ilahi"
    )
    private val crownNames = listOf(
        "Ikat Kepala Pengembara", "Mahkota Giok Muda", "Mahkota Bulan Sabit",
        "Mahkota Gunung Suci", "Mahkota Matahari Surga", "Mahkota Kaisar Abadi", "Mahkota Kosmos Ilahi"
    )
    private val talismanNames = listOf(
        "Jimat Kertas Kuning", "Segel Roh Penjaga", "Jimat Petir Mistik",
        "Lencana Inti Bumi", "Jimat Phoenix Surga", "Segel Jiwa Abadi", "Jimat Tao Ilahi"
    )
    private val bootsNames = listOf(
        "Sepatu Serat Bambu", "Sepatu Langkah Angin", "Sepatu Kabut Mistik",
        "Sepatu Awan Bumi", "Sepatu Kilat Surga", "Sepatu Jejak Abadi", "Sepatu Kosmos Ilahi"
    )
    private val ringNames = listOf(
        "Cincin Tembaga Kuno", "Cincin Batu Roh", "Cincin Permata Mistik",
        "Cincin Naga Bumi", "Cincin Cahaya Surga", "Cincin Ruang Abadi", "Cincin Asal Ilahi"
    )

    private val enemyPrefixes = listOf(
        "Siluman", "Iblis", "Kultivator Sesat", "Roh Jahat", "Monster Jurang", "Penjaga Kegelapan"
    )
    private val enemySubjects = listOf(
        "Serigala Darah", "Batu Golem", "Kalajengking Racun", "Naga Bayangan",
        "Harimau Hitam", "Pedang Hantu", "Raksasa Api", "Gagak Malam"
    )

    fun furnaceUpgradeCost(currentLevel: Int): Int =
        (140 * (1.38).pow((currentLevel - 1).toDouble())).roundToInt()

    fun furnaceExpRequired(currentLevel: Int): Int =
        5 + currentLevel * 3

    fun forgeRandomEquipment(
        furnaceLevel: Int,
        realmIndex: Int,
        preferredSlot: EquipmentSlot? = null,
        random: Random = Random.Default
    ): EquipmentItem {
        val slot = preferredSlot ?: EquipmentSlot.entries[random.nextInt(EquipmentSlot.entries.size)]
        val rarity = rollRarity(furnaceLevel, random)
        val itemLevel = (furnaceLevel * 2 + realmIndex * 5 + random.nextInt(1, 5)).coerceIn(1, 1000)

        val powerBase = (10.0 + itemLevel * 3.8) * (1.45).pow(realmIndex.toDouble() * 0.45) * rarity.statMultiplier

        var atk = 0
        var hp = 0
        var def = 0
        var spd = 0
        var crit = 0
        var lifesteal = 0

        when (slot) {
            EquipmentSlot.WEAPON -> {
                atk = (powerBase * 1.15).roundToInt()
                hp = (powerBase * 1.6).roundToInt()
                spd = (2 + rarity.tier * 2 + random.nextInt(0, 4))
                crit = (rarity.tier * 2 + random.nextInt(1, 5)).coerceAtMost(28)
            }
            EquipmentSlot.ROBE -> {
                atk = (powerBase * 0.35).roundToInt()
                hp = (powerBase * 4.8).roundToInt()
                def = (powerBase * 0.65).roundToInt()
                lifesteal = (rarity.tier + random.nextInt(0, 3)).coerceAtMost(12)
            }
            EquipmentSlot.CROWN -> {
                atk = (powerBase * 0.55).roundToInt()
                hp = (powerBase * 3.1).roundToInt()
                def = (powerBase * 0.42).roundToInt()
                crit = (rarity.tier + random.nextInt(0, 4)).coerceAtMost(18)
            }
            EquipmentSlot.TALISMAN -> {
                atk = (powerBase * 0.85).roundToInt()
                hp = (powerBase * 2.2).roundToInt()
                crit = (rarity.tier * 2 + random.nextInt(0, 4)).coerceAtMost(24)
                lifesteal = (rarity.tier + random.nextInt(1, 4)).coerceAtMost(15)
            }
            EquipmentSlot.BOOTS -> {
                atk = (powerBase * 0.48).roundToInt()
                hp = (powerBase * 2.4).roundToInt()
                def = (powerBase * 0.35).roundToInt()
                spd = (4 + rarity.tier * 3 + random.nextInt(1, 5))
            }
            EquipmentSlot.RING -> {
                atk = (powerBase * 0.92).roundToInt()
                hp = (powerBase * 2.0).roundToInt()
                def = (powerBase * 0.3).roundToInt()
                crit = (rarity.tier + random.nextInt(1, 5)).coerceAtMost(20)
                lifesteal = (rarity.tier + random.nextInt(0, 3)).coerceAtMost(14)
            }
        }

        val namePool = when (slot) {
            EquipmentSlot.WEAPON -> weaponNames
            EquipmentSlot.ROBE -> robeNames
            EquipmentSlot.CROWN -> crownNames
            EquipmentSlot.TALISMAN -> talismanNames
            EquipmentSlot.BOOTS -> bootsNames
            EquipmentSlot.RING -> ringNames
        }
        val itemName = namePool[(rarity.tier - 1).coerceIn(0, namePool.lastIndex)]
        val score = atk * 3 + hp / 3 + def * 2 + spd * 4 + crit * 12 + lifesteal * 15

        return EquipmentItem(
            id = slot.docId,
            slot = slot.name,
            name = itemName,
            rarity = rarity.name,
            level = itemLevel,
            atkBonus = atk.coerceAtLeast(1),
            hpBonus = hp.coerceAtLeast(5),
            defBonus = def,
            spdBonus = spd,
            critPercent = crit,
            lifestealPercent = lifesteal,
            powerScore = score.coerceAtLeast(10)
        )
    }

    private fun rollRarity(furnaceLevel: Int, random: Random): GearRarity {
        val roll = random.nextDouble() * 100.0
        val bonus = (furnaceLevel - 1) * 1.4
        return when {
            furnaceLevel >= 12 && roll < (1.2 + bonus * 0.15).coerceAtMost(9.0) -> GearRarity.DIVINE
            furnaceLevel >= 8 && roll < (3.5 + bonus * 0.35).coerceAtMost(18.0) -> GearRarity.IMMORTAL
            furnaceLevel >= 5 && roll < (8.0 + bonus * 0.65).coerceAtMost(32.0) -> GearRarity.HEAVEN
            furnaceLevel >= 3 && roll < (16.0 + bonus * 0.9).coerceAtMost(48.0) -> GearRarity.EARTH
            roll < (30.0 + bonus * 1.1).coerceAtMost(68.0) -> GearRarity.MYSTIC
            roll < (58.0 + bonus * 0.9).coerceAtMost(90.0) -> GearRarity.SPIRIT
            else -> GearRarity.MORTAL
        }
    }

    fun generateStageEncounter(stage: Int): EnemyEncounter {
        val safeStage = stage.coerceIn(1, 500)
        val isBoss = safeStage % 5 == 0
        val scale = (1.16).pow((safeStage - 1).toDouble())
        val bossMult = if (isBoss) 1.55 else 1.0

        val prefix = enemyPrefixes[(safeStage + 2) % enemyPrefixes.size]
        val subject = enemySubjects[(safeStage * 3) % enemySubjects.size]
        val name = if (isBoss) "Raja $subject" else "$prefix $subject"
        val title = if (isBoss) "Penjaga Babak $safeStage (Bos)" else "Ujian Iblis Babak $safeStage"

        return EnemyEncounter(
            stage = safeStage,
            name = name,
            title = title,
            maxHp = (180 * scale * bossMult).roundToInt(),
            atk = (18 * scale * (if (isBoss) 1.25 else 1.0)).roundToInt(),
            def = (6 * scale).roundToInt(),
            spd = (10 + safeStage * 2).coerceAtMost(240),
            rewardStones = (35 + safeStage * 18 * (if (isBoss) 2 else 1)),
            rewardQi = (30 + safeStage * 16 * (if (isBoss) 2 else 1)),
            rewardEssence = if (isBoss) 8 else 3,
            rewardJades = if (isBoss) 6 else 1,
            isBoss = isBoss
        )
    }

    fun generateTribulationEncounter(realmIndex: Int): EnemyEncounter {
        val nextTier = CultivationRealms.getTier((realmIndex + 1).coerceAtMost(7))
        val scale = (2.25).pow(realmIndex.toDouble())
        return EnemyEncounter(
            stage = (realmIndex + 1) * 10,
            name = "Petir Terobosan ${nextTier.nameId}",
            title = "Ujian Langit Menuju ${nextTier.nameId}",
            maxHp = (340 * scale).roundToInt(),
            atk = (32 * scale).roundToInt(),
            def = (14 * scale).roundToInt(),
            spd = 18 + realmIndex * 8,
            rewardStones = 180 * (realmIndex + 1),
            rewardQi = 0,
            rewardEssence = 15,
            rewardJades = 15 + realmIndex * 5,
            isBoss = true
        )
    }

    fun stepBattle(
        current: BattleState,
        playerStats: CombatStats,
        deployedSpirits: List<ArtifactSpirit>,
        random: Random = Random.Default
    ): BattleState {
        if (current.isVictory != null) return current

        var pHp = current.playerHp
        var eHp = current.enemyHp
        val logs = current.logs.toMutableList()
        var playerPop: String? = null
        var enemyPop: String? = null

        val playerFirst = playerStats.spd >= current.encounter.spd

        fun performPlayerAttack() {
            val isCrit = random.nextInt(100) < playerStats.critPercent
            val useSpiritSkill = deployedSpirits.isNotEmpty() && current.turn % 3 == 0
            val activeSpirit = if (useSpiritSkill) {
                deployedSpirits[current.turn % deployedSpirits.size]
            } else null

            val rawMult = when {
                activeSpirit != null -> 1.65 + (activeSpirit.level * 0.05)
                isCrit -> 1.75
                else -> 1.0
            }
            val rawDamage = (playerStats.atk * rawMult - current.encounter.def * 0.45)
                .roundToInt()
                .coerceAtLeast((playerStats.atk * 0.25).roundToInt().coerceAtLeast(1))

            eHp = (eHp - rawDamage).coerceAtLeast(0)
            val healAmount = (rawDamage * playerStats.lifestealPercent / 100.0).roundToInt()
            if (healAmount > 0) {
                pHp = (pHp + healAmount).coerceAtMost(current.playerMaxHp)
            }

            enemyPop = if (isCrit || activeSpirit != null) "-$rawDamage!" else "-$rawDamage"
            val actionText = when {
                activeSpirit != null -> "${activeSpirit.name} memicu [${activeSpirit.skillName}]: $rawDamage DMG!"
                isCrit -> "Serangan Kritis! Memberikan $rawDamage kerusakan."
                else -> "Menyerang ${current.encounter.name} sebesar $rawDamage DMG."
            }
            logs.add(
                0,
                CombatLogEntry(
                    id = System.nanoTime(),
                    text = actionText,
                    isPlayerAction = true,
                    isHighlight = isCrit || activeSpirit != null
                )
            )
        }

        fun performEnemyAttack() {
            if (eHp <= 0) return
            val dmg = (current.encounter.atk - playerStats.def * 0.5)
                .roundToInt()
                .coerceAtLeast((current.encounter.atk * 0.2).roundToInt().coerceAtLeast(1))
            pHp = (pHp - dmg).coerceAtLeast(0)
            playerPop = "-$dmg"
            logs.add(
                0,
                CombatLogEntry(
                    id = System.nanoTime() + 1,
                    text = "${current.encounter.name} menyerang balik sebesar $dmg DMG.",
                    isPlayerAction = false
                )
            )
        }

        if (playerFirst) {
            performPlayerAttack()
            performEnemyAttack()
        } else {
            performEnemyAttack()
            if (pHp > 0) performPlayerAttack()
        }

        val outcome = when {
            eHp <= 0 -> true
            pHp <= 0 -> false
            current.turn >= 30 -> eHp < pHp
            else -> null
        }

        return current.copy(
            playerHp = pHp,
            enemyHp = eHp,
            turn = current.turn + 1,
            logs = logs.take(16),
            lastPlayerDamagePop = playerPop,
            lastEnemyDamagePop = enemyPop,
            isVictory = outcome
        )
    }
}
