package com.example.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ArtifactSpirit
import com.example.model.SpiritCatalog
import com.example.model.SpiritTemplate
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
import kotlin.math.roundToInt

@Composable
fun SpiritsTab(
    cloud: GameCloudData,
    onSummonOrUpgrade: (SpiritTemplate) -> Unit,
    onToggleDeploy: (ArtifactSpirit) -> Unit
) {
    val ownedByTemplate = cloud.spirits.associateBy { it.templateId }
    val deployedCount = cloud.spirits.count { it.deployed }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepJadeSurface.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, SpiritualJade.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Roh Artefak & Makhluk Suci",
                            style = MaterialTheme.typography.titleMedium,
                            color = ImperialGold
                        )
                        Text(
                            text = "Kerahkan hingga 2 roh untuk aura pasif & jurus aktif di arena.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = XuanParchment
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianInk
                    ) {
                        Text(
                            text = "Aktif $deployedCount/2",
                            style = MaterialTheme.typography.labelLarge,
                            color = JadeGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        items(SpiritCatalog.templates, key = { it.templateId }) { template ->
            val owned = ownedByTemplate[template.templateId]
            SpiritCard(
                template = template,
                owned = owned,
                onSummonOrUpgrade = { onSummonOrUpgrade(template) },
                onToggleDeploy = { if (owned != null) onToggleDeploy(owned) }
            )
        }
    }
}

@Composable
private fun SpiritCard(
    template: SpiritTemplate,
    owned: ArtifactSpirit?,
    onSummonOrUpgrade: () -> Unit,
    onToggleDeploy: () -> Unit
) {
    val accent = template.rarity.color
    val upgradeStoneCost = if (owned != null) (120 * owned.level * 1.25).roundToInt() else 0

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (owned?.deployed == true) CharcoalScroll else DeepSlateInk.copy(alpha = 0.92f)
        ),
        border = BorderStroke(
            width = if (owned?.deployed == true) 1.5.dp else 1.dp,
            color = if (owned != null) accent.copy(alpha = 0.75f) else SubtleInkBorder
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spirit_card_${template.templateId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = template.rarity.labelId.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (owned != null) "Lv.${owned.level}" else "Terkunci",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (owned != null) JadeGlow else MutedSilverInk
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = XuanParchment,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilverInk
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val atkPct = owned?.atkPercent ?: template.baseAtkPercent
            val hpPct = owned?.hpPercent ?: template.baseHpPercent

            Text(
                text = "Aura: +$atkPct% ATK, +$hpPct% HP • Jurus: ${template.skillName}",
                style = MaterialTheme.typography.labelLarge,
                color = ImperialGold
            )
            Text(
                text = template.skillDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = XuanParchment.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (owned == null) {
                Button(
                    onClick = onSummonOrUpgrade,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("summon_spirit_${template.templateId}")
                ) {
                    Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Panggil Roh (${template.summonJadeCost} Giok)", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleDeploy,
                        border = BorderStroke(
                            1.dp,
                            if (owned.deployed) SpiritualJade else MutedSilverInk.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("deploy_spirit_${template.templateId}")
                    ) {
                        if (owned.deployed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = JadeGlow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Aktif", color = JadeGlow, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Kerahkan", color = XuanParchment)
                        }
                    }

                    Button(
                        onClick = onSummonOrUpgrade,
                        enabled = owned.level < 100,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ImperialGold,
                            contentColor = ObsidianInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("upgrade_spirit_${template.templateId}")
                    ) {
                        Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (owned.level >= 100) "MAX" else "Latih ($upgradeStoneCost)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
