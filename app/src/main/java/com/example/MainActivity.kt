package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VideogameAsset
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundEffectPlayer
import com.example.data.ZooDatabase
import com.example.data.ZooRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppLanguage
import com.example.model.AnimalSpecies
import com.example.model.UiState
import com.example.model.UserProfileDto
import com.example.ui.screens.AnimalPairMatchScreen
import com.example.ui.screens.FrogPondHopScreen
import com.example.ui.screens.HippoBlitzScreen
import com.example.ui.screens.HomeAdventureScreen
import com.example.ui.screens.LearnOperationsScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.RewardsZooScreen
import com.example.ui.screens.TreasureChestDialog
import com.example.ui.theme.ZooMathTheme
import com.example.viewmodel.ActiveActivity
import com.example.viewmodel.MainTab
import com.example.viewmodel.ZooViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZooMathTheme {
                OfflineZooApp()
            }
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun OfflineZooApp() {
    val zooViewModel: ZooViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = ZooDatabase.getInstance(app)
                ZooViewModel(
                    repository = ZooRepository(db.zooDao()),
                    soundPlayer = SoundEffectPlayer()
                )
            }
        }
    )

    val profileState by zooViewModel.profileState.collectAsStateWithLifecycle()
    val levelProgressState by zooViewModel.levelProgressState.collectAsStateWithLifecycle()
    val recentSessionsState by zooViewModel.recentSessionsState.collectAsStateWithLifecycle()
    val selectedTab by zooViewModel.selectedTab.collectAsStateWithLifecycle()
    val activeActivity by zooViewModel.activeActivity.collectAsStateWithLifecycle()
    val treasureReward by zooViewModel.treasureReward.collectAsStateWithLifecycle()
    val statusMessage by zooViewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            zooViewModel.clearStatusMessage()
        }
    }

    if (profileState is UiState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Opening your Jungle Zoo...",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
        return
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfileDto()
    val levelProgress = (levelProgressState as? UiState.Success)?.data ?: emptyMap()
    val recentSessions = (recentSessionsState as? UiState.Success)?.data ?: emptyList()
    val currentLanguage = AppLanguage.fromCode(profile.languageCode)

    val navItems = listOf(
        NavTabItem(MainTab.ADVENTURE, AppStrings.navHome(currentLanguage), Icons.Rounded.Explore, Icons.Outlined.Explore),
        NavTabItem(MainTab.LEARN, AppStrings.navLearn(currentLanguage), Icons.Rounded.School, Icons.Outlined.School),
        NavTabItem(MainTab.MINI_GAMES, AppStrings.navGames(currentLanguage), Icons.Rounded.VideogameAsset, Icons.Outlined.VideogameAsset),
        NavTabItem(MainTab.REWARDS, AppStrings.navZoo(currentLanguage), Icons.Rounded.Pets, Icons.Outlined.Pets),
        NavTabItem(MainTab.PROGRESS, AppStrings.navProgress(currentLanguage), Icons.Rounded.BarChart, Icons.Outlined.BarChart)
    )

    CompositionLocalProvider(LocalAppLanguage provides currentLanguage) {

    if (activeActivity == ActiveActivity.None && selectedTab != MainTab.ADVENTURE) {
        BackHandler {
            zooViewModel.selectTab(MainTab.ADVENTURE)
        }
    }

    when (val activity = activeActivity) {
        is ActiveActivity.Quest -> {
            QuizPlayScreen(
                level = activity.level,
                activeBuddy = AnimalSpecies.fromId(profile.activeAnimalId),
                soundPlayer = zooViewModel.soundPlayer,
                onComplete = { score, correct, total, stars, acorns, maxStreak, opC, opT ->
                    zooViewModel.completeQuest(
                        level = activity.level,
                        score = score,
                        correctCount = correct,
                        totalCount = total,
                        starsEarned = stars,
                        acornsEarned = acorns,
                        maxStreakInRun = maxStreak,
                        opCorrectCounts = opC,
                        opTotalCounts = opT
                    )
                },
                onBack = { zooViewModel.closeActivity() }
            )
        }

        is ActiveActivity.HippoBlitz -> {
            HippoBlitzScreen(
                classGrade = activity.classGrade,
                soundPlayer = zooViewModel.soundPlayer,
                onComplete = { mode, op, score, correct, total, stars, acorns, maxStreak, opC, opT ->
                    zooViewModel.completeMiniGame(
                        mode = mode,
                        operation = op,
                        classGrade = activity.classGrade,
                        score = score,
                        correctCount = correct,
                        totalCount = total,
                        starsEarned = stars,
                        acornsEarned = acorns,
                        maxStreakInRun = maxStreak,
                        opCorrectCounts = opC,
                        opTotalCounts = opT
                    )
                },
                onBack = { zooViewModel.closeActivity() }
            )
        }

        is ActiveActivity.FrogHop -> {
            FrogPondHopScreen(
                classGrade = activity.classGrade,
                soundPlayer = zooViewModel.soundPlayer,
                onComplete = { mode, op, score, correct, total, stars, acorns, maxStreak, opC, opT ->
                    zooViewModel.completeMiniGame(
                        mode = mode,
                        operation = op,
                        classGrade = activity.classGrade,
                        score = score,
                        correctCount = correct,
                        totalCount = total,
                        starsEarned = stars,
                        acornsEarned = acorns,
                        maxStreakInRun = maxStreak,
                        opCorrectCounts = opC,
                        opTotalCounts = opT
                    )
                },
                onBack = { zooViewModel.closeActivity() }
            )
        }

        is ActiveActivity.PairMatch -> {
            AnimalPairMatchScreen(
                classGrade = activity.classGrade,
                soundPlayer = zooViewModel.soundPlayer,
                onComplete = { mode, op, score, correct, total, stars, acorns, maxStreak, opC, opT ->
                    zooViewModel.completeMiniGame(
                        mode = mode,
                        operation = op,
                        classGrade = activity.classGrade,
                        score = score,
                        correctCount = correct,
                        totalCount = total,
                        starsEarned = stars,
                        acornsEarned = acorns,
                        maxStreakInRun = maxStreak,
                        opCorrectCounts = opC,
                        opTotalCounts = opT
                    )
                },
                onBack = { zooViewModel.closeActivity() }
            )
        }

        ActiveActivity.None -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { zooViewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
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
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight().statusBarsPadding()
                            ) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { zooViewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_rail_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = selectedTab,
                            modifier = Modifier.fillMaxSize(),
                            label = "tabContent"
                        ) { tab ->
                            when (tab) {
                                MainTab.ADVENTURE -> HomeAdventureScreen(
                                    profile = profile,
                                    levelProgress = levelProgress,
                                    onSelectClass = { zooViewModel.selectClassGrade(it) },
                                    onStartLevel = { zooViewModel.startQuest(it) },
                                    onToggleSound = { zooViewModel.toggleSound() },
                                    onToggleLanguage = { zooViewModel.toggleLanguage() },
                                    onOpenLearn = { zooViewModel.selectTab(MainTab.LEARN) }
                                )

                                MainTab.LEARN -> LearnOperationsScreen(
                                    selectedClass = profile.selectedClass.toInt().coerceIn(1, 5),
                                    soundPlayer = zooViewModel.soundPlayer,
                                    onPracticeOperation = { zooViewModel.startQuest(it) }
                                )

                                MainTab.MINI_GAMES -> MiniGamesScreen(
                                    profile = profile,
                                    onStartHippoBlitz = { zooViewModel.startHippoBlitz(it) },
                                    onStartFrogHop = { zooViewModel.startFrogHop(it) },
                                    onStartPairMatch = { zooViewModel.startPairMatch(it) }
                                )

                                MainTab.REWARDS -> RewardsZooScreen(
                                    profile = profile,
                                    onAdoptOrSelectAnimal = { zooViewModel.adoptOrSelectAnimal(it) }
                                )

                                MainTab.PROGRESS -> ProgressDashboardScreen(
                                    profile = profile,
                                    levelProgress = levelProgress,
                                    recentSessions = recentSessions,
                                    onRenameExplorer = { zooViewModel.updateExplorerName(it) },
                                    onSelectLanguage = { zooViewModel.setLanguage(it) },
                                    onResetProgress = { zooViewModel.resetProgress() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    TreasureChestDialog(
        state = treasureReward,
        onClaim = { zooViewModel.claimTreasureChest() },
        onDismiss = { zooViewModel.dismissTreasureChest() }
    )
    }
}
