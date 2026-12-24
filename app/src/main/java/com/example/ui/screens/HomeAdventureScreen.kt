package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.curriculum.MathCurriculumEngine
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppLanguage
import com.example.model.AnimalSpecies
import com.example.model.LevelNode
import com.example.model.LevelProgressDto
import com.example.model.MathOperation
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
    onToggleLanguage: () -> Unit,
    onOpenLearn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val selectedGrade = profile.selectedClass.toInt().coerceIn(1, 5)
    val operations = MathCurriculumEngine.levelsForClass(selectedGrade)
    val activeBuddy = AnimalSpecies.fromId(profile.activeAnimalId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Simple Top Header with one-tap EN / हिं toggle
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
                            text = AppStrings.hiGreeting(lang, profile.displayName),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.animalCheer(lang, activeBuddy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Instant Language Toggle Button (EN <-> हिं)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (lang == AppLanguage.HINDI) {
                            Color(0xFFFFEDD5)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        border = BorderStroke(
                            1.5.dp,
                            if (lang == AppLanguage.HINDI) Color(0xFFF59E0B) else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onToggleLanguage() }
                            .semantics { contentDescription = AppStrings.switchLangContentDesc(lang) }
                            .testTag("language_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = if (lang == AppLanguage.HINDI) Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (lang == AppLanguage.HINDI) "EN" else "हिं",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (lang == AppLanguage.HINDI) Color(0xFFB45309) else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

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
                            contentDescription = if (profile.soundEnabled) {
                                AppStrings.soundMute(lang)
                            } else {
                                AppStrings.soundUnmute(lang)
                            },
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Compact Stars & Acorns Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatBadge(
                    icon = Icons.Rounded.Star,
                    label = "${profile.totalStars} ${AppStrings.statStars(lang)}",
                    tint = ZooColors.StarYellow,
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    icon = Icons.Rounded.Spa,
                    label = "${profile.acorns} ${if (lang == AppLanguage.HINDI) "अखरोट" else "Acorns"}",
                    tint = ZooColors.AcornBrown,
                    bg = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Class 1 to 5 Selector Pills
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
                                text = AppStrings.classTitle(lang, gradeItem.grade),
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
                        .height(108.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_safari),
                        contentDescription = AppStrings.classMathTitle(lang, selectedGrade),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.70f),
                                        Color.Black.copy(alpha = 0.18f)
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
                            text = AppStrings.classMathTitle(lang, selectedGrade),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = AppStrings.tapTopicSubtitle(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                    }
                }
            }
        }

        // 4 Simple Operation Cards in 2x2 Grid with friendly animal buddies (No Levels!)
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
                        mascot = AnimalSpecies.BUNNY,
                        stars = (levelProgress[addOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(addOp) },
                        modifier = Modifier.weight(1f)
                    )
                    SimpleOperationCard(
                        node = subOp,
                        mascot = AnimalSpecies.MONKEY,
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
                        mascot = AnimalSpecies.OWL,
                        stars = (levelProgress[mulOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(mulOp) },
                        modifier = Modifier.weight(1f)
                    )
                    SimpleOperationCard(
                        node = divOp,
                        mascot = AnimalSpecies.PANDA,
                        stars = (levelProgress[divOp.levelId]?.stars ?: 0L).toInt(),
                        onClick = { onStartLevel(divOp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Mixed Quiz Card
        item {
            val mixedOp = operations[4]
            val mixedStars = (levelProgress[mixedOp.levelId]?.stars ?: 0L).toInt()
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = mixedOp.operation.softBg),
                border = BorderStroke(1.8.dp, mixedOp.operation.color.copy(alpha = 0.55f)),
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
                            text = AppStrings.mixedChallengeTitle(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = AppStrings.opSubtitle(lang, MathOperation.MIXED, selectedGrade),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        StarRow(earnedStars = mixedStars, starSize = 18.dp)
                    }
                    Surface(
                        shape = CircleShape,
                        color = mixedOp.operation.color,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = AppStrings.mixedChallengeTitle(lang),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Learn + Tables Shortcut
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenLearn() }
                    .testTag("learn_basics_shortcut")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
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
                        text = AppStrings.learnWithAnimalsBtn(lang),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleOperationCard(
    node: LevelNode,
    mascot: AnimalSpecies,
    stars: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "opCardScale"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, node.operation.color.copy(alpha = 0.50f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = node.operation.color),
                onClick = onClick
            )
            .testTag("op_card_${node.operation.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(node.operation.softBg.copy(alpha = 0.30f))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(node.operation.color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = node.operation.symbol,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                AnimalAvatar(species = mascot, size = 38.dp)
            }
            Text(
                text = AppStrings.opLabel(lang, node.operation),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = AppStrings.opSubtitle(lang, node.operation, node.classGrade),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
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
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
