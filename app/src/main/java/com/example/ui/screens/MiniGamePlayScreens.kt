package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.model.MathOperation
import com.example.ui.components.AnimalAvatar
import com.example.ui.components.ChunkyMcqButton
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.StarRow
import com.example.ui.theme.ZooColors
import kotlinx.coroutines.delay

typealias MiniGameCompleteCallback = (
    mode: String,
    operation: MathOperation,
    score: Int,
    correctCount: Int,
    totalCount: Int,
    starsEarned: Int,
    acornsEarned: Int,
    maxStreakInRun: Int,
    opCorrectCounts: Map<MathOperation, Int>,
    opTotalCounts: Map<MathOperation, Int>
) -> Unit

@Composable
fun HippoBlitzScreen(
    classGrade: Int,
    soundPlayer: SoundEffectPlayer,
    onComplete: MiniGameCompleteCallback,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = LocalAppLanguage.current

    var roundKey by remember { mutableIntStateOf(0) }
    var secondsLeft by remember(roundKey) { mutableIntStateOf(45) }
    var question by remember(roundKey) {
        mutableStateOf(MathCurriculumEngine.generateSingleQuestion(classGrade, MathOperation.MIXED))
    }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var totalCount by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var maxStreak by remember(roundKey) { mutableIntStateOf(0) }
    var confettiKey by remember(roundKey) { mutableIntStateOf(0) }
    var celebrating by remember(roundKey) { mutableStateOf(false) }
    var lastTapCorrect by remember(roundKey) { mutableStateOf<Boolean?>(null) }
    var isFinished by remember(roundKey) { mutableStateOf(false) }

    val opCorrect = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }
    val opTotal = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }

    LaunchedEffect(roundKey) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        isFinished = true
        soundPlayer.playLevelWin()
        val stars = when {
            score >= 120 -> 3
            score >= 60 -> 2
            correctCount >= 1 -> 1
            else -> 0
        }
        val acorns = (correctCount * 3) + (stars * 4)
        onComplete(
            "hippo_blitz",
            MathOperation.MIXED,
            score,
            correctCount,
            totalCount.coerceAtLeast(1),
            stars,
            acorns,
            maxStreak,
            opCorrect.toMap(),
            opTotal.toMap()
        )
    }

    LaunchedEffect(celebrating) {
        if (celebrating) {
            delay(280L)
            celebrating = false
        }
    }

    LaunchedEffect(lastTapCorrect, totalCount) {
        if (lastTapCorrect != null) {
            delay(360L)
            lastTapCorrect = null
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
            val stars = when {
                score >= 120 -> 3
                score >= 60 -> 2
                correctCount >= 1 -> 1
                else -> 0
            }
            MiniGameFinishView(
                animal = AnimalSpecies.LION,
                title = AppStrings.blitzDoneTitle(lang),
                score = score,
                subtitle = AppStrings.blitzDoneSubtitle(lang, correctCount, maxStreak),
                stars = stars,
                acorns = (correctCount * 3) + (stars * 4),
                onPlayAgain = { roundKey++ },
                onBack = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = AppStrings.backContentDesc(lang))
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (secondsLeft <= 10) ZooColors.SoftRedBg else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = "Timer",
                                tint = if (secondsLeft <= 10) ZooColors.SubtractionCoral else ZooColors.AcornBrown
                            )
                            Text(
                                text = "${secondsLeft}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ZooColors.SoftGreenBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = ZooColors.SubtractionCoral, modifier = Modifier.size(18.dp))
                            Text(AppStrings.ptsShort(lang, score), style = MaterialTheme.typography.titleMedium, color = ZooColors.AdditionGreen)
                        }
                    }
                }

                val cardBorderColor = when (lastTapCorrect) {
                    true -> ZooColors.AdditionGreen
                    false -> ZooColors.SubtractionCoral
                    null -> Color.Transparent
                }
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = if (lastTapCorrect != null) BorderStroke(3.dp, cardBorderColor) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimalAvatar(species = AnimalSpecies.LION, size = 100.dp, isCelebrating = celebrating)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = AppStrings.lionGameHint(lang, streak),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        val qFont = if (question.promptText.length >= 13) 34.sp else 44.sp
                        Text(
                            text = question.promptText,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = qFont, lineHeight = qFont * 1.15f),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    for (row in 0..1) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                val opt = question.options.getOrNull(idx) ?: 0
                                val (bg, shadow) = mcqColors[idx]
                                ChunkyMcqButton(
                                    text = opt.toString(),
                                    containerColor = bg,
                                    shadowColor = shadow,
                                    testTag = "blitz_opt_$idx",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        totalCount++
                                        val qOp = question.operation
                                        opTotal[qOp] = (opTotal[qOp] ?: 0) + 1
                                        if (opt == question.correctAnswer) {
                                            correctCount++
                                            streak++
                                            if (streak > maxStreak) maxStreak = streak
                                            score += 10 + (streak.coerceAtMost(5) * 3)
                                            opCorrect[qOp] = (opCorrect[qOp] ?: 0) + 1
                                            celebrating = true
                                            lastTapCorrect = true
                                            confettiKey++
                                            soundPlayer.playCorrect(streak)
                                        } else {
                                            streak = 0
                                            lastTapCorrect = false
                                            soundPlayer.playWrong()
                                        }
                                        question = MathCurriculumEngine.generateSingleQuestion(
                                            classGrade = classGrade,
                                            operation = MathOperation.MIXED,
                                            seedIndex = totalCount
                                        )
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
fun FrogPondHopScreen(
    classGrade: Int,
    soundPlayer: SoundEffectPlayer,
    onComplete: MiniGameCompleteCallback,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = LocalAppLanguage.current

    val totalPads = 7
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(classGrade, roundKey) {
        MathCurriculumEngine.generateQuestions(classGrade, MathOperation.MIXED, count = totalPads, allowPuzzles = true)
    }
    var padIndex by remember(roundKey) { mutableIntStateOf(0) }
    var attempts by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var maxStreak by remember(roundKey) { mutableIntStateOf(0) }
    var wrongTapValue by remember(roundKey) { mutableStateOf<Int?>(null) }
    var confettiKey by remember(roundKey) { mutableIntStateOf(0) }
    var isFinished by remember(roundKey) { mutableStateOf(false) }

    val opCorrect = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }
    val opTotal = remember(roundKey) { mutableStateMapOf<MathOperation, Int>() }
    val currentQ = questions.getOrNull(padIndex)

    LaunchedEffect(wrongTapValue) {
        if (wrongTapValue != null) {
            delay(550L)
            wrongTapValue = null
        }
    }

    val mcqColors = listOf(
        ZooColors.PondTeal to Color(0xFF0F766E),
        ZooColors.AdditionGreen to ZooColors.AdditionGreenShadow,
        ZooColors.SkyBlue to Color(0xFF0284C7),
        Color(0xFFF59E0B) to Color(0xFFD97706)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        if (isFinished) {
            val score = (correctCount * 15) + (maxStreak * 4)
            val stars = if (attempts <= totalPads + 1) 3 else if (attempts <= totalPads + 3) 2 else 1
            MiniGameFinishView(
                animal = AnimalSpecies.FROG,
                title = AppStrings.frogDoneTitle(lang),
                score = score,
                subtitle = AppStrings.frogDoneSubtitle(lang, totalPads),
                stars = stars,
                acorns = 18 + (stars * 4),
                onPlayAgain = { roundKey++ },
                onBack = onBack
            )
        } else if (currentQ != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = AppStrings.backContentDesc(lang))
                    }
                    Text(
                        text = "${AppStrings.frogGameTitle(lang)} (${padIndex + 1}/$totalPads)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(48.dp))
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(totalPads) { i ->
                                val isHere = i == padIndex
                                val isDone = i < padIndex
                                val scale by animateFloatAsState(
                                    targetValue = if (isHere) 1.18f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "padScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .graphicsLayer { scaleX = scale; scaleY = scale }
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isDone -> ZooColors.AdditionGreen
                                                isHere -> ZooColors.StarYellow
                                                else -> Color(0xFF99F6E4)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isHere) {
                                        AnimalAvatar(species = AnimalSpecies.FROG, size = 32.dp)
                                    } else {
                                        Text(
                                            text = "${i + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isDone) Color.White else Color(0xFF0F766E)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = AppStrings.frogGamePrompt(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ZooColors.PondTeal,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                val qFont = if (currentQ.promptText.length >= 13) 32.sp else 40.sp
                                Text(
                                    text = currentQ.promptText,
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = qFont, lineHeight = qFont * 1.15f),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    for (row in 0..1) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                val opt = currentQ.options.getOrNull(idx) ?: 0
                                val (bg, shadow) = mcqColors[idx]
                                ChunkyMcqButton(
                                    text = opt.toString(),
                                    containerColor = bg,
                                    shadowColor = shadow,
                                    isWrongHighlight = wrongTapValue == opt,
                                    testTag = "frog_opt_$idx",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        attempts++
                                        val qOp = currentQ.operation
                                        opTotal[qOp] = (opTotal[qOp] ?: 0) + 1
                                        if (opt == currentQ.correctAnswer) {
                                            correctCount++
                                            streak++
                                            if (streak > maxStreak) maxStreak = streak
                                            opCorrect[qOp] = (opCorrect[qOp] ?: 0) + 1
                                            wrongTapValue = null
                                            confettiKey++
                                            soundPlayer.playHop()
                                            if (padIndex + 1 < totalPads) {
                                                padIndex++
                                            } else {
                                                isFinished = true
                                                soundPlayer.playLevelWin()
                                                val score = (correctCount * 15) + (maxStreak * 4)
                                                val stars = if (attempts <= totalPads + 1) 3 else if (attempts <= totalPads + 3) 2 else 1
                                                onComplete(
                                                    "frog_hop",
                                                    MathOperation.MIXED,
                                                    score,
                                                    correctCount,
                                                    attempts.coerceAtLeast(1),
                                                    stars,
                                                    18 + (stars * 4),
                                                    maxStreak,
                                                    opCorrect.toMap(),
                                                    opTotal.toMap()
                                                )
                                            }
                                        } else {
                                            streak = 0
                                            wrongTapValue = opt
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

private data class MatchCardItem(
    val uid: Int,
    val pairId: Int,
    val label: String,
    val isEquation: Boolean,
    val operation: MathOperation
)

@Composable
fun AnimalPairMatchScreen(
    classGrade: Int,
    soundPlayer: SoundEffectPlayer,
    onComplete: MiniGameCompleteCallback,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = LocalAppLanguage.current

    var roundKey by remember { mutableIntStateOf(0) }
    val deck = remember(classGrade, roundKey) {
        val qs = MathCurriculumEngine.generateQuestions(classGrade, MathOperation.MIXED, count = 6, allowPuzzles = false)
            .distinctBy { it.correctAnswer }
            .take(6)
        val filledQs = if (qs.size < 6) {
            (qs + List(6 - qs.size) { i ->
                MathCurriculumEngine.generateSingleQuestion(classGrade, MathOperation.ADDITION, seedIndex = i + 20)
            }).take(6)
        } else qs

        val cards = mutableListOf<MatchCardItem>()
        filledQs.forEachIndexed { idx, q ->
            val eqLabel = "${q.leftOperand} ${q.operation.symbol} ${q.rightOperand}"
            cards.add(MatchCardItem(uid = idx * 2, pairId = idx, label = eqLabel, isEquation = true, operation = q.operation))
            cards.add(MatchCardItem(uid = idx * 2 + 1, pairId = idx, label = "${q.correctAnswer}", isEquation = false, operation = q.operation))
        }
        cards.shuffled()
    }

    var matchedPairs by remember(roundKey) { mutableStateOf(setOf<Int>()) }
    var firstFlippedUid by remember(roundKey) { mutableStateOf<Int?>(null) }
    var secondFlippedUid by remember(roundKey) { mutableStateOf<Int?>(null) }
    var moves by remember(roundKey) { mutableIntStateOf(0) }
    var confettiKey by remember(roundKey) { mutableIntStateOf(0) }
    var isFinished by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(firstFlippedUid, secondFlippedUid, roundKey) {
        val aUid = firstFlippedUid
        val bUid = secondFlippedUid
        if (aUid != null && bUid != null) {
            val cardA = deck.first { it.uid == aUid }
            val cardB = deck.first { it.uid == bUid }
            if (cardA.pairId == cardB.pairId) {
                soundPlayer.playCorrect(matchedPairs.size + 1)
                confettiKey++
                val nextMatched = matchedPairs + cardA.pairId
                matchedPairs = nextMatched
                firstFlippedUid = null
                secondFlippedUid = null
                if (nextMatched.size == 6) {
                    delay(350L)
                    isFinished = true
                    soundPlayer.playLevelWin()
                    val stars = if (moves <= 9) 3 else if (moves <= 13) 2 else 1
                    val score = (120 - (moves * 4)).coerceAtLeast(45)
                    val opCounts = deck.filter { it.isEquation }
                        .groupingBy { it.operation }
                        .eachCount()
                    onComplete(
                        "pair_match",
                        MathOperation.MIXED,
                        score,
                        6,
                        moves.coerceAtLeast(6),
                        stars,
                        16 + (stars * 4),
                        6,
                        opCounts,
                        opCounts
                    )
                }
            } else {
                delay(700L)
                soundPlayer.playWrong()
                firstFlippedUid = null
                secondFlippedUid = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        if (isFinished) {
            val stars = if (moves <= 9) 3 else if (moves <= 13) 2 else 1
            val score = (120 - (moves * 4)).coerceAtLeast(45)
            MiniGameFinishView(
                animal = AnimalSpecies.OWL,
                title = AppStrings.pairDoneTitle(lang),
                score = score,
                subtitle = AppStrings.pairDoneSubtitle(lang, moves),
                stars = stars,
                acorns = 16 + (stars * 4),
                onPlayAgain = { roundKey++ },
                onBack = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = AppStrings.backContentDesc(lang))
                    }
                    Text(
                        text = AppStrings.pairGameTitle(lang),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ZooColors.SoftPurpleBg
                    ) {
                        Text(
                            text = "${matchedPairs.size}/6",
                            style = MaterialTheme.typography.titleMedium,
                            color = ZooColors.DivisionPurple,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = AppStrings.pairGameTip(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (r in 0..3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0..2) {
                                val card = deck[r * 3 + c]
                                val isMatched = card.pairId in matchedPairs
                                val isFlipped = isMatched || card.uid == firstFlippedUid || card.uid == secondFlippedUid
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isMatched -> ZooColors.SoftGreenBg
                                        isFlipped -> MaterialTheme.colorScheme.surface
                                        else -> ZooColors.DivisionPurple
                                    },
                                    border = if (isMatched) {
                                        BorderStroke(2.dp, ZooColors.AdditionGreen)
                                    } else if (isFlipped) {
                                        BorderStroke(2.dp, ZooColors.DivisionPurple)
                                    } else null,
                                    shadowElevation = if (isFlipped) 2.dp else 4.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !isFlipped && secondFlippedUid == null) {
                                            soundPlayer.playTap()
                                            if (firstFlippedUid == null) {
                                                firstFlippedUid = card.uid
                                            } else if (card.uid != firstFlippedUid) {
                                                secondFlippedUid = card.uid
                                                moves++
                                            }
                                        }
                                        .testTag("match_card_${card.uid}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                        if (isFlipped) {
                                            Text(
                                                text = card.label,
                                                style = if (card.isEquation) {
                                                    MaterialTheme.typography.titleMedium
                                                } else {
                                                    MaterialTheme.typography.headlineMedium
                                                },
                                                fontWeight = FontWeight.Bold,
                                                color = if (isMatched) ZooColors.AdditionGreen else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            AnimalAvatar(
                                                species = AnimalSpecies.entries[card.uid % AnimalSpecies.entries.size],
                                                size = 42.dp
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
        ConfettiBurstOverlay(triggerKey = confettiKey)
    }
}

@Composable
private fun MiniGameFinishView(
    animal: AnimalSpecies,
    title: String,
    score: Int,
    subtitle: String,
    stars: Int,
    acorns: Int,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimalAvatar(species = animal, size = 110.dp, isCelebrating = true)
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        StarRow(earnedStars = stars, starSize = 42.dp)
        Spacer(Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(AppStrings.pointsLabel(lang, score), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Text(AppStrings.bonusAcornsEarned(lang, acorns), style = MaterialTheme.typography.titleMedium, color = ZooColors.AcornBrown)
            }
        }
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onPlayAgain,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp).height(52.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(AppStrings.playAgain(lang), style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp).height(52.dp)
        ) {
            Text(AppStrings.backToMiniGames(lang), style = MaterialTheme.typography.titleMedium)
        }
    }
}
