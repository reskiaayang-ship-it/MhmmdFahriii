package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityDivine
import com.example.ui.theme.RarityEarth
import com.example.ui.theme.RarityHeaven
import com.example.ui.theme.RarityImmortal
import com.example.ui.theme.RarityMortal
import com.example.ui.theme.RarityMystic
import com.example.ui.theme.RaritySpirit
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.pow
import kotlin.math.roundToInt

enum class EquipmentSlot(
    val docId: String,
    val labelId: String,
    val subtitleId: String
) {
    WEAPON("weapon", "Senjata", "Pedang & Tombak Roh"),
    ROBE("robe", "Jubah", "Pelindung Qi"),
    CROWN("crown", "Mahkota", "Mahkota Bintang"),
    TALISMAN("talisman", "Jimat", "Aksesoris Segel"),
    BOOTS("boots", "Sepatu", "Langkah Awan"),
    RING("ring", "Cincin", "Cincin Kosmos");

    companion object {
        fun fromRaw(raw: String): EquipmentSlot =
            entries.firstOrNull { it.name == raw } ?: WEAPON
    }
}

enum class GearRarity(
    val labelId: String,
    val tier: Int,
    val statMultiplier: Double,
    val color: Color,
    val salvageStones: Int,
    val salvageQi: Int
) {
    MORTAL("Fana", 1, 1.0, RarityMortal, 15, 18),
    SPIRIT("Roh", 2, 1.45, RaritySpirit, 30, 36),
    MYSTIC("Mistik", 3, 2.05, RarityMystic, 65, 75),
    EARTH("Bumi", 4, 2.9, RarityEarth, 130, 150),
    HEAVEN("Surga", 5, 4.1, RarityHeaven, 260, 310),
    IMMORTAL("Abadi", 6, 5.8, RarityImmortal, 520, 620),
    DIVINE("Ilahi", 7, 8.2, RarityDivine, 1000, 1250);

    companion object {
        fun fromRaw(raw: String): GearRarity =
            entries.firstOrNull { it.name == raw } ?: MORTAL
    }
}

data class RealmTier(
    val index: Int,
    val nameId: String,
    val titleEn: String,
    val baseAtk: Int,
    val baseHp: Int,
    val baseDef: Int,
    val baseSpd: Int,
    val guardianName: String
)

object CultivationRealms {
    val tiers = listOf(
        RealmTier(0, "Pemurnian Qi", "Qi Condensation", 24, 220, 10, 12, "Siluman Serigala Kabut"),
        RealmTier(1, "Fondasi Roh", "Foundation Establishment", 65, 580, 28, 18, "Penjaga Kuil Batu"),
        RealmTier(2, "Inti Emas", "Golden Core", 160, 1450, 68, 25, "Jenderal Iblis Merah"),
        RealmTier(3, "Jiwa Baru", "Nascent Soul", 390, 3500, 155, 34, "Bayangan Naga Hitam"),
        RealmTier(4, "Pemutusan Roh", "Spirit Severing", 920, 8400, 340, 45, "Tuan Jurang Kegelapan"),
        RealmTier(5, "Kehampaan Ilahi", "Void Refining", 2150, 19500, 760, 58, "Roh Pedang Kuno"),
        RealmTier(6, "Mahayana", "Mahayana", 4800, 44000, 1650, 74, "Raja Iblis Sembilan Langit"),
        RealmTier(7, "Abadi Surgawi", "Heavenly Immortal", 11000, 98000, 3600, 95, "Avatar Petir Surgawi")
    )

    fun getTier(index: Int): RealmTier = tiers[index.coerceIn(0, tiers.lastIndex)]

    fun requiredExpForNext(realmIndex: Int, subStage: Int): Int {
        val base = 120.0 * (2.35).pow(realmIndex.toDouble())
        val layerFactor = 1.0 + (subStage - 1) * 0.28
        return (base * layerFactor).roundToInt().coerceAtLeast(100)
    }

    fun isMaxRealm(realmIndex: Int, subStage: Int): Boolean =
        realmIndex >= tiers.lastIndex && subStage >= 10
}

@Keep
@IgnoreExtraProperties
data class CultivatorProfile(
    val userId: String = "",
    val cultivatorName: String = "Pandai Besi Lin",
    val realmIndex: Int = 0,
    val realmSubStage: Int = 1,
    val cultivationExp: Int = 0,
    val furnaceLevel: Int = 1,
    val furnaceExp: Int = 0,
    val spiritStones: Int = 240,
    val immortalJades: Int = 30,
    val forgingEssence: Int = 45,
    val currentStage: Int = 1,
    val highestStage: Int = 1,
    val totalForged: Int = 0,
    val autoForgeUnlocked: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "cultivatorName" to cultivatorName.ifBlank { "Pandai Besi Lin" }.take(30),
        "realmIndex" to realmIndex.coerceIn(0, 7),
        "realmSubStage" to realmSubStage.coerceIn(1, 10),
        "cultivationExp" to cultivationExp.coerceAtLeast(0),
        "furnaceLevel" to furnaceLevel.coerceIn(1, 50),
        "furnaceExp" to furnaceExp.coerceAtLeast(0),
        "spiritStones" to spiritStones.coerceAtLeast(0),
        "immortalJades" to immortalJades.coerceAtLeast(0),
        "forgingEssence" to forgingEssence.coerceAtLeast(0),
        "currentStage" to currentStage.coerceIn(1, 500),
        "highestStage" to highestStage.coerceIn(1, 500),
        "totalForged" to totalForged.coerceAtLeast(0),
        "autoForgeUnlocked" to autoForgeUnlocked,
        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "cultivatorName" to cultivatorName.ifBlank { "Pandai Besi Lin" }.take(30),
        "realmIndex" to realmIndex.coerceIn(0, 7),
        "realmSubStage" to realmSubStage.coerceIn(1, 10),
        "cultivationExp" to cultivationExp.coerceAtLeast(0),
        "furnaceLevel" to furnaceLevel.coerceIn(1, 50),
        "furnaceExp" to furnaceExp.coerceAtLeast(0),
        "spiritStones" to spiritStones.coerceAtLeast(0),
        "immortalJades" to immortalJades.coerceAtLeast(0),
        "forgingEssence" to forgingEssence.coerceAtLeast(0),
        "currentStage" to currentStage.coerceIn(1, 500),
        "highestStage" to highestStage.coerceIn(1, 500),
        "totalForged" to totalForged.coerceAtLeast(0),
        "autoForgeUnlocked" to autoForgeUnlocked,
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class EquipmentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val slot: String = EquipmentSlot.WEAPON.name,
    val name: String = "",
    val rarity: String = GearRarity.MORTAL.name,
    val level: Int = 1,
    val atkBonus: Int = 0,
    val hpBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val critPercent: Int = 0,
    val lifestealPercent: Int = 0,
    val powerScore: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val slotEnum: EquipmentSlot get() = EquipmentSlot.fromRaw(slot)
    val rarityEnum: GearRarity get() = GearRarity.fromRaw(rarity)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "slot" to slotEnum.name,
        "name" to name.ifBlank { "Artefak Roh" }.take(50),
        "rarity" to rarityEnum.name,
        "level" to level.coerceIn(1, 1000),
        "atkBonus" to atkBonus.coerceAtLeast(0),
        "hpBonus" to hpBonus.coerceAtLeast(0),
        "defBonus" to defBonus.coerceAtLeast(0),
        "spdBonus" to spdBonus.coerceAtLeast(0),
        "critPercent" to critPercent.coerceIn(0, 100),
        "lifestealPercent" to lifestealPercent.coerceIn(0, 100),
        "powerScore" to powerScore.coerceAtLeast(0),
        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "name" to name.ifBlank { "Artefak Roh" }.take(50),
        "rarity" to rarityEnum.name,
        "level" to level.coerceIn(1, 1000),
        "atkBonus" to atkBonus.coerceAtLeast(0),
        "hpBonus" to hpBonus.coerceAtLeast(0),
        "defBonus" to defBonus.coerceAtLeast(0),
        "spdBonus" to spdBonus.coerceAtLeast(0),
        "critPercent" to critPercent.coerceIn(0, 100),
        "lifestealPercent" to lifestealPercent.coerceIn(0, 100),
        "powerScore" to powerScore.coerceAtLeast(0),
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ArtifactSpirit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    val name: String = "",
    val title: String = "",
    val rarity: String = GearRarity.SPIRIT.name,
    val level: Int = 1,
    val atkPercent: Int = 10,
    val hpPercent: Int = 10,
    val skillName: String = "",
    val skillDesc: String = "",
    val deployed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val rarityEnum: GearRarity get() = GearRarity.fromRaw(rarity)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "templateId" to templateId.take(40),
        "name" to name.take(40),
        "title" to title.take(50),
        "rarity" to (if (rarityEnum == GearRarity.MORTAL) GearRarity.SPIRIT else rarityEnum).name,
        "level" to level.coerceIn(1, 100),
        "atkPercent" to atkPercent.coerceIn(0, 500),
        "hpPercent" to hpPercent.coerceIn(0, 500),
        "skillName" to skillName.take(40),
        "skillDesc" to skillDesc.take(120),
        "deployed" to deployed,
        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
    )
}

data class SpiritTemplate(
    val templateId: String,
    val name: String,
    val title: String,
    val rarity: GearRarity,
    val baseAtkPercent: Int,
    val baseHpPercent: Int,
    val skillName: String,
    val skillDesc: String,
    val summonJadeCost: Int
)

object SpiritCatalog {
    val templates = listOf(
        SpiritTemplate(
            templateId = "jade_fox",
            name = "Rubah Giok Ekor Sembilan",
            title = "Penjaga Ilusi Hutan Roh",
            rarity = GearRarity.SPIRIT,
            baseAtkPercent = 12,
            baseHpPercent = 14,
            skillName = "Cakar Cahaya Bulan",
            skillDesc = "Serangan cepat 135% ATK dan memulihkan 8% HP.",
            summonJadeCost = 20
        ),
        SpiritTemplate(
            templateId = "star_sword",
            name = "Roh Pedang Bintang",
            title = "Jiwa Artefak Tempa Pertama",
            rarity = GearRarity.MYSTIC,
            baseAtkPercent = 20,
            baseHpPercent = 10,
            skillName = "Hujan Pedang Langit",
            skillDesc = "Menghujani musuh dengan 160% ATK kritis tinggi.",
            summonJadeCost = 35
        ),
        SpiritTemplate(
            templateId = "black_tortoise",
            name = "Kura-Kura Hitam Utara",
            title = "Perisai Abadi Xuanwu",
            rarity = GearRarity.EARTH,
            baseAtkPercent = 15,
            baseHpPercent = 32,
            skillName = "Benteng Samudra",
            skillDesc = "Menghantam musuh 140% ATK dan memulihkan 14% HP.",
            summonJadeCost = 55
        ),
        SpiritTemplate(
            templateId = "vermilion_bird",
            name = "Burung Vermilion",
            title = "Penguasa Api Tungku Purba",
            rarity = GearRarity.HEAVEN,
            baseAtkPercent = 34,
            baseHpPercent = 22,
            skillName = "Kobaran Api Surga",
            skillDesc = "Ledakan api suci sebesar 195% ATK ke iblis.",
            summonJadeCost = 85
        ),
        SpiritTemplate(
            templateId = "white_tiger",
            name = "Macan Putih Surgawi",
            title = "Dewa Perang Barat",
            rarity = GearRarity.IMMORTAL,
            baseAtkPercent = 48,
            baseHpPercent = 30,
            skillName = "Auman Pemecah Langit",
            skillDesc = "Serangan brutal 230% ATK menembus pertahanan.",
            summonJadeCost = 130
        ),
        SpiritTemplate(
            templateId = "azure_dragon",
            name = "Naga Azure Abadi",
            title = "Penguasa Petir & Awan Timur",
            rarity = GearRarity.DIVINE,
            baseAtkPercent = 65,
            baseHpPercent = 50,
            skillName = "Murka Petir Sembilan Surga",
            skillDesc = "Menyambar musuh dengan 270% ATK dan hisap jiwa.",
            summonJadeCost = 200
        )
    )
}

data class CombatStats(
    val atk: Int,
    val maxHp: Int,
    val def: Int,
    val spd: Int,
    val critPercent: Int,
    val lifestealPercent: Int,
    val combatPower: Int
)

fun computeCombatStats(
    profile: CultivatorProfile,
    equipment: Map<EquipmentSlot, EquipmentItem>,
    spirits: List<ArtifactSpirit>
): CombatStats {
    val tier = CultivationRealms.getTier(profile.realmIndex)
    val subMult = 1.0 + (profile.realmSubStage - 1) * 0.14

    var atk = (tier.baseAtk * subMult).roundToInt()
    var hp = (tier.baseHp * subMult).roundToInt()
    var def = (tier.baseDef * subMult).roundToInt()
    var spd = tier.baseSpd + (profile.realmSubStage - 1)
    var crit = 6 + profile.realmIndex * 2
    var lifesteal = 2

    equipment.values.forEach { item ->
        atk += item.atkBonus
        hp += item.hpBonus
        def += item.defBonus
        spd += item.spdBonus
        crit += item.critPercent
        lifesteal += item.lifestealPercent
    }

    val deployedSpirits = spirits.filter { it.deployed }
    val atkBonusPct = deployedSpirits.sumOf { it.atkPercent }
    val hpBonusPct = deployedSpirits.sumOf { it.hpPercent }

    atk = (atk * (1.0 + atkBonusPct / 100.0)).roundToInt()
    hp = (hp * (1.0 + hpBonusPct / 100.0)).roundToInt()

    crit = crit.coerceIn(0, 85)
    lifesteal = lifesteal.coerceIn(0, 45)
    val cp = atk * 3 + hp / 3 + def * 2 + spd * 4 + crit * 12 + lifesteal * 15

    return CombatStats(
        atk = atk,
        maxHp = hp,
        def = def,
        spd = spd,
        critPercent = crit,
        lifestealPercent = lifesteal,
        combatPower = cp
    )
}
