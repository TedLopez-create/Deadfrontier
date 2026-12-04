package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NotificationHelper
import com.example.data.UiState
import com.example.ui.AuthScreen
import com.example.ui.ChatAlertsScreen
import com.example.ui.GuidesScreen
import com.example.ui.MapBossMapScreen
import com.example.ui.MarketCompareScreen
import com.example.ui.ProfileAchievementsScreen
import com.example.ui.TacticalBadge
import com.example.ui.performSignOut
import com.example.ui.theme.DfTacticalTheme
import com.example.viewmodel.DfViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val Destinations = listOf(
    NavDestination("Guía", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_guides"),
    NavDestination("Mercado", Icons.Filled.CompareArrows, Icons.Outlined.CompareArrows, "nav_market"),
    NavDestination("BossMap", Icons.Filled.Map, Icons.Outlined.Map, "nav_bossmap"),
    NavDestination("Comunidad", Icons.Filled.Forum, Icons.Outlined.Forum, "nav_community"),
    NavDestination("Perfil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val appCtx = applicationContext
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    NotificationHelper.ensureChannel(appCtx)
                }
            }
            DfTacticalTheme(darkTheme = true) {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedShell(
                currentUserId = uid,
                userEmail = user.email,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: DfViewModel = viewModel(
        key = currentUserId,
        factory = DfViewModel.factory(currentUserId, context)
    )

    val userProfileState by vm.userProfileState.collectAsStateWithLifecycle()
    val achievementsState by vm.achievementsState.collectAsStateWithLifecycle()
    val missionProgressState by vm.missionProgressState.collectAsStateWithLifecycle()
    val chatMessagesState by vm.chatMessagesState.collectAsStateWithLifecycle()
    val marketReportsState by vm.marketReportsState.collectAsStateWithLifecycle()
    val alertsState by vm.alertsState.collectAsStateWithLifecycle()
    val bossSpawnsState by vm.bossSpawnsState.collectAsStateWithLifecycle()
    val communityCharsState by vm.communityCharactersState.collectAsStateWithLifecycle()
    val selectedChannel by vm.selectedChatChannel.collectAsStateWithLifecycle()
    val hourlyCycle by vm.hourlyCycle.collectAsStateWithLifecycle()
    val comparedWeaponIds by vm.comparedWeaponIds.collectAsStateWithLifecycle()
    val characterSearch by vm.characterSearch.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Return to primary tab (Guía) on system back press from secondary tabs
    if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    val activeBossCount = (bossSpawnsState as? UiState.Success)?.data?.size ?: 0
    val userProfile = (userProfileState as? UiState.Success)?.data

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                0 -> "DF TACTICAL"
                                1 -> "MERCADO Y DAÑO"
                                2 -> "BOSSMAP HORARIO"
                                3 -> "COMUNIDAD EN VIVO"
                                else -> "PERFIL Y LOGROS"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        TacticalBadge(
                            text = String.format("%02d:%02d", hourlyCycle.minutesRemaining, hourlyCycle.secondsRemaining),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        Destinations.forEachIndexed { idx, dest ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == idx) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(dest.tag)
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
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Destinations.forEachIndexed { idx, dest ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == idx) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        when (selectedTab) {
                            0 -> GuidesScreen(
                                missionProgressState = missionProgressState,
                                hourlyCycleLabel = hourlyCycle.displayHourUtc,
                                activeBossCount = activeBossCount,
                                onToggleMissionStep = vm::toggleMissionStep,
                                onCompareWeapon = { weaponId ->
                                    vm.toggleWeaponComparison(weaponId)
                                    selectedTab = 1
                                },
                                onJumpToBossMap = { selectedTab = 2 }
                            )
                            1 -> MarketCompareScreen(
                                currentUserId = currentUserId,
                                comparedWeaponIds = comparedWeaponIds,
                                marketReportsState = marketReportsState,
                                onToggleWeaponComparison = vm::toggleWeaponComparison,
                                onSubmitMarketReport = vm::submitMarketReport,
                                onDeleteMarketReport = vm::deleteMarketReport
                            )
                            2 -> MapBossMapScreen(
                                currentUserId = currentUserId,
                                hourlyCycle = hourlyCycle,
                                bossSpawnsState = bossSpawnsState,
                                onReportBossSpawn = vm::reportBossSpawn,
                                onMarkBossCleared = vm::markBossCleared
                            )
                            3 -> ChatAlertsScreen(
                                currentUserId = currentUserId,
                                selectedChannel = selectedChannel,
                                chatMessagesState = chatMessagesState,
                                alertsState = alertsState,
                                userProfile = userProfile,
                                onSelectChannel = vm::selectChatChannel,
                                onSendMessage = vm::sendChatMessage,
                                onDeleteMessage = vm::deleteChatMessage,
                                onPublishAlert = vm::publishAlert,
                                onDismissAlert = vm::dismissAlert,
                                onUpdateAlertPrefs = { oa, boss, mkt, ev ->
                                    vm.updateAlertSettings(
                                        notifyOutpost = oa,
                                        notifyBoss = boss,
                                        notifyMarket = mkt,
                                        notifyEvents = ev
                                    )
                                },
                                onSendTestNotification = vm::sendTestNotification
                            )
                            else -> ProfileAchievementsScreen(
                                currentUserId = currentUserId,
                                userEmail = userEmail,
                                userProfile = userProfile,
                                achievementsState = achievementsState,
                                communityCharactersState = communityCharsState,
                                characterSearch = characterSearch,
                                onSearchCharacter = vm::searchCharacterByName,
                                onSaveMyCharacter = vm::saveMyCharacterCard,
                                onClaimManualAchievement = vm::claimManualAchievement,
                                onSignOut = {
                                    performSignOut(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
