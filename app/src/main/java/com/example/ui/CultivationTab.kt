package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CultivationRealms
import com.example.ui.theme.CharcoalScroll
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
fun CultivationTab(
    cloud: GameCloudData,
    onMeditateQi: () -> Unit,
    onAdvanceRealm: () -> Unit
) {
    val profile = cloud.profile
    val currentTier = CultivationRealms.getTier(profile.realmIndex)
    val requiredQi = CultivationRealms.requiredExpForNext(profile.realmIndex, profile.realmSubStage)
    val isMax = CultivationRealms.isMaxRealm(profile.realmIndex, profile.realmSubStage)
    val qiReady = !isMax && profile.cultivationExp >= requiredQi
    val isMajorBreakthrough = profile.realmSubStage >= 10 && !isMax

    val qiProgress by animateFloatAsState(
        targetValue = if (isMax) 1f else (profile.cultivationExp.toFloat() / requiredQi.coerceAtLeast(1)).coerceIn(0f, 1f),
        label = "qiProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Current Realm Card
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepJadeSurface.copy(alpha = 0.9f)),
            border = BorderStroke(1.5.dp, ImperialGold.copy(alpha = 0.65f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "ALAM KULTIVASI SAAT INI",
                    style = MaterialTheme.typography.labelMedium,
                    color = JadeGlow
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${currentTier.nameId} • Lapisan ${profile.realmSubStage}/10",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ImperialGold
                )
                Text(
                    text = currentTier.titleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilverInk
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Energi Qi Roh",
                        style = MaterialTheme.typography.labelLarge,
                        color = XuanParchment
                    )
                    Text(
                        text = if (isMax) "PUNCAK ABADI" else "${profile.cultivationExp} / $requiredQi Qi",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (qiReady) JadeGlow else ImperialGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { qiProgress },
                    color = if (qiReady) JadeGlow else ImperialGold,
                    trackColor = ObsidianInk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onMeditateQi,
                        border = BorderStroke(1.dp, SpiritualJade.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("meditate_qi_button")
                    ) {
                        Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = JadeGlow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Meditasi Qi", color = JadeGlow, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onAdvanceRealm,
                        enabled = qiReady,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMajorBreakthrough) ImperialGold else SpiritualJade,
                            contentColor = ObsidianInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("breakthrough_button")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isMax -> "Puncak"
                                isMajorBreakthrough -> "Ujian Petir!"
                                else -> "Terobosan"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Full Combat Attributes Breakdown
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalScroll.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, SubtleInkBorder),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Atribut Kultivator",
                        style = MaterialTheme.typography.titleMedium,
                        color = ImperialGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                AttributeRow("Daya Tempur (CP)", "${cloud.stats.combatPower}")
                AttributeRow("Serangan (ATK)", "${cloud.stats.atk}")
                AttributeRow("Vitalitas (HP)", "${cloud.stats.maxHp}")
                AttributeRow("Pertahanan (DEF)", "${cloud.stats.def}")
                AttributeRow("Kecepatan (SPD)", "${cloud.stats.spd}")
                AttributeRow("Peluang Kritis", "${cloud.stats.critPercent}%")
                AttributeRow("Hisap Jiwa (Lifesteal)", "${cloud.stats.lifestealPercent}%")
            }
        }

        // Xianxia Realm Roadmap
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSlateInk.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, SubtleInkBorder),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tangga Menuju Keabadian",
                    style = MaterialTheme.typography.titleMedium,
                    color = XuanParchment
                )
                CultivationRealms.tiers.forEach { tier ->
                    val unlocked = profile.realmIndex >= tier.index
                    val isCurrent = profile.realmIndex == tier.index
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) DeepJadeSurface else ObsidianInk.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) ImperialGold else if (unlocked) SpiritualJade.copy(alpha = 0.4f) else SubtleInkBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${tier.index + 1}. ${tier.nameId}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) ImperialGold else if (unlocked) JadeGlow else MutedSilverInk
                                )
                                Text(
                                    text = "Penjaga Terobosan: ${tier.guardianName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilverInk
                                )
                            }
                            Text(
                                text = when {
                                    isCurrent -> "Aktif"
                                    unlocked -> "Terlewati"
                                    else -> "Terkunci"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) ImperialGold else if (unlocked) SpiritualJade else MutedSilverInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MutedSilverInk)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = XuanParchment,
            fontWeight = FontWeight.Bold
        )
    }
}
