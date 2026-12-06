package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Hardware
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.SportsKabaddi
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.GameRepository
import com.example.data.signOut
import com.example.model.CultivationRealms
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
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

enum class GameTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FORGE("Tungku", Icons.Rounded.Hardware, Icons.Outlined.Hardware),
    ARENA("Arena", Icons.Rounded.SportsKabaddi, Icons.Outlined.SportsKabaddi),
    CULTIVATION("Kultivasi", Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
    SPIRITS("Roh", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
}

@Composable
fun GameMainScreen(
    currentUserId: String,
    displayName: String
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val viewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val databaseId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    repository = GameRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val cloudUiState by viewModel.cloudState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(GameTab.FORGE) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Return to primary Forge tab on Back press from secondary tabs
    BackHandler(enabled = selectedTab != GameTab.FORGE) {
        selectedTab = GameTab.FORGE
    }

    LaunchedEffect(actionState.statusBanner) {
        if (actionState.statusBanner != null) {
            delay(3600L)
            viewModel.dismissBanner()
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = CharcoalScroll,
            title = { Text("Keluar dari Jalur Keabadian?", color = ImperialGold) },
            text = {
                Text(
                    "Progres Anda sudah tersimpan aman di Cloud. Anda dapat masuk kembali kapan saja dengan akun Google yang sama.",
                    color = XuanParchment
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        viewModel.stopAutoForge()
                        signOut(credentialManager, scope)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonElixir,
                        contentColor = XuanParchment
                    ),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Batal", color = MutedSilverInk)
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianInk)
    ) {
        val isExpanded = maxWidth >= 640.dp

        Image(
            painter = painterResource(id = R.drawable.img_xianxia_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.24f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianInk.copy(alpha = 0.84f),
                            ObsidianInk.copy(alpha = 0.65f),
                            ObsidianInk.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        when (val state = cloudUiState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ImperialGold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Membuka Gerbang Kultivasi...",
                            style = MaterialTheme.typography.titleMedium,
                            color = ImperialGold
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = CharcoalScroll,
                        border = BorderStroke(1.dp, CrimsonElixir)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Gangguan Formasi Spirit",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrimsonElixir
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = XuanParchment
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(onClick = { showSignOutDialog = true }) {
                                Text("Keluar Akun")
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val cloud = state.data
                Scaffold(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentWindowInsets = WindowInsets.navigationBars,
                    topBar = {
                        CultivatorTopHud(
                            cloud = cloud,
                            onSignOutClick = { showSignOutDialog = true }
                        )
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(
                                containerColor = DeepSlateInk.copy(alpha = 0.96f),
                                tonalElevation = 4.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                GameTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { selectedTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianInk,
                                            selectedTextColor = ImperialGold,
                                            indicatorColor = ImperialGold,
                                            unselectedIconColor = MutedSilverInk,
                                            unselectedTextColor = MutedSilverInk
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isExpanded) {
                            NavigationRail(
                                containerColor = DeepSlateInk.copy(alpha = 0.94f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                GameTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { selectedTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ObsidianInk,
                                            selectedTextColor = ImperialGold,
                                            indicatorColor = ImperialGold,
                                            unselectedIconColor = MutedSilverInk,
                                            unselectedTextColor = MutedSilverInk
                                        )
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 680.dp)
                            ) {
                                when (selectedTab) {
                                    GameTab.FORGE -> ForgeTab(
                                        cloud = cloud,
                                        action = actionState,
                                        onForgeOnce = viewModel::forgeOnce,
                                        onToggleAutoForge = viewModel::toggleAutoForge,
                                        onToggleAutoEquipFilter = viewModel::setAutoEquipBetterOnly,
                                        onEquipPending = viewModel::equipPendingItem,
                                        onSalvagePending = viewModel::salvagePendingItem,
                                        onUpgradeFurnace = viewModel::upgradeFurnace,
                                        onReplenishEssence = viewModel::replenishEssenceWithJades
                                    )

                                    GameTab.ARENA -> BattleTab(
                                        cloud = cloud,
                                        action = actionState,
                                        onStartStageBattle = { viewModel.startBattle(isTribulation = false) },
                                        onClaimIdle = viewModel::claimIdleRewards,
                                        onClearBattle = viewModel::clearBattle
                                    )

                                    GameTab.CULTIVATION -> CultivationTab(
                                        cloud = cloud,
                                        onMeditateQi = viewModel::meditateForQi,
                                        onAdvanceRealm = {
                                            val isMajor = cloud.profile.realmSubStage >= 10
                                            viewModel.advanceSubStageOrChallengeTribulation()
                                            if (isMajor) {
                                                selectedTab = GameTab.ARENA
                                            }
                                        }
                                    )

                                    GameTab.SPIRITS -> SpiritsTab(
                                        cloud = cloud,
                                        onSummonOrUpgrade = viewModel::summonOrUpgradeSpirit,
                                        onToggleDeploy = viewModel::toggleSpiritDeploy
                                    )
                                }

                                // Floating Status Banner
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = actionState.statusBanner != null,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = DeepJadeSurface.copy(alpha = 0.96f),
                                        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f)),
                                        shadowElevation = 6.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = actionState.statusBanner ?: "",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = XuanParchment,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = viewModel::dismissBanner,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "Tutup notifikasi",
                                                    tint = MutedSilverInk,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CultivatorTopHud(
    cloud: GameCloudData,
    onSignOutClick: () -> Unit
) {
    val profile = cloud.profile
    val realmTier = CultivationRealms.getTier(profile.realmIndex)

    Surface(
        color = DeepSlateInk.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, SubtleInkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cultivator_avatar),
                        contentDescription = "Avatar Kultivator",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ImperialGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = profile.cultivatorName,
                            style = MaterialTheme.typography.titleSmall,
                            color = XuanParchment,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${realmTier.nameId} Lv.${profile.realmSubStage} • CP ${cloud.stats.combatPower}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ImperialGold
                        )
                    }
                }

                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("sign_out_icon_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Keluar akun",
                        tint = MutedSilverInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CurrencyBadge(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Esensi ${profile.forgingEssence}",
                    color = ImperialGold,
                    modifier = Modifier.weight(1f)
                )
                CurrencyBadge(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "Roh ${profile.spiritStones}",
                    color = JadeGlow,
                    modifier = Modifier.weight(1f)
                )
                CurrencyBadge(
                    icon = Icons.Rounded.Diamond,
                    label = "Giok ${profile.immortalJades}",
                    color = SpiritualJade,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CurrencyBadge(
    icon: ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianInk.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = XuanParchment,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
