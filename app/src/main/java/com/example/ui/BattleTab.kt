package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ForgeAndCombatEngine
import com.example.ui.theme.CharcoalScroll
import com.example.ui.theme.CrimsonElixir
import com.example.ui.theme.DeepJadeSurface
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.JadeGlow
import com.example.ui.theme.MutedSilverInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SpiritualJade
import com.example.ui.theme.SubtleInkBorder
import com.example.ui.theme.XuanParchment

@Composable
fun BattleTab(
    cloud: GameCloudData,
    action: GameActionState,
    onStartStageBattle: () -> Unit,
    onClaimIdle: () -> Unit,
    onClearBattle: () -> Unit
) {
    val profile = cloud.profile
    val previewEncounter = action.battleState?.encounter
        ?: ForgeAndCombatEngine.generateStageEncounter(profile.currentStage)
    val battle = action.battleState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Idle Rewards Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepJadeSurface.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, SpiritualJade.copy(alpha = 0.5f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hadiah Meditasi Idle (Babak ${profile.highestStage})",
                        style = MaterialTheme.typography.titleSmall,
                        color = JadeGlow
                    )
                    Text(
                        text = "+${action.idleStonesAccumulated} Batu Roh • +${action.idleQiAccumulated} Qi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = XuanParchment
                    )
                }
                Button(
                    onClick = onClaimIdle,
                    enabled = action.idleStonesAccumulated > 0 || action.idleQiAccumulated > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpiritualJade,
                        contentColor = ObsidianInk
                    ),
                    modifier = Modifier.testTag("claim_idle_button")
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Klaim", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Combat Arena Stage
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalScroll.copy(alpha = 0.92f)),
            border = BorderStroke(
                1.5.dp,
                if (previewEncounter.isBoss) CrimsonElixir.copy(alpha = 0.7f) else SubtleInkBorder
            ),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = previewEncounter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (previewEncounter.isBoss) CrimsonElixir else ImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hadiah: ${previewEncounter.rewardStones} Roh • ${previewEncounter.rewardEssence} Esensi • ${previewEncounter.rewardJades} Giok",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSilverInk
                        )
                    }
                    if (battle != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianInk
                        ) {
                            Text(
                                text = "Giliran ${battle.turn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ImperialGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Duelist Showcase
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pHp = battle?.playerHp ?: cloud.stats.maxHp
                    val pMax = battle?.playerMaxHp ?: cloud.stats.maxHp
                    val eHp = battle?.enemyHp ?: previewEncounter.maxHp
                    val eMax = previewEncounter.maxHp

                    FighterStatusColumn(
                        name = profile.cultivatorName,
                        hp = pHp,
                        maxHp = pMax,
                        imageRes = R.drawable.img_cultivator_avatar,
                        accent = SpiritualJade,
                        damagePop = battle?.lastPlayerDamagePop,
                        modifier = Modifier.weight(1f)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsKabaddi,
                            contentDescription = "Pertarungan",
                            tint = ImperialGold,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.labelLarge,
                            color = ImperialGold
                        )
                    }

                    FighterStatusColumn(
                        name = previewEncounter.name,
                        hp = eHp,
                        maxHp = eMax,
                        imageRes = R.drawable.img_demon_boss,
                        accent = CrimsonElixir,
                        damagePop = battle?.lastEnemyDamagePop,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val deployed = cloud.spirits.filter { it.deployed }
                if (deployed.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ImperialGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Roh Aktif: ${deployed.joinToString(", ") { it.name }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ImperialGold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (battle == null || battle.isVictory != null) {
                    if (battle?.isVictory != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (battle.isVictory) SpiritualJade.copy(alpha = 0.2f) else CrimsonElixir.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = if (battle.isVictory) "KEMENANGAN! Kekuatanmu mengguncang langit." else "TERLUKA PARAH! Tingkatkan artefak di Tungku Roh.",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (battle.isVictory) JadeGlow else CrimsonElixir,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onStartStageBattle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ImperialGold,
                            contentColor = ObsidianInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_battle_button")
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tantang Babak ${profile.currentStage}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onClearBattle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepSlateInk,
                            contentColor = MutedSilverInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("retreat_battle_button")
                    ) {
                        Text("Mundur Sementara")
                    }
                }
            }
        }

        // Combat Log
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSlateInk.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, SubtleInkBorder),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Catatan Pertempuran",
                    style = MaterialTheme.typography.titleSmall,
                    color = ImperialGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val logs = battle?.logs.orEmpty()
                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tekan 'Tantang Babak' untuk memulai pertempuran otomatis melawan iblis penjaga.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilverInk
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(logs, key = { it.id }) { entry ->
                            Text(
                                text = "• ${entry.text}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    entry.isHighlight -> ImperialGold
                                    entry.isPlayerAction -> JadeGlow
                                    else -> CrimsonElixir.copy(alpha = 0.9f)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterStatusColumn(
    name: String,
    hp: Int,
    maxHp: Int,
    imageRes: Int,
    accent: androidx.compose.ui.graphics.Color,
    damagePop: String?,
    modifier: Modifier = Modifier
) {
    val hpProgress by animateFloatAsState(
        targetValue = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f),
        label = "hpProgress"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .border(2.dp, accent, CircleShape)
            )
            if (damagePop != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(
                        text = damagePop,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = XuanParchment,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { hpProgress },
            color = accent,
            trackColor = ObsidianInk,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$hp / $maxHp",
            style = MaterialTheme.typography.labelSmall,
            color = MutedSilverInk
        )
    }
}
