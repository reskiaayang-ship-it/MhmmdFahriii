package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EquipmentItem
import com.example.model.EquipmentSlot
import com.example.model.ForgeAndCombatEngine
import com.example.ui.theme.CharcoalScroll
import com.example.ui.theme.CrimsonElixir
import com.example.ui.theme.DeepJadeSurface
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.JadeGlow
import com.example.ui.theme.MutedSilverInk
import com.example.ui.theme.SpiritualJade
import com.example.ui.theme.SubtleInkBorder
import com.example.ui.theme.XuanParchment

@Composable
fun ForgeTab(
    cloud: GameCloudData,
    action: GameActionState,
    onForgeOnce: () -> Unit,
    onToggleAutoForge: () -> Unit,
    onToggleAutoEquipFilter: (Boolean) -> Unit,
    onEquipPending: () -> Unit,
    onSalvagePending: () -> Unit,
    onUpgradeFurnace: () -> Unit,
    onReplenishEssence: () -> Unit
) {
    val profile = cloud.profile
    val furnaceScale by animateFloatAsState(
        targetValue = if (action.isFurnaceAnimating) 1.09f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "furnacePulse"
    )
    val upgradeCost = ForgeAndCombatEngine.furnaceUpgradeCost(profile.furnaceLevel)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 6-Slot Cultivator Equipment Layout around Avatar
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalScroll.copy(alpha = 0.88f)),
            border = BorderStroke(1.dp, SubtleInkBorder),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Perlengkapan Kultivator",
                        style = MaterialTheme.typography.titleMedium,
                        color = ImperialGold
                    )
                    Text(
                        text = "Total Tempa: ${profile.totalForged}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSilverInk
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipmentSlotCard(
                            slot = EquipmentSlot.WEAPON,
                            item = cloud.equipmentBySlot[EquipmentSlot.WEAPON]
                        )
                        EquipmentSlotCard(
                            slot = EquipmentSlot.ROBE,
                            item = cloud.equipmentBySlot[EquipmentSlot.ROBE]
                        )
                        EquipmentSlotCard(
                            slot = EquipmentSlot.CROWN,
                            item = cloud.equipmentBySlot[EquipmentSlot.CROWN]
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(104.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(2.dp, ImperialGold.copy(alpha = 0.75f), CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_cultivator_avatar),
                                contentDescription = "Karakter Kultivator",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        StatPill(icon = Icons.Rounded.Bolt, label = "ATK ${cloud.stats.atk}", color = ImperialGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        StatPill(icon = Icons.Rounded.Shield, label = "HP ${cloud.stats.maxHp}", color = SpiritualJade)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipmentSlotCard(
                            slot = EquipmentSlot.TALISMAN,
                            item = cloud.equipmentBySlot[EquipmentSlot.TALISMAN]
                        )
                        EquipmentSlotCard(
                            slot = EquipmentSlot.BOOTS,
                            item = cloud.equipmentBySlot[EquipmentSlot.BOOTS]
                        )
                        EquipmentSlotCard(
                            slot = EquipmentSlot.RING,
                            item = cloud.equipmentBySlot[EquipmentSlot.RING]
                        )
                    }
                }
            }
        }

        // Pending Forged Item Comparison Card
        AnimatedVisibility(
            visible = action.pendingForgedItem != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f)
        ) {
            val pending = action.pendingForgedItem
            if (pending != null) {
                val equipped = cloud.equipmentBySlot[pending.slotEnum]
                PendingGearComparisonCard(
                    pending = pending,
                    equipped = equipped,
                    onEquip = onEquipPending,
                    onSalvage = onSalvagePending
                )
            }
        }

        // Spirit Furnace Centerpiece
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSlateInk.copy(alpha = 0.94f)),
            border = BorderStroke(1.5.dp, ImperialGold.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tungku Roh Lv.${profile.furnaceLevel}",
                            style = MaterialTheme.typography.titleLarge,
                            color = XuanParchment
                        )
                        Text(
                            text = "Esensi Tempa: ${profile.forgingEssence} peti siap tempa",
                            style = MaterialTheme.typography.bodyMedium,
                            color = JadeGlow
                        )
                    }
                    OutlinedButton(
                        onClick = onUpgradeFurnace,
                        enabled = profile.furnaceLevel < 50,
                        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("upgrade_furnace_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upgrade,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = ImperialGold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (profile.furnaceLevel >= 50) "MAX" else "$upgradeCost Roh",
                            color = ImperialGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(176.dp)
                        .scale(furnaceScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    SpiritualJade.copy(alpha = 0.25f),
                                    ImperialGold.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(2.dp, SpiritualJade.copy(alpha = 0.55f), CircleShape)
                        .clickable(
                            enabled = action.pendingForgedItem == null,
                            onClick = onForgeOnce
                        )
                        .testTag("spirit_furnace_tap")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_spirit_furnace),
                        contentDescription = "Tungku Roh Abadi, ketuk untuk menempa",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onForgeOnce,
                        enabled = action.pendingForgedItem == null && profile.forgingEssence > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ImperialGold,
                            contentColor = DeepSlateInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("forge_once_button")
                    ) {
                        Icon(Icons.Rounded.Hardware, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tempa (1)", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onToggleAutoForge,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (action.autoForgeRunning) CrimsonElixir else SpiritualJade,
                            contentColor = DeepSlateInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("auto_forge_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (action.autoForgeRunning) "Hentikan" else "Auto-Tempa",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Otomatis pasang jika CP lebih tinggi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilverInk
                    )
                    Switch(
                        checked = action.autoEquipBetterOnly,
                        onCheckedChange = onToggleAutoEquipFilter,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepSlateInk,
                            checkedTrackColor = SpiritualJade
                        ),
                        modifier = Modifier.testTag("auto_equip_switch")
                    )
                }

                if (profile.forgingEssence < 5) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onReplenishEssence,
                        border = BorderStroke(1.dp, SpiritualJade.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("replenish_essence_button")
                    ) {
                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = JadeGlow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tukar 10 Giok Abadi -> +25 Esensi Tempa", color = JadeGlow)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun EquipmentSlotCard(
    slot: EquipmentSlot,
    item: EquipmentItem?
) {
    val borderColor = item?.rarityEnum?.color?.copy(alpha = 0.7f) ?: SubtleInkBorder
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DeepSlateInk.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slot_card_${slot.docId}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = slot.labelId,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilverInk
                )
                if (item != null) {
                    Text(
                        text = "Lv.${item.level}",
                        style = MaterialTheme.typography.labelSmall,
                        color = item.rarityEnum.color,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = item?.name ?: "Kosong",
                style = MaterialTheme.typography.labelMedium,
                color = item?.rarityEnum?.color ?: MutedSilverInk.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (item != null) "CP ${item.powerScore}" else slot.subtitleId,
                style = MaterialTheme.typography.labelSmall,
                color = XuanParchment.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PendingGearComparisonCard(
    pending: EquipmentItem,
    equipped: EquipmentItem?,
    onEquip: () -> Unit,
    onSalvage: () -> Unit
) {
    val cpDiff = pending.powerScore - (equipped?.powerScore ?: 0)
    val atkDiff = pending.atkBonus - (equipped?.atkBonus ?: 0)
    val hpDiff = pending.hpBonus - (equipped?.hpBonus ?: 0)
    val defDiff = pending.defBonus - (equipped?.defBonus ?: 0)

    Card(
        colors = CardDefaults.cardColors(containerColor = DeepJadeSurface.copy(alpha = 0.94f)),
        border = BorderStroke(1.5.dp, pending.rarityEnum.color),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pending_gear_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "[${pending.rarityEnum.labelId}] ${pending.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = pending.rarityEnum.color,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${pending.slotEnum.labelId} • Lv.${pending.level} • CP ${pending.powerScore}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = XuanParchment
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (cpDiff >= 0) SpiritualJade.copy(alpha = 0.22f) else CrimsonElixir.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = if (cpDiff >= 0) "+$cpDiff CP" else "$cpDiff CP",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (cpDiff >= 0) JadeGlow else CrimsonElixir,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatDeltaChip("ATK ${pending.atkBonus}", atkDiff, Modifier.weight(1f))
                StatDeltaChip("HP ${pending.hpBonus}", hpDiff, Modifier.weight(1f))
                StatDeltaChip("DEF ${pending.defBonus}", defDiff, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSalvage,
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("salvage_gear_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lebur (+${pending.rarityEnum.salvageStones})", color = ImperialGold)
                }

                Button(
                    onClick = onEquip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpiritualJade,
                        contentColor = DeepSlateInk
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("equip_gear_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pasang", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatDeltaChip(
    label: String,
    diff: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = DeepSlateInk.copy(alpha = 0.8f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = XuanParchment)
            Text(
                text = when {
                    diff > 0 -> "▲ +$diff"
                    diff < 0 -> "▼ $diff"
                    else -> "• 0"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    diff > 0 -> JadeGlow
                    diff < 0 -> CrimsonElixir
                    else -> MutedSilverInk
                }
            )
        }
    }
}

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = DeepSlateInk.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = XuanParchment)
        }
    }
}
