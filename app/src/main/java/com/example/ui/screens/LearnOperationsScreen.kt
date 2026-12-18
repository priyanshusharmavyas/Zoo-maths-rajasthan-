package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.AnimalSpecies
import com.example.model.LevelNode
import com.example.model.MathOperation
import com.example.ui.components.AnimalAvatar
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnOperationsScreen(
    selectedClass: Int,
    soundPlayer: SoundEffectPlayer,
    onPracticeOperation: (LevelNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val operations = listOf(
        MathOperation.ADDITION,
        MathOperation.SUBTRACTION,
        MathOperation.MULTIPLICATION,
        MathOperation.DIVISION
    )
    var selectedOp by remember { mutableStateOf(MathOperation.ADDITION) }
    var leftNum by remember { mutableIntStateOf(3) }
    var rightNum by remember { mutableIntStateOf(2) }
    var animateTrigger by remember { mutableIntStateOf(0) }
    var stepVisibleCount by remember { mutableIntStateOf(100) }

    LaunchedEffect(selectedOp) {
        when (selectedOp) {
            MathOperation.ADDITION -> { leftNum = 3; rightNum = 2 }
            MathOperation.SUBTRACTION -> { leftNum = 6; rightNum = 2 }
            MathOperation.MULTIPLICATION -> { leftNum = 3; rightNum = 4 }
            MathOperation.DIVISION, MathOperation.MIXED -> { leftNum = 12; rightNum = 3 }
        }
        stepVisibleCount = 100
    }

    LaunchedEffect(animateTrigger) {
        if (animateTrigger > 0) {
            stepVisibleCount = 0
            val steps = when (selectedOp) {
                MathOperation.ADDITION -> leftNum + rightNum
                MathOperation.SUBTRACTION -> rightNum
                MathOperation.MULTIPLICATION -> leftNum
                MathOperation.DIVISION, MathOperation.MIXED -> rightNum
            }
            for (i in 1..steps) {
                delay(220)
                stepVisibleCount = i
                soundPlayer.playTap()
            }
            delay(180)
            soundPlayer.playCorrect(2)
        }
    }

    val resultNum = when (selectedOp) {
        MathOperation.ADDITION -> leftNum + rightNum
        MathOperation.SUBTRACTION -> (leftNum - rightNum).coerceAtLeast(0)
        MathOperation.MULTIPLICATION -> leftNum * rightNum
        MathOperation.DIVISION, MathOperation.MIXED -> if (rightNum > 0) leftNum / rightNum else 0
    }

    val lessonAnimal = when (selectedOp) {
        MathOperation.ADDITION -> AnimalSpecies.BUNNY
        MathOperation.SUBTRACTION -> AnimalSpecies.MONKEY
        MathOperation.MULTIPLICATION -> AnimalSpecies.OWL
        MathOperation.DIVISION, MathOperation.MIXED -> AnimalSpecies.PANDA
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Learn Basic Math",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tap + − × ÷ and watch our animal friends show how math works!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Operation Picker Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                operations.forEach { op ->
                    val isSelected = op == selectedOp
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) op.color else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                soundPlayer.playTap()
                                selectedOp = op
                            }
                            .testTag("learn_op_${op.name}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = op.symbol,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isSelected) Color.White else op.color,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = op.label.take(4),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Interactive Visual Animal Playground Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = selectedOp.softBg
                    ) {
                        Text(
                            text = when (selectedOp) {
                                MathOperation.ADDITION -> "Addition means putting animal groups TOGETHER!"
                                MathOperation.SUBTRACTION -> "Subtraction means some animals HOP AWAY!"
                                MathOperation.MULTIPLICATION -> "Multiplication means EQUAL GROUPS of animals!"
                                MathOperation.DIVISION, MathOperation.MIXED -> "Division means SHARING treats EQUALLY!"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = selectedOp.color,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    // Equation Display
                    AnimatedContent(targetState = "$leftNum ${selectedOp.symbol} $rightNum = $resultNum", label = "eq") { eq ->
                        Text(
                            text = eq,
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Visual Animal Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(selectedOp.softBg.copy(alpha = 0.55f))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (selectedOp) {
                            MathOperation.ADDITION -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        repeat(leftNum) { idx ->
                                            val visible = idx < stepVisibleCount
                                            AnimatedVisibility(visible = visible, enter = scaleIn() + fadeIn()) {
                                                AnimalAvatar(species = AnimalSpecies.BUNNY, size = 36.dp)
                                            }
                                        }
                                        Text(
                                            text = "+",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = selectedOp.color,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        repeat(rightNum) { idx ->
                                            val visible = (leftNum + idx) < stepVisibleCount
                                            AnimatedVisibility(visible = visible, enter = scaleIn() + fadeIn()) {
                                                AnimalAvatar(species = AnimalSpecies.FROG, size = 36.dp)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "$leftNum bunnies + $rightNum frogs = $resultNum friends together!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            MathOperation.SUBTRACTION -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        repeat(leftNum) { idx ->
                                            val isGone = idx >= (leftNum - rightNum) &&
                                                (idx - (leftNum - rightNum)) < stepVisibleCount
                                            Box(
                                                modifier = Modifier.alpha(if (isGone) 0.24f else 1f)
                                            ) {
                                                AnimalAvatar(species = AnimalSpecies.MONKEY, size = 38.dp)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "$leftNum monkeys, $rightNum swung away = $resultNum monkeys left!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            MathOperation.MULTIPLICATION -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        repeat(leftNum) { groupIdx ->
                                            val visible = groupIdx < stepVisibleCount
                                            AnimatedVisibility(visible = visible, enter = scaleIn() + fadeIn()) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.5.dp, selectedOp.color.copy(alpha = 0.4f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(8.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        repeat(rightNum) {
                                                            AnimalAvatar(species = AnimalSpecies.OWL, size = 26.dp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = "$leftNum nests with $rightNum owls each = $resultNum owls total!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            MathOperation.DIVISION, MathOperation.MIXED -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        repeat(rightNum) { groupIdx ->
                                            val visible = groupIdx < stepVisibleCount
                                            AnimatedVisibility(visible = visible, enter = scaleIn() + fadeIn()) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.5.dp, selectedOp.color.copy(alpha = 0.4f))
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(8.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        AnimalAvatar(species = AnimalSpecies.PANDA, size = 30.dp)
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(
                                                            text = "$resultNum ★",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = selectedOp.color
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = "$leftNum stars shared among $rightNum pandas = $resultNum stars each!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Number Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        NumberStepperControl(
                            label = if (selectedOp == MathOperation.DIVISION) "Total" else "First",
                            value = leftNum,
                            color = selectedOp.color,
                            onDecrement = {
                                soundPlayer.playTap()
                                when (selectedOp) {
                                    MathOperation.ADDITION -> leftNum = (leftNum - 1).coerceAtLeast(1)
                                    MathOperation.SUBTRACTION -> if (leftNum > rightNum + 1) leftNum--
                                    MathOperation.MULTIPLICATION -> leftNum = (leftNum - 1).coerceAtLeast(1)
                                    MathOperation.DIVISION, MathOperation.MIXED -> {
                                        val nextQ = ((leftNum / rightNum) - 1).coerceAtLeast(1)
                                        leftNum = nextQ * rightNum
                                    }
                                }
                            },
                            onIncrement = {
                                soundPlayer.playTap()
                                when (selectedOp) {
                                    MathOperation.ADDITION -> leftNum = (leftNum + 1).coerceAtMost(8)
                                    MathOperation.SUBTRACTION -> leftNum = (leftNum + 1).coerceAtMost(10)
                                    MathOperation.MULTIPLICATION -> leftNum = (leftNum + 1).coerceAtMost(5)
                                    MathOperation.DIVISION, MathOperation.MIXED -> {
                                        val nextQ = ((leftNum / rightNum) + 1).coerceAtMost(6)
                                        leftNum = nextQ * rightNum
                                    }
                                }
                            }
                        )

                        NumberStepperControl(
                            label = when (selectedOp) {
                                MathOperation.MULTIPLICATION -> "In Each"
                                MathOperation.DIVISION -> "Friends"
                                else -> "Second"
                            },
                            value = rightNum,
                            color = selectedOp.color,
                            onDecrement = {
                                soundPlayer.playTap()
                                when (selectedOp) {
                                    MathOperation.ADDITION -> rightNum = (rightNum - 1).coerceAtLeast(1)
                                    MathOperation.SUBTRACTION -> rightNum = (rightNum - 1).coerceAtLeast(1)
                                    MathOperation.MULTIPLICATION -> rightNum = (rightNum - 1).coerceAtLeast(1)
                                    MathOperation.DIVISION, MathOperation.MIXED -> {
                                        val nextDiv = (rightNum - 1).coerceAtLeast(2)
                                        val q = (leftNum / rightNum).coerceIn(1, 5)
                                        rightNum = nextDiv
                                        leftNum = q * nextDiv
                                    }
                                }
                            },
                            onIncrement = {
                                soundPlayer.playTap()
                                when (selectedOp) {
                                    MathOperation.ADDITION -> rightNum = (rightNum + 1).coerceAtMost(8)
                                    MathOperation.SUBTRACTION -> if (rightNum < leftNum - 1) rightNum++
                                    MathOperation.MULTIPLICATION -> rightNum = (rightNum + 1).coerceAtMost(6)
                                    MathOperation.DIVISION, MathOperation.MIXED -> {
                                        val nextDiv = (rightNum + 1).coerceAtMost(5)
                                        val q = (leftNum / rightNum).coerceIn(1, 5)
                                        rightNum = nextDiv
                                        leftNum = q * nextDiv
                                    }
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { animateTrigger++ },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("animate_lesson_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Animate Story!", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                val matchingLevel = MathCurriculumEngine.levelsForClass(selectedClass)
                                    .firstOrNull { it.operation == selectedOp }
                                    ?: MathCurriculumEngine.levelsForClass(selectedClass).first()
                                onPracticeOperation(matchingLevel)
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = selectedOp.color),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("practice_op_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Play Quiz!", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberStepperControl(
    label: String,
    value: Int,
    color: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label",
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(onClick = onIncrement) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label",
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
