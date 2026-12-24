package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectPlayer
import com.example.data.ZooRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AnimalSpecies
import com.example.model.LevelNode
import com.example.model.LevelProgressDto
import com.example.model.MathOperation
import com.example.model.PracticeSessionDto
import com.example.model.UiState
import com.example.model.UserProfileDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    ADVENTURE,
    LEARN,
    MINI_GAMES,
    REWARDS,
    PROGRESS
}

sealed interface ActiveActivity {
    data object None : ActiveActivity
    data class Quest(val level: LevelNode) : ActiveActivity
    data class HippoBlitz(val classGrade: Int) : ActiveActivity
    data class FrogHop(val classGrade: Int) : ActiveActivity
    data class PairMatch(val classGrade: Int) : ActiveActivity
}

data class TreasureRewardState(
    val visible: Boolean = false,
    val bonusAcorns: Int = 25,
    val reasonTitle: String = "Surprise Jungle Chest!"
)

class ZooViewModel(
    private val repository: ZooRepository,
    val soundPlayer: SoundEffectPlayer
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MainTab.ADVENTURE)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeActivity = MutableStateFlow<ActiveActivity>(ActiveActivity.None)
    val activeActivity: StateFlow<ActiveActivity> = _activeActivity.asStateFlow()

    private val _treasureReward = MutableStateFlow(TreasureRewardState())
    val treasureReward: StateFlow<TreasureRewardState> = _treasureReward.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfileDto>> = repository.observeProfile()
        .onEach { dto ->
            soundPlayer.isEnabled = dto.soundEnabled
        }
        .map<UserProfileDto, UiState<UserProfileDto>> { dto ->
            UiState.Success(dto)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val levelProgressState: StateFlow<UiState<Map<String, LevelProgressDto>>> =
        repository.observeLevelProgress()
            .map<List<LevelProgressDto>, UiState<Map<String, LevelProgressDto>>> { list ->
                UiState.Success(list.associateBy { it.id })
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val recentSessionsState: StateFlow<UiState<List<PracticeSessionDto>>> =
        repository.observeRecentSessions()
            .map<List<PracticeSessionDto>, UiState<List<PracticeSessionDto>>> { list ->
                UiState.Success(list)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists()
        }
    }

    fun selectTab(tab: MainTab) {
        soundPlayer.playTap()
        _selectedTab.value = tab
    }

    fun startQuest(level: LevelNode) {
        soundPlayer.playTap()
        _activeActivity.value = ActiveActivity.Quest(level)
    }

    fun startHippoBlitz(classGrade: Int) {
        soundPlayer.playTap()
        _activeActivity.value = ActiveActivity.HippoBlitz(classGrade)
    }

    fun startFrogHop(classGrade: Int) {
        soundPlayer.playTap()
        _activeActivity.value = ActiveActivity.FrogHop(classGrade)
    }

    fun startPairMatch(classGrade: Int) {
        soundPlayer.playTap()
        _activeActivity.value = ActiveActivity.PairMatch(classGrade)
    }

    fun closeActivity() {
        soundPlayer.playTap()
        _activeActivity.value = ActiveActivity.None
    }

    fun selectClassGrade(grade: Int) {
        soundPlayer.playTap()
        viewModelScope.launch {
            repository.selectClassGrade(grade)
        }
    }

    private fun currentLanguage(): AppLanguage {
        val code = (profileState.value as? UiState.Success)?.data?.languageCode ?: "en"
        return AppLanguage.fromCode(code)
    }

    fun updateExplorerName(newName: String) {
        soundPlayer.playTap()
        val lang = currentLanguage()
        viewModelScope.launch {
            repository.updateDisplayName(newName)
            _statusMessage.value = AppStrings.msgNameUpdated(lang)
        }
    }

    fun resetProgress() {
        soundPlayer.playTap()
        val lang = currentLanguage()
        viewModelScope.launch {
            repository.resetAllProgress()
            _statusMessage.value = AppStrings.msgProgressReset(lang)
        }
    }

    fun toggleSound() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val next = !profile.soundEnabled
        soundPlayer.isEnabled = next
        if (next) soundPlayer.playTap()
        viewModelScope.launch {
            repository.toggleSound(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        soundPlayer.playTap()
        viewModelScope.launch {
            repository.setLanguage(language.code)
        }
    }

    fun toggleLanguage() {
        val next = if (currentLanguage() == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
        setLanguage(next)
    }

    fun adoptOrSelectAnimal(animal: AnimalSpecies) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val lang = AppLanguage.fromCode(profile.languageCode)
        viewModelScope.launch {
            if (animal.id in profile.unlockedAnimals) {
                soundPlayer.playHop()
                repository.selectActiveAnimal(animal.id)
                _statusMessage.value = AppStrings.msgBuddySelected(lang, animal)
            } else if (profile.acorns >= animal.unlockCost) {
                soundPlayer.playTreasure()
                if (repository.unlockAnimal(animal)) {
                    _statusMessage.value = AppStrings.msgAnimalAdopted(lang, animal)
                }
            } else {
                soundPlayer.playWrong()
                val needed = animal.unlockCost - profile.acorns
                _statusMessage.value = AppStrings.msgNeedMoreAcorns(lang, needed, animal)
            }
        }
    }

    fun completeQuest(
        level: LevelNode,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        acornsEarned: Int,
        maxStreakInRun: Int,
        opCorrectCounts: Map<MathOperation, Int>,
        opTotalCounts: Map<MathOperation, Int>
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val existingLevel = (levelProgressState.value as? UiState.Success)?.data?.get(level.levelId)
        viewModelScope.launch {
            repository.recordQuestCompletion(
                existingLevel = existingLevel,
                classGrade = level.classGrade,
                levelNumber = level.levelNumber,
                operation = level.operation,
                score = score,
                correctCount = correctCount,
                totalCount = totalCount,
                starsEarned = starsEarned,
                acornsEarned = acornsEarned,
                maxStreakInRun = maxStreakInRun,
                opCorrectCounts = opCorrectCounts,
                opTotalCounts = opTotalCounts
            )
            val totalSolvedAfter = profile.questionsSolved + totalCount
            val lang = AppLanguage.fromCode(profile.languageCode)
            if (starsEarned >= 2 && (totalSolvedAfter % 12L < totalCount || maxStreakInRun >= 5)) {
                val bonus = listOf(15, 20, 25, 35).random()
                _treasureReward.value = TreasureRewardState(
                    visible = true,
                    bonusAcorns = bonus,
                    reasonTitle = if (maxStreakInRun >= 5) {
                        AppStrings.chestStreakTitle(lang)
                    } else {
                        AppStrings.chestDefaultTitle(lang)
                    }
                )
            }
        }
    }

    fun completeMiniGame(
        mode: String,
        operation: MathOperation,
        classGrade: Int,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        acornsEarned: Int,
        maxStreakInRun: Int,
        opCorrectCounts: Map<MathOperation, Int>,
        opTotalCounts: Map<MathOperation, Int>
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val lang = AppLanguage.fromCode(profile.languageCode)
        viewModelScope.launch {
            repository.recordMiniGameCompletion(
                mode = mode,
                operation = operation,
                classGrade = classGrade,
                score = score,
                correctCount = correctCount,
                totalCount = totalCount,
                starsEarned = starsEarned,
                acornsEarned = acornsEarned,
                maxStreakInRun = maxStreakInRun,
                opCorrectCounts = opCorrectCounts,
                opTotalCounts = opTotalCounts
            )
            if (score >= 60 && (profile.chestsOpened == 0L || score > profile.miniGameBestScore)) {
                _treasureReward.value = TreasureRewardState(
                    visible = true,
                    bonusAcorns = 25,
                    reasonTitle = AppStrings.chestRecordTitle(lang)
                )
            }
        }
    }

    fun claimTreasureChest() {
        val reward = _treasureReward.value
        val lang = currentLanguage()
        _treasureReward.value = TreasureRewardState(visible = false)
        if (reward.visible) {
            soundPlayer.playTreasure()
            viewModelScope.launch {
                repository.claimMysteryChest(reward.bonusAcorns)
                _statusMessage.value = AppStrings.msgBonusAcornsClaimed(lang, reward.bonusAcorns)
            }
        }
    }

    fun dismissTreasureChest() {
        _treasureReward.value = TreasureRewardState(visible = false)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
