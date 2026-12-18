package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AnimalSpecies
import com.example.model.UserProfileDto
import com.example.ui.components.AnimalAvatar
import com.example.ui.theme.ZooColors

@Composable
fun MiniGamesScreen(
    profile: UserProfileDto,
    onStartHippoBlitz: (Int) -> Unit,
    onStartFrogHop: (Int) -> Unit,
    onStartPairMatch: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val grade = profile.selectedClass.toInt().coerceIn(1, 5)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Animal Mini-Games",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Class $grade puzzles! Earn bonus acorns, beat your high score & unlock chest surprises.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Mini-Game High Score: ${profile.miniGameBestScore} pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            MiniGameHubCard(
                title = "Feed the Hungry Lion",
                description = "45-second fast MCQ snack blitz! Answer quick math snacks to feed Leo and build a 3x combo.",
                badgeText = "SPEED BLITZ",
                animal = AnimalSpecies.LION,
                accentColor = Color(0xFFF59E0B),
                softBg = Color(0xFFFEF3C7),
                icon = Icons.Rounded.Bolt,
                testTag = "play_hippo_blitz",
                onClick = { onStartHippoBlitz(grade) }
            )
        }

        item {
            MiniGameHubCard(
                title = "Frog Pond Hop",
                description = "Help Freddie Frog leap across 7 river lily pads by picking the right MCQ stepping stone!",
                badgeText = "STEPPING PUZZLE",
                animal = AnimalSpecies.FROG,
                accentColor = ZooColors.AdditionGreen,
                softBg = ZooColors.SoftGreenBg,
                icon = Icons.Rounded.Extension,
                testTag = "play_frog_hop",
                onClick = { onStartFrogHop(grade) }
            )
        }

        item {
            MiniGameHubCard(
                title = "Animal Pair Match",
                description = "Flip puzzle cards to match math equations like 3 × 4 with their golden answer 12!",
                badgeText = "MEMORY MATCH",
                animal = AnimalSpecies.OWL,
                accentColor = ZooColors.DivisionPurple,
                softBg = ZooColors.SoftPurpleBg,
                icon = Icons.Rounded.GridView,
                testTag = "play_pair_match",
                onClick = { onStartPairMatch(grade) }
            )
        }
    }
}

@Composable
private fun MiniGameHubCard(
    title: String,
    description: String,
    badgeText: String,
    animal: AnimalSpecies,
    accentColor: Color,
    softBg: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    AnimalAvatar(species = animal, size = 58.dp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = softBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                            Text(badgeText, style = MaterialTheme.typography.labelMedium, color = accentColor)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Play Now", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
