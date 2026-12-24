package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectPlayer
import com.example.curriculum.MathCurriculumEngine
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppLanguage
import com.example.model.AnimalSpecies
import com.example.model.LevelNode
import com.example.model.MathOperation
import com.example.ui.components.AnimalAvatar
import com.example.ui.components.ChunkyMcqButton
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.StarRow
import com.example.ui.theme.ZooColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizPlayScreen(
    level: LevelNode,
    activeBuddy: AnimalSpecies,
    soundPlayer: SoundEffectPlayer,
    onComplete: (
        score: Int,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        acornsEarned: Int,
        maxStreakInRun: Int,
        opCorrectCounts: Map<MathOperation, Int>,
        opTotalCounts: Map<MathOperation, Int>
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = LocalAppLanguage.current

    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(level.levelId, roundKey) {
        MathCurriculumEngine.generateQuestions(
            classGrade = level.classGrade,
            operation = level.operation,
            count = 6,
            allowPuzzles = true
        )
    }

    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var selectedOption by remember(roundKey) { mutableStateOf<Int?>(null) }
    var isAnswerLocked by remember(roundKey) { mutableStateOf(false) }
    var showHint by remember(roundKey) { mutableStateOf(false) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var maxStreak by remember(roundKey) { mutableIntStateOf(0) }
    var confettiKey by remember(roundKey) { mutableIntStateOf(0) }
    var isFinished by remember(roundKey) { mutableStateOf(false) }

    val opCorrect = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }
    val opTotal = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }

    val currentQuestion = questions.getOrNull(currentIndex)

    LaunchedEffect(isAnswerLocked, currentIndex, roundKey) {
        if (isAnswerLocked && currentQuestion != null) {
            val wasCorrect = selectedOption == currentQuestion.correctAnswer
            delay(if (wasCorrect) 850L else 1250L)
            if (currentIndex + 1 < questions.size) {
                currentIndex++
                selectedOption = null
                isAnswerLocked = false
                showHint = false
            } else {
                isFinished = true
                soundPlayer.playLevelWin()
                val ratio = correctCount.toFloat() / questions.size.coerceAtLeast(1)
                val stars = when {
                    ratio >= 0.84f -> 3
                    ratio >= 0.5f -> 2
                    correctCount >= 1 -> 1
                    else -> 0
                }
                val acorns = (correctCount * 4) + (stars * 5) + (if (maxStreak >= 4) 6 else 0)
                onComplete(
                    score,
                    correctCount,
                    questions.size,
                    stars,
                    acorns,
                    maxStreak,
                    opCorrect.toMap(),
                    opTotal.toMap()
                )
            }
        }
    }

    val mcqColors = listOf(
        ZooColors.SkyBlue to Color(0xFF0284C7),
        ZooColors.AdditionGreen to ZooColors.AdditionGreenShadow,
        Color(0xFFF59E0B) to Color(0xFFD97706),
        ZooColors.DivisionPurple to ZooColors.DivisionPurpleShadow
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        if (isFinished) {
            val ratio = correctCount.toFloat() / questions.size.coerceAtLeast(1)
            val stars = when {
                ratio >= 0.84f -> 3
                ratio >= 0.5f -> 2
                correctCount >= 1 -> 1
                else -> 0
            }
            val acorns = (correctCount * 4) + (stars * 5) + (if (maxStreak >= 4) 6 else 0)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimalAvatar(species = level.animal, size = 112.dp, isCelebrating = true)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = AppStrings.quizFinishTitle(lang, stars >= 2),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                StarRow(earnedStars = stars, starSize = 44.dp)
                Spacer(Modifier.height(18.dp))

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryStatRow(AppStrings.questionsRight(lang), "$correctCount / ${questions.size}")
                        SummaryStatRow(AppStrings.scoreEarned(lang), AppStrings.ptsShort(lang, score))
                        SummaryStatRow(AppStrings.bestStreak(lang), AppStrings.inARow(lang, maxStreak))
                        SummaryStatRow(AppStrings.acornsEarnedLabel(lang), AppStrings.acornsPlus(lang, acorns))
                    }
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { roundKey++ },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = level.operation.color),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(AppStrings.playAgain(lang), style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("back_to_map_button")
                ) {
                    Text(AppStrings.backToHome(lang), style = MaterialTheme.typography.titleMedium)
                }
            }
        } else if (currentQuestion != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .widthIn(max = 580.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header + Progress
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = AppStrings.backContentDesc(lang)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${AppStrings.classTitle(lang, level.classGrade)} • ${AppStrings.opLabel(lang, level.operation)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = AppStrings.questionOf(lang, currentIndex + 1, questions.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (streak >= 2) Color(0xFFFFEDD5) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = AppStrings.bestStreak(lang),
                                    tint = if (streak >= 2) ZooColors.SubtractionCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${streak}x",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size },
                        color = level.operation.color,
                        trackColor = level.operation.softBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    )
                }

                // UPPER HALF: Question & Animal Companion
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, currentQuestion.operation.color.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(currentQuestion.operation.softBg.copy(alpha = 0.22f))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val celebrateNow = isAnswerLocked && selectedOption == currentQuestion.correctAnswer
                            AnimalAvatar(
                                species = if (currentIndex % 2 == 0) activeBuddy else currentQuestion.visualAnimal,
                                size = 66.dp,
                                isCelebrating = celebrateNow
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = currentQuestion.operation.softBg
                            ) {
                                Text(
                                    text = if (currentQuestion.isMissingOperandPuzzle) {
                                        AppStrings.missingNumberBadge(lang)
                                    } else {
                                        AppStrings.operationQuestionBadge(lang, currentQuestion.operation)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = currentQuestion.operation.color,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // BIG BOLD AUTO-SIZED QUESTION IN UPPER HALF
                        AnimatedContent(targetState = currentQuestion.promptText, label = "qPrompt") { prompt ->
                            val qFontSize = when {
                                prompt.length >= 15 -> 32.sp
                                prompt.length >= 12 -> 38.sp
                                else -> 48.sp
                            }
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = qFontSize,
                                    lineHeight = qFontSize * 1.15f
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                modifier = Modifier.testTag("quiz_question_text")
                            )
                        }

                        // Helpful Visual Animal Counter for small numbers
                        if (!currentQuestion.isMissingOperandPuzzle &&
                            currentQuestion.leftOperand <= 8 &&
                            currentQuestion.rightOperand <= 6
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                when (currentQuestion.operation) {
                                    MathOperation.ADDITION -> {
                                        repeat(currentQuestion.leftOperand) {
                                            AnimalAvatar(species = currentQuestion.visualAnimal, size = 22.dp)
                                        }
                                        Text(
                                            "+",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = currentQuestion.operation.color,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        repeat(currentQuestion.rightOperand) {
                                            AnimalAvatar(species = activeBuddy, size = 22.dp)
                                        }
                                    }

                                    MathOperation.SUBTRACTION -> {
                                        repeat(currentQuestion.leftOperand) { idx ->
                                            val takenAway = idx >= (currentQuestion.leftOperand - currentQuestion.rightOperand)
                                            AnimalAvatar(
                                                species = currentQuestion.visualAnimal,
                                                size = 22.dp,
                                                modifier = Modifier.alpha(if (takenAway) 0.25f else 1f)
                                            )
                                        }
                                    }

                                    else -> {
                                        repeat(currentQuestion.leftOperand.coerceAtMost(6)) {
                                            AnimalAvatar(species = currentQuestion.visualAnimal, size = 22.dp)
                                        }
                                    }
                                }
                            }
                        }

                        // Hint or Instant Feedback Pill
                        if (isAnswerLocked) {
                            val isRight = selectedOption == currentQuestion.correctAnswer
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isRight) ZooColors.SoftGreenBg else ZooColors.SoftRedBg
                            ) {
                                Text(
                                    text = if (isRight) {
                                        AppStrings.rightFeedback(lang, currentQuestion.correctAnswer)
                                    } else {
                                        AppStrings.wrongFeedback(lang, currentQuestion.correctAnswer)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isRight) ZooColors.AdditionGreen else ZooColors.SubtractionCoral,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                OutlinedButton(
                                    onClick = {
                                        soundPlayer.playTap()
                                        showHint = !showHint
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = ZooColors.StarYellow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (showHint) AppStrings.hideHint(lang) else AppStrings.hint(lang))
                                }
                                AnimatedVisibility(visible = showHint) {
                                    Text(
                                        text = AppStrings.questionHint(
                                            lang = lang,
                                            op = currentQuestion.operation,
                                            left = currentQuestion.leftOperand,
                                            right = currentQuestion.rightOperand,
                                            result = currentQuestion.resultValue,
                                            isMissing = currentQuestion.isMissingOperandPuzzle
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // LOWER HALF: 4 Big Colorful MCQ Options (2x2 Grid)
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    val opts = currentQuestion.options
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                val optValue = opts.getOrNull(idx) ?: 0
                                val (bg, shadow) = mcqColors[idx % mcqColors.size]
                                val isSelected = selectedOption == optValue
                                val isCorrectOpt = optValue == currentQuestion.correctAnswer

                                ChunkyMcqButton(
                                    text = optValue.toString(),
                                    containerColor = bg,
                                    shadowColor = shadow,
                                    enabled = !isAnswerLocked,
                                    isCorrectHighlight = isAnswerLocked && isCorrectOpt,
                                    isWrongHighlight = isAnswerLocked && isSelected && !isCorrectOpt,
                                    testTag = "mcq_option_$idx",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (isAnswerLocked) return@ChunkyMcqButton
                                        selectedOption = optValue
                                        isAnswerLocked = true
                                        val qOp = currentQuestion.operation
                                        opTotal[qOp] = (opTotal[qOp] ?: 0) + 1
                                        if (optValue == currentQuestion.correctAnswer) {
                                            correctCount++
                                            streak++
                                            if (streak > maxStreak) maxStreak = streak
                                            score += 15 + (streak.coerceAtMost(5) * 3)
                                            opCorrect[qOp] = (opCorrect[qOp] ?: 0) + 1
                                            confettiKey++
                                            soundPlayer.playCorrect(streak)
                                        } else {
                                            streak = 0
                                            soundPlayer.playWrong()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiBurstOverlay(triggerKey = confettiKey)
    }
}

@Composable
private fun SummaryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}
