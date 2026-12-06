package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.model.ArtifactSpirit
import com.example.model.BattleState
import com.example.model.CombatLogEntry
import com.example.model.CombatStats
import com.example.model.CultivationRealms
import com.example.model.CultivatorProfile
import com.example.model.EquipmentItem
import com.example.model.EquipmentSlot
import com.example.model.ForgeAndCombatEngine
import com.example.model.SpiritCatalog
import com.example.model.SpiritTemplate
import com.example.model.computeCombatStats
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class GameCloudData(
    val profile: CultivatorProfile,
    val equipmentBySlot: Map<EquipmentSlot, EquipmentItem>,
    val spirits: List<ArtifactSpirit>,
    val stats: CombatStats
)

data class GameActionState(
    val pendingForgedItem: EquipmentItem? = null,
    val autoForgeRunning: Boolean = false,
    val autoEquipBetterOnly: Boolean = true,
    val isFurnaceAnimating: Boolean = false,
    val battleState: BattleState? = null,
    val isTribulationBattle: Boolean = false,
    val idleStonesAccumulated: Int = 0,
    val idleQiAccumulated: Int = 0,
    val statusBanner: String? = null
)

class GameViewModel(
    private val repository: GameRepository,
    private val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    val cloudState: StateFlow<UiState<GameCloudData>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeEquipment(currentUserId),
        repository.observeSpirits(currentUserId)
    ) { profile, equipmentList, spiritsList ->
        val safeProfile = profile ?: CultivatorProfile(userId = currentUserId)
        val equipMap = equipmentList.associateBy { it.slotEnum }
        val stats = computeCombatStats(safeProfile, equipMap, spiritsList)
        GameCloudData(
            profile = safeProfile,
            equipmentBySlot = equipMap,
            spirits = spiritsList.sortedByDescending { it.rarityEnum.tier },
            stats = stats
        )
    }.map<GameCloudData, UiState<GameCloudData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Gagal mengamati data permainan", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data kultivasi."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _actionState = MutableStateFlow(GameActionState())
    val actionState: StateFlow<GameActionState> = _actionState.asStateFlow()

    private var autoForgeJob: Job? = null
    private var battleLoopJob: Job? = null
    private var idleGeneratorJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureInitialProfile(currentUserId, initialDisplayName)
        }
        startIdleGenerator()
    }

    private fun currentCloudData(): GameCloudData? =
        (cloudState.value as? UiState.Success)?.data

    private fun startIdleGenerator() {
        idleGeneratorJob?.cancel()
        idleGeneratorJob = viewModelScope.launch {
            while (isActive) {
                delay(3000L)
                val cloud = currentCloudData() ?: continue
                val stageFactor = cloud.profile.highestStage
                val gainStones = 6 + stageFactor * 3
                val gainQi = 5 + stageFactor * 2
                _actionState.update { state ->
                    state.copy(
                        idleStonesAccumulated = (state.idleStonesAccumulated + gainStones).coerceAtMost(99999),
                        idleQiAccumulated = (state.idleQiAccumulated + gainQi).coerceAtMost(99999)
                    )
                }
            }
        }
    }

    fun claimIdleRewards() {
        val cloud = currentCloudData() ?: return
        val stones = _actionState.value.idleStonesAccumulated
        val qi = _actionState.value.idleQiAccumulated
        if (stones <= 0 && qi <= 0) return

        val updated = cloud.profile.copy(
            spiritStones = cloud.profile.spiritStones + stones,
            cultivationExp = cloud.profile.cultivationExp + qi,
            forgingEssence = cloud.profile.forgingEssence + 3
        )
        _actionState.update {
            it.copy(
                idleStonesAccumulated = 0,
                idleQiAccumulated = 0,
                statusBanner = "Mengklaim hadiah meditasi: +$stones Batu Roh, +$qi Qi, +3 Esensi Tempa!"
            )
        }
        viewModelScope.launch {
            repository.updateProfile(currentUserId, updated)
        }
    }

    fun dismissBanner() {
        _actionState.update { it.copy(statusBanner = null) }
    }

    fun forgeOnce() {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        if (profile.forgingEssence <= 0) {
            stopAutoForge()
            _actionState.update {
                it.copy(statusBanner = "Esensi Tempa habis! Kalahkan monster di Arena atau meditasi untuk mengisi ulang.")
            }
            return
        }
        if (_actionState.value.pendingForgedItem != null) {
            return
        }

        val forged = ForgeAndCombatEngine.forgeRandomEquipment(
            furnaceLevel = profile.furnaceLevel,
            realmIndex = profile.realmIndex
        )
        _actionState.update {
            it.copy(
                isFurnaceAnimating = true,
                pendingForgedItem = forged
            )
        }
        viewModelScope.launch {
            delay(280L)
            _actionState.update { it.copy(isFurnaceAnimating = false) }
        }
    }

    fun toggleAutoForge() {
        if (_actionState.value.autoForgeRunning) {
            stopAutoForge()
        } else {
            startAutoForge()
        }
    }

    fun setAutoEquipBetterOnly(enabled: Boolean) {
        _actionState.update { it.copy(autoEquipBetterOnly = enabled) }
    }

    private fun startAutoForge() {
        _actionState.update { it.copy(autoForgeRunning = true, statusBanner = "Auto-Tempa diaktifkan!") }
        autoForgeJob?.cancel()
        autoForgeJob = viewModelScope.launch {
            while (isActive && _actionState.value.autoForgeRunning) {
                val cloud = currentCloudData()
                if (cloud == null) {
                    delay(400L)
                    continue
                }
                val profile = cloud.profile
                if (profile.forgingEssence <= 0) {
                    stopAutoForge()
                    _actionState.update {
                        it.copy(statusBanner = "Auto-Tempa berhenti: Esensi Tempa habis.")
                    }
                    break
                }

                val pending = _actionState.value.pendingForgedItem
                if (pending == null) {
                    val forged = ForgeAndCombatEngine.forgeRandomEquipment(
                        furnaceLevel = profile.furnaceLevel,
                        realmIndex = profile.realmIndex
                    )
                    _actionState.update { it.copy(isFurnaceAnimating = true, pendingForgedItem = forged) }
                    delay(350L)
                    _actionState.update { it.copy(isFurnaceAnimating = false) }
                    delay(650L)
                } else {
                    val currentInSlot = cloud.equipmentBySlot[pending.slotEnum]
                    val isBetter = currentInSlot == null || pending.powerScore > currentInSlot.powerScore
                    if (_actionState.value.autoEquipBetterOnly && !isBetter) {
                        salvagePendingItem()
                    } else if (isBetter) {
                        equipPendingItem()
                    } else {
                        // Wait for manual decision when autoEquipBetterOnly is false
                        stopAutoForge()
                        break
                    }
                    delay(500L)
                }
            }
        }
    }

    fun stopAutoForge() {
        autoForgeJob?.cancel()
        autoForgeJob = null
        _actionState.update { it.copy(autoForgeRunning = false) }
    }

    fun equipPendingItem() {
        val cloud = currentCloudData() ?: return
        val pending = _actionState.value.pendingForgedItem ?: return
        val profile = cloud.profile
        val existingInSlot = cloud.equipmentBySlot[pending.slotEnum]

        val salvageBonusStones = existingInSlot?.rarityEnum?.salvageStones ?: 0
        val salvageBonusQi = existingInSlot?.rarityEnum?.salvageQi ?: 0

        val updatedProfile = profile.copy(
            forgingEssence = (profile.forgingEssence - 1).coerceAtLeast(0),
            totalForged = profile.totalForged + 1,
            furnaceExp = profile.furnaceExp + 1,
            spiritStones = profile.spiritStones + salvageBonusStones,
            cultivationExp = profile.cultivationExp + salvageBonusQi
        )

        _actionState.update {
            it.copy(
                pendingForgedItem = null,
                statusBanner = "Memasang ${pending.name} (${pending.rarityEnum.labelId})! +$salvageBonusStones Batu Roh."
            )
        }
        viewModelScope.launch {
            val result = repository.equipItemAndSyncProfile(
                userId = currentUserId,
                item = pending.copy(userId = currentUserId),
                slotAlreadyEquipped = existingInSlot != null,
                updatedProfile = updatedProfile
            )
            if (result.isFailure) {
                _actionState.update { it.copy(statusBanner = "Gagal menyimpan perlengkapan ke cloud.") }
            }
        }
    }

    fun salvagePendingItem() {
        val cloud = currentCloudData() ?: return
        val pending = _actionState.value.pendingForgedItem ?: return
        val profile = cloud.profile

        val stonesGain = pending.rarityEnum.salvageStones
        val qiGain = pending.rarityEnum.salvageQi

        val updatedProfile = profile.copy(
            forgingEssence = (profile.forgingEssence - 1).coerceAtLeast(0),
            totalForged = profile.totalForged + 1,
            furnaceExp = profile.furnaceExp + 1,
            spiritStones = profile.spiritStones + stonesGain,
            cultivationExp = profile.cultivationExp + qiGain
        )

        _actionState.update {
            it.copy(
                pendingForgedItem = null,
                statusBanner = "Melebur ${pending.name}: +$stonesGain Batu Roh, +$qiGain Qi!"
            )
        }
        viewModelScope.launch {
            repository.updateProfile(currentUserId, updatedProfile)
        }
    }

    fun upgradeFurnace() {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        if (profile.furnaceLevel >= 50) {
            _actionState.update { it.copy(statusBanner = "Tungku Roh sudah mencapai level puncak!") }
            return
        }
        val cost = ForgeAndCombatEngine.furnaceUpgradeCost(profile.furnaceLevel)
        if (profile.spiritStones < cost) {
            _actionState.update { it.copy(statusBanner = "Butuh $cost Batu Roh untuk menaikkan Tungku!") }
            return
        }
        val nextLevel = profile.furnaceLevel + 1
        val updated = profile.copy(
            furnaceLevel = nextLevel,
            furnaceExp = 0,
            spiritStones = profile.spiritStones - cost,
            forgingEssence = profile.forgingEssence + 8
        )
        _actionState.update {
            it.copy(statusBanner = "Tungku Roh naik ke Lv.$nextLevel! (+8 Esensi Tempa)")
        }
        viewModelScope.launch {
            repository.updateProfile(currentUserId, updated)
        }
    }

    fun replenishEssenceWithJades() {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        val cost = 10
        if (profile.immortalJades < cost) {
            _actionState.update { it.copy(statusBanner = "Giok Abadi tidak cukup (Butuh 10 Giok).") }
            return
        }
        val updated = profile.copy(
            immortalJades = profile.immortalJades - cost,
            forgingEssence = profile.forgingEssence + 25
        )
        _actionState.update { it.copy(statusBanner = "Menukar 10 Giok Abadi -> +25 Esensi Tempa!") }
        viewModelScope.launch {
            repository.updateProfile(currentUserId, updated)
        }
    }

    fun meditateForQi() {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        val qiGain = 45 + profile.realmIndex * 35 + profile.highestStage * 12
        val updated = profile.copy(
            cultivationExp = profile.cultivationExp + qiGain,
            forgingEssence = profile.forgingEssence + 2
        )
        _actionState.update {
            it.copy(statusBanner = "Meditasi Pernapasan Roh: +$qiGain Qi & +2 Esensi Tempa.")
        }
        viewModelScope.launch {
            repository.updateProfile(currentUserId, updated)
        }
    }

    fun advanceSubStageOrChallengeTribulation() {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        if (CultivationRealms.isMaxRealm(profile.realmIndex, profile.realmSubStage)) {
            _actionState.update { it.copy(statusBanner = "Anda telah mencapai puncak Abadi Surgawi!") }
            return
        }
        val required = CultivationRealms.requiredExpForNext(profile.realmIndex, profile.realmSubStage)
        if (profile.cultivationExp < required) {
            _actionState.update { it.copy(statusBanner = "Qi belum penuh! Kumpulkan $required Qi terlebih dahulu.") }
            return
        }

        if (profile.realmSubStage < 10) {
            val nextSub = profile.realmSubStage + 1
            val updated = profile.copy(
                realmSubStage = nextSub,
                cultivationExp = (profile.cultivationExp - required).coerceAtLeast(0),
                immortalJades = profile.immortalJades + 5
            )
            val tier = CultivationRealms.getTier(profile.realmIndex)
            _actionState.update {
                it.copy(statusBanner = "Meningkat ke ${tier.nameId} Lapisan $nextSub! (+5 Giok Abadi)")
            }
            viewModelScope.launch {
                repository.updateProfile(currentUserId, updated)
            }
        } else {
            // Major Realm Breakthrough requires defeating Tribulation Boss!
            startBattle(isTribulation = true)
        }
    }

    fun startBattle(isTribulation: Boolean = false) {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        val encounter = if (isTribulation) {
            ForgeAndCombatEngine.generateTribulationEncounter(profile.realmIndex)
        } else {
            ForgeAndCombatEngine.generateStageEncounter(profile.currentStage)
        }

        val initialBattle = BattleState(
            encounter = encounter,
            playerHp = cloud.stats.maxHp,
            playerMaxHp = cloud.stats.maxHp,
            enemyHp = encounter.maxHp,
            turn = 1,
            logs = listOf(
                CombatLogEntry(
                    id = System.nanoTime(),
                    text = "Pertarungan dimulai melawan ${encounter.name}!",
                    isPlayerAction = true,
                    isHighlight = true
                )
            )
        )
        _actionState.update {
            it.copy(
                battleState = initialBattle,
                isTribulationBattle = isTribulation
            )
        }

        battleLoopJob?.cancel()
        battleLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(750L)
                val currentBattle = _actionState.value.battleState ?: break
                if (currentBattle.isVictory != null) break

                val latestCloud = currentCloudData() ?: break
                val deployed = latestCloud.spirits.filter { it.deployed }
                val nextBattle = ForgeAndCombatEngine.stepBattle(
                    current = currentBattle,
                    playerStats = latestCloud.stats,
                    deployedSpirits = deployed
                )
                _actionState.update { it.copy(battleState = nextBattle) }

                if (nextBattle.isVictory != null) {
                    handleBattleFinished(nextBattle.isVictory, nextBattle, latestCloud, isTribulation)
                    break
                }
            }
        }
    }

    private fun handleBattleFinished(
        victory: Boolean,
        battle: BattleState,
        cloud: GameCloudData,
        isTribulation: Boolean
    ) {
        val profile = cloud.profile
        if (victory) {
            val enc = battle.encounter
            if (isTribulation) {
                val required = CultivationRealms.requiredExpForNext(profile.realmIndex, profile.realmSubStage)
                val nextRealm = (profile.realmIndex + 1).coerceAtMost(7)
                val tier = CultivationRealms.getTier(nextRealm)
                val updated = profile.copy(
                    realmIndex = nextRealm,
                    realmSubStage = 1,
                    cultivationExp = (profile.cultivationExp - required).coerceAtLeast(0),
                    spiritStones = profile.spiritStones + enc.rewardStones,
                    forgingEssence = profile.forgingEssence + enc.rewardEssence,
                    immortalJades = profile.immortalJades + enc.rewardJades
                )
                _actionState.update {
                    it.copy(
                        statusBanner = "TEROBOSAN BERHASIL! Anda menembus alam ${tier.nameId}!"
                    )
                }
                viewModelScope.launch {
                    repository.updateProfile(currentUserId, updated)
                }
            } else {
                val nextStage = (profile.currentStage + 1).coerceAtMost(500)
                val nextHighest = maxOf(profile.highestStage, nextStage)
                val updated = profile.copy(
                    currentStage = nextStage,
                    highestStage = nextHighest,
                    spiritStones = profile.spiritStones + enc.rewardStones,
                    cultivationExp = profile.cultivationExp + enc.rewardQi,
                    forgingEssence = profile.forgingEssence + enc.rewardEssence,
                    immortalJades = profile.immortalJades + enc.rewardJades
                )
                _actionState.update {
                    it.copy(
                        statusBanner = "Menang di Babak ${enc.stage}! +${enc.rewardStones} Batu Roh, +${enc.rewardEssence} Esensi, +${enc.rewardJades} Giok."
                    )
                }
                viewModelScope.launch {
                    repository.updateProfile(currentUserId, updated)
                }
            }
        } else {
            val consolationQi = 15 + profile.currentStage * 4
            val updated = profile.copy(cultivationExp = profile.cultivationExp + consolationQi)
            _actionState.update {
                it.copy(statusBanner = "Kalah! Tempa artefak lebih kuat lagi. (+$consolationQi Qi dari pengalaman tempur)")
            }
            viewModelScope.launch {
                repository.updateProfile(currentUserId, updated)
            }
        }
    }

    fun clearBattle() {
        battleLoopJob?.cancel()
        battleLoopJob = null
        _actionState.update { it.copy(battleState = null, isTribulationBattle = false) }
    }

    fun summonOrUpgradeSpirit(template: SpiritTemplate) {
        val cloud = currentCloudData() ?: return
        val profile = cloud.profile
        val existing = cloud.spirits.firstOrNull { it.templateId == template.templateId }

        if (existing == null) {
            if (profile.immortalJades < template.summonJadeCost) {
                _actionState.update {
                    it.copy(statusBanner = "Butuh ${template.summonJadeCost} Giok Abadi untuk memanggil ${template.name}.")
                }
                return
            }
            val deployedCount = cloud.spirits.count { it.deployed }
            val newSpirit = ArtifactSpirit(
                id = template.templateId,
                userId = currentUserId,
                templateId = template.templateId,
                name = template.name,
                title = template.title,
                rarity = template.rarity.name,
                level = 1,
                atkPercent = template.baseAtkPercent,
                hpPercent = template.baseHpPercent,
                skillName = template.skillName,
                skillDesc = template.skillDesc,
                deployed = deployedCount < 2
            )
            val updatedProfile = profile.copy(
                immortalJades = profile.immortalJades - template.summonJadeCost
            )
            _actionState.update {
                it.copy(statusBanner = "Berhasil memanggil ${template.name}!")
            }
            viewModelScope.launch {
                repository.unlockOrUpgradeSpirit(
                    userId = currentUserId,
                    spirit = newSpirit,
                    alreadyUnlocked = false,
                    updatedProfile = updatedProfile
                )
            }
        } else {
            if (existing.level >= 100) {
                _actionState.update { it.copy(statusBanner = "${existing.name} sudah di level maksimal!") }
                return
            }
            val stoneCost = (120 * existing.level * 1.25).roundToInt()
            if (profile.spiritStones < stoneCost) {
                _actionState.update {
                    it.copy(statusBanner = "Butuh $stoneCost Batu Roh untuk melatih ${existing.name}.")
                }
                return
            }
            val upgraded = existing.copy(
                level = existing.level + 1,
                atkPercent = (existing.atkPercent + 4).coerceAtMost(500),
                hpPercent = (existing.hpPercent + 4).coerceAtMost(500)
            )
            val updatedProfile = profile.copy(spiritStones = profile.spiritStones - stoneCost)
            _actionState.update {
                it.copy(statusBanner = "${existing.name} naik ke Lv.${upgraded.level}!")
            }
            viewModelScope.launch {
                repository.unlockOrUpgradeSpirit(
                    userId = currentUserId,
                    spirit = upgraded,
                    alreadyUnlocked = true,
                    updatedProfile = updatedProfile
                )
            }
        }
    }

    fun toggleSpiritDeploy(spirit: ArtifactSpirit) {
        val cloud = currentCloudData() ?: return
        val currentlyDeployed = cloud.spirits.count { it.deployed }
        val nextDeployed = !spirit.deployed
        if (nextDeployed && currentlyDeployed >= 2) {
            _actionState.update {
                it.copy(statusBanner = "Maksimal 2 Roh Artefak dapat bertarung bersama. Lepaskan satu roh terlebih dahulu.")
            }
            return
        }
        viewModelScope.launch {
            repository.setSpiritDeployed(currentUserId, spirit.templateId, nextDeployed)
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoForgeJob?.cancel()
        battleLoopJob?.cancel()
        idleGeneratorJob?.cancel()
    }

    private companion object {
        const val TAG = "GameViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
