package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.curriculum.MathCurriculumEngine
import com.example.model.AnimalSpecies
import com.example.model.LevelProgressDto
import com.example.model.MathOperation
import com.example.model.PracticeSessionDto
import com.example.model.UserProfileDto
import com.example.ui.components.AnimalAvatar
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.ZooColors
import com.example.viewmodel.TreasureRewardState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewardsZooScreen(
    profile: UserProfileDto,
    onAdoptOrSelectAnimal: (AnimalSpecies) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Animal Sanctuary",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Adopt friends with Golden Acorns & pick your study buddy!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Spa, contentDescription = null, tint = ZooColors.AcornBrown)
                            Text(
                                text = "${profile.acorns}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ZooColors.AcornBrown
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Zoo Companions (${profile.unlockedAnimals.size}/${AnimalSpecies.entries.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            val animals = AnimalSpecies.entries
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (i in animals.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimalCompanionCard(
                            animal = animals[i],
                            isUnlocked = animals[i].id in profile.unlockedAnimals,
                            isActive = animals[i].id == profile.activeAnimalId,
                            acorns = profile.acorns.toInt(),
                            onClick = { onAdoptOrSelectAnimal(animals[i]) },
                            modifier = Modifier.weight(1f)
                        )
                        if (i + 1 < animals.size) {
                            AnimalCompanionCard(
                                animal = animals[i + 1],
                                isUnlocked = animals[i + 1].id in profile.unlockedAnimals,
                                isActive = animals[i + 1].id == profile.activeAnimalId,
                                acorns = profile.acorns.toInt(),
                                onClick = { onAdoptOrSelectAnimal(animals[i + 1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Milestone Badges (${profile.unlockedBadges.size}/${MathCurriculumEngine.badges.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MathCurriculumEngine.badges.forEach { badge ->
                    val earned = badge.id in profile.unlockedBadges
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (earned) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.5.dp, if (earned) badge.color else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(14.dp)
                                .alpha(if (earned) 1f else 0.6f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (earned) badge.color.copy(alpha = 0.16f) else Color(0xFFE2E8F0),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (earned) badge.color else Color(0xFF64748B)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(badge.title, style = MaterialTheme.typography.titleMedium)
                                Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (earned) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = ZooColors.AdditionGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalCompanionCard(
    animal: AnimalSpecies,
    isUnlocked: Boolean,
    isActive: Boolean,
    acorns: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isActive) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("animal_card_${animal.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(animal.accentColor)
                    .alpha(if (isUnlocked) 1f else 0.48f),
                contentAlignment = Alignment.Center
            ) {
                AnimalAvatar(species = animal, size = 60.dp, isCelebrating = isActive)
            }
            Text(animal.displayName, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 1)
            Text(animal.speciesLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isUnlocked -> MaterialTheme.colorScheme.primaryContainer
                    acorns >= animal.unlockCost -> ZooColors.HoneyContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = when {
                        isActive -> "Active Buddy"
                        isUnlocked -> "Select Buddy"
                        else -> "Adopt • ${animal.unlockCost} ★"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        isActive -> Color.White
                        isUnlocked -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun ProgressDashboardScreen(
    profile: UserProfileDto,
    levelProgress: Map<String, LevelProgressDto>,
    recentSessions: List<PracticeSessionDto>,
    onRenameExplorer: (String) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val accuracy = if (profile.questionsSolved > 0) {
        ((profile.questionsCorrect.toFloat() / profile.questionsSolved.toFloat()) * 100f).toInt()
    } else 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Progress Tracker",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Offline progress for ${profile.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        nameInput = profile.displayName
                        showRenameDialog = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(48.dp).testTag("edit_name_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Name")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile("Stars", "${profile.totalStars}", ZooColors.StarYellow, Modifier.weight(1f))
                MetricTile("Accuracy", "$accuracy%", ZooColors.AdditionGreen, Modifier.weight(1f))
                MetricTile("Solved", "${profile.questionsSolved}", ZooColors.SkyBlue, Modifier.weight(1f))
                MetricTile("Best Streak", "${profile.bestStreak}x", ZooColors.SubtractionCoral, Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Operation Mastery", style = MaterialTheme.typography.titleLarge)
                    OperationMasteryBar(MathOperation.ADDITION, profile.additionCorrect.toInt(), profile.additionTotal.toInt())
                    OperationMasteryBar(MathOperation.SUBTRACTION, profile.subtractionCorrect.toInt(), profile.subtractionTotal.toInt())
                    OperationMasteryBar(MathOperation.MULTIPLICATION, profile.multiplicationCorrect.toInt(), profile.multiplicationTotal.toInt())
                    OperationMasteryBar(MathOperation.DIVISION, profile.divisionCorrect.toInt(), profile.divisionTotal.toInt())
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Class 1 to 5 Stars", style = MaterialTheme.typography.titleLarge)
                    MathCurriculumEngine.classGrades.forEach { info ->
                        val classLevels = MathCurriculumEngine.levelsForClass(info.grade)
                        val earned = classLevels.sumOf { (levelProgress[it.levelId]?.stars ?: 0L).toInt() }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnimalAvatar(species = info.guideAnimal, size = 32.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(info.title, style = MaterialTheme.typography.titleSmall)
                                    Text("$earned / 15 ★", style = MaterialTheme.typography.labelMedium, color = info.accentColor)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (earned / 15f).coerceIn(0f, 1f) },
                                    color = info.accentColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Recent Adventures", style = MaterialTheme.typography.titleLarge)
        }

        if (recentSessions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Complete a math quiz or mini-game to see your activity log here!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(recentSessions) { session ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val modeLabel = when (session.mode) {
                                "hippo_blitz" -> "Snack Blitz"
                                "frog_hop" -> "Frog Pond Hop"
                                "pair_match" -> "Pair Match"
                                else -> "Class ${session.classGrade} Quiz"
                            }
                            Text(modeLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${session.correctCount}/${session.totalCount} correct • ${session.score} pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = ZooColors.StarYellow, modifier = Modifier.size(18.dp))
                            Text("${session.starsEarned}", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Reset Progress", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Explorer Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 30) nameInput = it },
                    label = { Text("Child's Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameExplorer(nameInput)
                        showRenameDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears earned stars, acorns, badges, and saved quiz scores on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZooColors.SubtractionCoral)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Keep Progress")
                }
            }
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun OperationMasteryBar(op: MathOperation, correct: Int, total: Int) {
    val pct = if (total > 0) (correct.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${op.symbol}  ${op.label}", style = MaterialTheme.typography.titleSmall, color = op.color)
            Text(
                text = if (total > 0) "$correct/$total (${(pct * 100).toInt()}%)" else "Not practiced yet",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { pct },
            color = op.color,
            trackColor = op.softBg,
            modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)
        )
    }
}

@Composable
fun TreasureChestDialog(
    state: TreasureRewardState,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.visible) return

    val wiggle by rememberInfiniteTransition(label = "chest").animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "chestWiggle"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = state.reasonTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .graphicsLayer { rotationZ = wiggle }
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_treasure_chest),
                        contentDescription = "Jungle treasure chest overflowing with stars and acorns",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Text(
                    text = "+${state.bonusAcorns} Bonus Golden Acorns!",
                    style = MaterialTheme.typography.titleLarge,
                    color = ZooColors.AcornBrown,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Great effort and focus unlocked a surprise jungle reward!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onClaim,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunnyGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("claim_treasure_button")
                ) {
                    Text("Collect Acorns!", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }
}

private val ZooColors.HoneyContainer: Color
    get() = Color(0xFFFEF0C7)
