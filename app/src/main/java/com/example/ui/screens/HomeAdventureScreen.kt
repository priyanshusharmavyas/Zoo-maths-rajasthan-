package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.curriculum.MathCurriculumEngine
import com.example.model.AnimalSpecies
import com.example.model.LevelNode
import com.example.model.LevelProgressDto
import com.example.model.UserProfileDto
import com.example.ui.components.AnimalAvatar
import com.example.ui.components.StarRow
import com.example.ui.theme.ZooColors

@Composable
fun HomeAdventureScreen(
    profile: UserProfileDto,
    levelProgress: Map<String, LevelProgressDto>,
    onSelectClass: (Int) -> Unit,
    onStartLevel: (LevelNode) -> Unit,
    onToggleSound: () -> Unit,
    onOpenLearn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedGrade = profile.selectedClass.toInt().coerceIn(1, 5)
    val classInfo = MathCurriculumEngine.classGrades.first { it.grade == selectedGrade }
    val operations = MathCurriculumEngine.levelsForClass(selectedGrade)
    val activeBuddy = AnimalSpecies.fromId(profile.activeAnimalId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Simple Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = activeBuddy.accentColor,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimalAvatar(species = activeBuddy, size = 42.dp)
                        }
                    }
                    Column {
                        Text(
                            text = "Hi, ${profile.displayName.substringBefore(' ')}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeBuddy.cheerMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatBadge(
                        icon = Icons.Rounded.Star,
                        value = profile.totalStars.toString(),
                        tint = ZooColors.StarYellow,
                        bg = MaterialTheme.colorScheme.secondaryContainer
                    )
                    StatBadge(
                        icon = Icons.Rounded.Spa,
                        value = profile.acorns.toString(),
                        tint = ZooColors.AcornBrown,
                        bg = MaterialTheme.colorScheme.surfaceVariant
                    )
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (profile.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (profile.soundEnabled) "Mute sound" else "Unmute sound",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Class 1 to 5 Pills
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MathCurriculumEngine.classGrades) { gradeItem ->
                    val isSelected = gradeItem.grade == selectedGrade
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) gradeItem.accentColor else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(
                            1.5.dp,
                            MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectClass(gradeItem.grade) }
                            .testTag("class_chip_${gradeItem.grade}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimalAvatar(species = gradeItem.guideAnimal, size = 26.dp)
                            Text(
                                text = gradeItem.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Compact Welcome Safari Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_safari),
                        contentDescription = "Jungle animals playing with math blocks",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.65f),
                                        Color.Black.copy(alpha = 0.20f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${classInfo.title} Math",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Tap any topic below to start answering!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // 4 Simple Operation Cards in 2x2 Grid (No Levels!)
        item {
            val addOp = operations[0]
            val subOp = operations[1]
            val mulOp = operations[2]
            val divOp = operations[3]

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SimpleOperationCard(
                        node = addOp,
                        stars = (levelProgress[addOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(addOp) },
                        modifier = Modifier.weight(1f)
                    )
                    SimpleOperationCard(
                        node = subOp,
                        stars = (levelProgress[subOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(subOp) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SimpleOperationCard(
                        node = mulOp,
                        stars = (levelProgress[mulOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(mulOp) },
                        modifier = Modifier.weight(1f)
                    )
                    SimpleOperationCard(
                        node = divOp,
                        stars = (levelProgress[divOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(divOp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Mixed Quiz & Learn Basics Quick Cards
        item {
            val mixedOp = operations[4]
            val mixedStars = (levelProgress[mixedOp.levelId]?.stars ?: 0L).toInt()
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = mixedOp.operation.softBg),
                border = BorderStroke(1.5.dp, mixedOp.operation.color.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onStartLevel(mixedOp) }
                    .testTag("play_mixed_quiz")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimalAvatar(species = mixedOp.animal, size = 54.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mixed Animal Challenge",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "All + − × ÷ questions together!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        StarRow(earnedStars = mixedStars, starSize = 18.dp)
                    }
                    Surface(
                        shape = CircleShape,
                        color = mixedOp.operation.color,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start Mixed Quiz", tint = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenLearn() }
                    .testTag("learn_basics_shortcut")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Learn How + − × ÷ Work With Animals",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleOperationCard(
    node: LevelNode,
    stars: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, node.operation.color.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("op_card_${node.operation.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(node.operation.color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = node.operation.symbol,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = node.operation.label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = node.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            StarRow(earnedStars = stars, starSize = 18.dp)
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
