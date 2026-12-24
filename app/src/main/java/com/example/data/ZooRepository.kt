package com.example.data

import com.example.model.AnimalSpecies
import com.example.model.LevelProgressDto
import com.example.model.MathOperation
import com.example.model.PracticeSessionDto
import com.example.model.UserProfileDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ZooRepository(private val dao: ZooDao) {

    fun observeProfile(): Flow<UserProfileDto> =
        dao.observeProfile().map { entity ->
            (entity ?: UserProfileEntity()).toDto()
        }

    fun observeLevelProgress(): Flow<List<LevelProgressDto>> =
        dao.observeLevelProgress().map { list ->
            list.map {
                LevelProgressDto(
                    id = it.levelId,
                    classGrade = it.classGrade.toLong(),
                    levelNumber = it.levelNumber.toLong(),
                    stars = it.stars.toLong(),
                    bestScore = it.bestScore.toLong(),
                    attempts = it.attempts.toLong()
                )
            }
        }

    fun observeRecentSessions(): Flow<List<PracticeSessionDto>> =
        dao.observeRecentSessions().map { list ->
            list.map {
                PracticeSessionDto(
                    id = it.id.toString(),
                    mode = it.mode,
                    operation = it.operation,
                    classGrade = it.classGrade.toLong(),
                    score = it.score.toLong(),
                    correctCount = it.correctCount.toLong(),
                    totalCount = it.totalCount.toLong(),
                    starsEarned = it.starsEarned.toLong(),
                    acornsEarned = it.acornsEarned.toLong()
                )
            }
        }

    suspend fun ensureProfileExists() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(UserProfileEntity())
        }
    }

    suspend fun updateDisplayName(name: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val safeName = name.trim().take(40).ifEmpty { "Little Explorer" }
        dao.upsertProfile(current.copy(displayName = safeName))
    }

    suspend fun selectClassGrade(grade: Int) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(selectedClass = grade.coerceIn(1, 5)))
    }

    suspend fun toggleSound(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(soundEnabled = enabled))
    }

    suspend fun setLanguage(languageCode: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val safeCode = if (languageCode.equals("hi", ignoreCase = true)) "hi" else "en"
        dao.upsertProfile(current.copy(languageCode = safeCode))
    }

    suspend fun selectActiveAnimal(animalId: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(activeAnimalId = animalId))
    }

    suspend fun unlockAnimal(animal: AnimalSpecies): Boolean {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val unlocked = current.unlockedAnimalsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
        if (animal.id in unlocked) {
            dao.upsertProfile(current.copy(activeAnimalId = animal.id))
            return true
        }
        if (current.acorns < animal.unlockCost) return false
        unlocked.add(animal.id)
        val badges = computeBadges(
            current = current,
            newTotalStars = current.totalStars,
            newBestStreak = current.bestStreak,
            newQuestionsCorrect = current.questionsCorrect,
            newChestsOpened = current.chestsOpened,
            unlockedAnimals = unlocked
        )
        dao.upsertProfile(
            current.copy(
                acorns = (current.acorns - animal.unlockCost).coerceAtLeast(0),
                unlockedAnimalsCsv = unlocked.distinct().joinToString(","),
                activeAnimalId = animal.id,
                unlockedBadgesCsv = badges.joinToString(",")
            )
        )
        return true
    }

    suspend fun claimMysteryChest(bonusAcorns: Int) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val nextChests = current.chestsOpened + 1
        val unlocked = current.unlockedAnimalsCsv.split(",").filter { it.isNotBlank() }
        val badges = computeBadges(
            current = current,
            newTotalStars = current.totalStars,
            newBestStreak = current.bestStreak,
            newQuestionsCorrect = current.questionsCorrect,
            newChestsOpened = nextChests,
            unlockedAnimals = unlocked
        )
        dao.upsertProfile(
            current.copy(
                acorns = current.acorns + bonusAcorns.coerceIn(5, 200),
                chestsOpened = nextChests,
                unlockedBadgesCsv = badges.joinToString(",")
            )
        )
    }

    suspend fun recordQuestCompletion(
        existingLevel: LevelProgressDto?,
        classGrade: Int,
        levelNumber: Int,
        operation: MathOperation,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        acornsEarned: Int,
        maxStreakInRun: Int,
        opCorrectCounts: Map<MathOperation, Int>,
        opTotalCounts: Map<MathOperation, Int>
    ) {
        val levelId = "c${classGrade.coerceIn(1, 5)}_l${levelNumber.coerceIn(1, 5)}"
        val prevStars = existingLevel?.stars?.toInt() ?: 0
        val newBestStars = maxOf(prevStars, starsEarned.coerceIn(0, 3))
        val starDelta = (newBestStars - prevStars).coerceAtLeast(0)

        dao.upsertLevelProgress(
            LevelProgressEntity(
                levelId = levelId,
                classGrade = classGrade.coerceIn(1, 5),
                levelNumber = levelNumber.coerceIn(1, 5),
                stars = newBestStars,
                bestScore = maxOf(existingLevel?.bestScore?.toInt() ?: 0, score),
                attempts = (existingLevel?.attempts?.toInt() ?: 0) + 1
            )
        )

        updateProfileAndInsertSession(
            mode = "quest",
            operation = operation,
            classGrade = classGrade,
            score = score,
            correctCount = correctCount,
            totalCount = totalCount,
            starsDelta = starDelta,
            starsEarnedForSession = starsEarned,
            acornsEarned = acornsEarned,
            maxStreakInRun = maxStreakInRun,
            opCorrectCounts = opCorrectCounts,
            opTotalCounts = opTotalCounts
        )
    }

    suspend fun recordMiniGameCompletion(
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
        updateProfileAndInsertSession(
            mode = mode,
            operation = operation,
            classGrade = classGrade,
            score = score,
            correctCount = correctCount,
            totalCount = totalCount,
            starsDelta = starsEarned.coerceIn(0, 3),
            starsEarnedForSession = starsEarned,
            acornsEarned = acornsEarned,
            maxStreakInRun = maxStreakInRun,
            opCorrectCounts = opCorrectCounts,
            opTotalCounts = opTotalCounts
        )
    }

    suspend fun resetAllProgress() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.clearLevelProgress()
        dao.clearSessions()
        dao.upsertProfile(
            UserProfileEntity(
                displayName = current.displayName,
                soundEnabled = current.soundEnabled,
                languageCode = current.languageCode
            )
        )
    }

    private suspend fun updateProfileAndInsertSession(
        mode: String,
        operation: MathOperation,
        classGrade: Int,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        starsDelta: Int,
        starsEarnedForSession: Int,
        acornsEarned: Int,
        maxStreakInRun: Int,
        opCorrectCounts: Map<MathOperation, Int>,
        opTotalCounts: Map<MathOperation, Int>
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val safeTotal = totalCount.coerceAtLeast(1)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)

        val addTotal = opTotalCounts[MathOperation.ADDITION] ?: 0
        val addCorrect = (opCorrectCounts[MathOperation.ADDITION] ?: 0).coerceAtMost(addTotal)
        val subTotal = opTotalCounts[MathOperation.SUBTRACTION] ?: 0
        val subCorrect = (opCorrectCounts[MathOperation.SUBTRACTION] ?: 0).coerceAtMost(subTotal)
        val mulTotal = opTotalCounts[MathOperation.MULTIPLICATION] ?: 0
        val mulCorrect = (opCorrectCounts[MathOperation.MULTIPLICATION] ?: 0).coerceAtMost(mulTotal)
        val divTotal = opTotalCounts[MathOperation.DIVISION] ?: 0
        val divCorrect = (opCorrectCounts[MathOperation.DIVISION] ?: 0).coerceAtMost(divTotal)

        val nextTotalStars = current.totalStars + starsDelta
        val nextAcorns = current.acorns + acornsEarned.coerceAtLeast(0)
        val nextStreak = if (safeCorrect == safeTotal) current.currentStreak + safeCorrect else maxStreakInRun
        val nextBestStreak = maxOf(current.bestStreak, maxStreakInRun, nextStreak)
        val nextSolved = current.questionsSolved + safeTotal
        val nextCorrect = current.questionsCorrect + safeCorrect
        val nextMiniBest = if (mode != "quest" && mode != "lesson") {
            maxOf(current.miniGameBestScore, score)
        } else {
            current.miniGameBestScore
        }

        val unlockedAnimals = current.unlockedAnimalsCsv.split(",").filter { it.isNotBlank() }
        val nextBadges = computeBadges(
            current = current,
            newTotalStars = nextTotalStars,
            newBestStreak = nextBestStreak,
            newQuestionsCorrect = nextCorrect,
            newChestsOpened = current.chestsOpened,
            unlockedAnimals = unlockedAnimals
        )

        dao.upsertProfile(
            current.copy(
                totalStars = nextTotalStars,
                acorns = nextAcorns,
                currentStreak = nextStreak,
                bestStreak = nextBestStreak,
                questionsSolved = nextSolved,
                questionsCorrect = nextCorrect,
                additionCorrect = current.additionCorrect + addCorrect,
                additionTotal = current.additionTotal + addTotal,
                subtractionCorrect = current.subtractionCorrect + subCorrect,
                subtractionTotal = current.subtractionTotal + subTotal,
                multiplicationCorrect = current.multiplicationCorrect + mulCorrect,
                multiplicationTotal = current.multiplicationTotal + mulTotal,
                divisionCorrect = current.divisionCorrect + divCorrect,
                divisionTotal = current.divisionTotal + divTotal,
                unlockedBadgesCsv = nextBadges.joinToString(","),
                miniGameBestScore = nextMiniBest
            )
        )

        dao.insertSession(
            PracticeSessionEntity(
                mode = mode,
                operation = operation.name,
                classGrade = classGrade.coerceIn(1, 5),
                score = score.coerceAtLeast(0),
                correctCount = safeCorrect,
                totalCount = safeTotal,
                starsEarned = starsEarnedForSession.coerceIn(0, 3),
                acornsEarned = acornsEarned.coerceAtLeast(0)
            )
        )
    }

    private fun computeBadges(
        current: UserProfileEntity,
        newTotalStars: Int,
        newBestStreak: Int,
        newQuestionsCorrect: Int,
        newChestsOpened: Int,
        unlockedAnimals: List<String>
    ): List<String> {
        val badges = current.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (newTotalStars >= 1) badges.add("first_star")
        if (newBestStreak >= 5) badges.add("streak_5")
        if (newBestStreak >= 10) badges.add("streak_10")
        if (newTotalStars >= 10) badges.add("class_1_hero")
        if (newTotalStars >= 25) badges.add("class_3_explorer")
        if (newQuestionsCorrect >= 50) badges.add("class_5_wizard")
        if (newChestsOpened >= 1) badges.add("chest_hunter")
        if (unlockedAnimals.size >= 4) badges.add("zoo_keeper")
        return badges.toList()
    }

    private fun UserProfileEntity.toDto(): UserProfileDto = UserProfileDto(
        userId = "local_explorer",
        displayName = displayName,
        selectedClass = selectedClass.toLong(),
        activeAnimalId = activeAnimalId,
        totalStars = totalStars.toLong(),
        acorns = acorns.toLong(),
        currentStreak = currentStreak.toLong(),
        bestStreak = bestStreak.toLong(),
        questionsSolved = questionsSolved.toLong(),
        questionsCorrect = questionsCorrect.toLong(),
        additionCorrect = additionCorrect.toLong(),
        additionTotal = additionTotal.toLong(),
        subtractionCorrect = subtractionCorrect.toLong(),
        subtractionTotal = subtractionTotal.toLong(),
        multiplicationCorrect = multiplicationCorrect.toLong(),
        multiplicationTotal = multiplicationTotal.toLong(),
        divisionCorrect = divisionCorrect.toLong(),
        divisionTotal = divisionTotal.toLong(),
        unlockedAnimals = unlockedAnimalsCsv.split(",").filter { it.isNotBlank() }.ifEmpty { listOf("lion", "bunny") },
        unlockedBadges = unlockedBadgesCsv.split(",").filter { it.isNotBlank() },
        miniGameBestScore = miniGameBestScore.toLong(),
        chestsOpened = chestsOpened.toLong(),
        soundEnabled = soundEnabled,
        languageCode = languageCode
    )
}
