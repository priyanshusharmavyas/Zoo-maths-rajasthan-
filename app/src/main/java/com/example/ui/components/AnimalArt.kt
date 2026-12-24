package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimalSpecies
import com.example.ui.theme.ZooColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimalAvatar(
    species: AnimalSpecies,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isCelebrating: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = if (isCelebrating) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "animalCelebrateScale"
    )
    val jumpY by animateFloatAsState(
        targetValue = if (isCelebrating) -10f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "animalJump"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = jumpY
            }
            .semantics { contentDescription = species.displayName }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.36f

        when (species) {
            AnimalSpecies.LION -> {
                // Scalloped mane petals
                for (i in 0 until 10) {
                    val angle = (i * 36.0) * Math.PI / 180.0
                    val px = cx + (r * 0.88f) * cos(angle).toFloat()
                    val py = cy + (r * 0.88f) * sin(angle).toFloat()
                    drawCircle(Color(0xFFD97706), radius = r * 0.34f, center = Offset(px, py))
                }
                // Ears
                drawCircle(Color(0xFFF59E0B), radius = r * 0.25f, center = Offset(cx - r * 0.65f, cy - r * 0.62f))
                drawCircle(Color(0xFFF59E0B), radius = r * 0.25f, center = Offset(cx + r * 0.65f, cy - r * 0.62f))
                // Face
                drawCircle(Color(0xFFFBBF24), radius = r * 0.82f, center = Offset(cx, cy))
                // Snout
                drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.36f, cy + r * 0.02f), size = Size(r * 0.72f, r * 0.48f))
                drawAnimalFaceDetails(cx, cy, r, Color(0xFF78350F), isCelebrating)
            }

            AnimalSpecies.BUNNY -> {
                // Tall ears
                drawOval(Color(0xFFFDF2F8), topLeft = Offset(cx - r * 0.56f, cy - r * 1.25f), size = Size(r * 0.38f, r * 0.85f))
                drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx - r * 0.47f, cy - r * 1.12f), size = Size(r * 0.20f, r * 0.62f))
                drawOval(Color(0xFFFDF2F8), topLeft = Offset(cx + r * 0.18f, cy - r * 1.25f), size = Size(r * 0.38f, r * 0.85f))
                drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx + r * 0.27f, cy - r * 1.12f), size = Size(r * 0.20f, r * 0.62f))
                // Face
                drawCircle(Color(0xFFFFF1F2), radius = r * 0.82f, center = Offset(cx, cy + r * 0.12f))
                drawCircle(Color(0xFFFBCFE8), radius = r * 0.18f, center = Offset(cx - r * 0.46f, cy + r * 0.24f))
                drawCircle(Color(0xFFFBCFE8), radius = r * 0.18f, center = Offset(cx + r * 0.46f, cy + r * 0.24f))
                drawAnimalFaceDetails(cx, cy + r * 0.12f, r, Color(0xFFEC4899), isCelebrating)
            }

            AnimalSpecies.PANDA -> {
                // Black ears
                drawCircle(Color(0xFF1E293B), radius = r * 0.28f, center = Offset(cx - r * 0.68f, cy - r * 0.62f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.28f, center = Offset(cx + r * 0.68f, cy - r * 0.62f))
                // White face
                drawCircle(Color(0xFFFFFFFF), radius = r * 0.85f, center = Offset(cx, cy))
                // Eye patches
                drawOval(Color(0xFF1E293B), topLeft = Offset(cx - r * 0.56f, cy - r * 0.28f), size = Size(r * 0.38f, r * 0.42f))
                drawOval(Color(0xFF1E293B), topLeft = Offset(cx + r * 0.18f, cy - r * 0.28f), size = Size(r * 0.38f, r * 0.42f))
                // White eye shines
                drawCircle(Color.White, radius = r * 0.09f, center = Offset(cx - r * 0.34f, cy - r * 0.10f))
                drawCircle(Color.White, radius = r * 0.09f, center = Offset(cx + r * 0.34f, cy - r * 0.10f))
                // Nose & smile
                drawOval(Color(0xFF1E293B), topLeft = Offset(cx - r * 0.14f, cy + r * 0.12f), size = Size(r * 0.28f, r * 0.18f))
                drawArc(
                    color = Color(0xFF1E293B),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.24f, cy + r * 0.22f),
                    size = Size(r * 0.48f, r * 0.26f),
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
                )
            }

            AnimalSpecies.FROG -> {
                // Big pop-up eye bumps
                drawCircle(Color(0xFF10B981), radius = r * 0.34f, center = Offset(cx - r * 0.48f, cy - r * 0.56f))
                drawCircle(Color(0xFF10B981), radius = r * 0.34f, center = Offset(cx + r * 0.48f, cy - r * 0.56f))
                drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx - r * 0.48f, cy - r * 0.56f))
                drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx + r * 0.48f, cy - r * 0.56f))
                drawCircle(Color(0xFF064E3B), radius = r * 0.11f, center = Offset(cx - r * 0.48f, cy - r * 0.56f))
                drawCircle(Color(0xFF064E3B), radius = r * 0.11f, center = Offset(cx + r * 0.48f, cy - r * 0.56f))
                // Wide head
                drawOval(Color(0xFF34D399), topLeft = Offset(cx - r * 0.92f, cy - r * 0.48f), size = Size(r * 1.84f, r * 1.32f))
                // Rosy cheeks
                drawCircle(Color(0xFFFDA4AF), radius = r * 0.16f, center = Offset(cx - r * 0.56f, cy + r * 0.18f))
                drawCircle(Color(0xFFFDA4AF), radius = r * 0.16f, center = Offset(cx + r * 0.56f, cy + r * 0.18f))
                // Happy frog smile
                drawArc(
                    color = Color(0xFF064E3B),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.46f, cy + r * 0.06f),
                    size = Size(r * 0.92f, r * 0.44f),
                    style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                )
            }

            AnimalSpecies.ELEPHANT -> {
                // Big floppy ears
                drawOval(Color(0xFF60A5FA), topLeft = Offset(cx - r * 1.25f, cy - r * 0.52f), size = Size(r * 0.72f, r * 1.10f))
                drawOval(Color(0xFFFBCFE8), topLeft = Offset(cx - r * 1.12f, cy - r * 0.34f), size = Size(r * 0.44f, r * 0.74f))
                drawOval(Color(0xFF60A5FA), topLeft = Offset(cx + r * 0.53f, cy - r * 0.52f), size = Size(r * 0.72f, r * 1.10f))
                drawOval(Color(0xFFFBCFE8), topLeft = Offset(cx + r * 0.68f, cy - r * 0.34f), size = Size(r * 0.44f, r * 0.74f))
                // Head
                drawCircle(Color(0xFF93C5FD), radius = r * 0.78f, center = Offset(cx, cy))
                // Cute trunk
                drawRoundRect(
                    color = Color(0xFF60A5FA),
                    topLeft = Offset(cx - r * 0.16f, cy + r * 0.08f),
                    size = Size(r * 0.32f, r * 0.76f),
                    cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
                )
                drawAnimalFaceDetails(cx, cy - r * 0.08f, r * 0.92f, Color(0xFF1E3A8A), isCelebrating, drawNose = false)
            }

            AnimalSpecies.MONKEY -> {
                // Side ears
                drawCircle(Color(0xFF92400E), radius = r * 0.30f, center = Offset(cx - r * 0.84f, cy - r * 0.04f))
                drawCircle(Color(0xFFFDE68A), radius = r * 0.18f, center = Offset(cx - r * 0.84f, cy - r * 0.04f))
                drawCircle(Color(0xFF92400E), radius = r * 0.30f, center = Offset(cx + r * 0.84f, cy - r * 0.04f))
                drawCircle(Color(0xFFFDE68A), radius = r * 0.18f, center = Offset(cx + r * 0.84f, cy - r * 0.04f))
                // Brown head
                drawCircle(Color(0xFFB45309), radius = r * 0.80f, center = Offset(cx, cy))
                // Tan face mask
                drawOval(Color(0xFFFDE68A), topLeft = Offset(cx - r * 0.56f, cy - r * 0.10f), size = Size(r * 1.12f, r * 0.76f))
                drawCircle(Color(0xFFFDE68A), radius = r * 0.28f, center = Offset(cx - r * 0.26f, cy - r * 0.20f))
                drawCircle(Color(0xFFFDE68A), radius = r * 0.28f, center = Offset(cx + r * 0.26f, cy - r * 0.20f))
                drawAnimalFaceDetails(cx, cy, r, Color(0xFF451A03), isCelebrating)
            }

            AnimalSpecies.OWL -> {
                // Ear tufts
                val leftTuft = Path().apply {
                    moveTo(cx - r * 0.65f, cy - r * 0.48f)
                    lineTo(cx - r * 0.82f, cy - r * 0.96f)
                    lineTo(cx - r * 0.28f, cy - r * 0.72f)
                    close()
                }
                val rightTuft = Path().apply {
                    moveTo(cx + r * 0.65f, cy - r * 0.48f)
                    lineTo(cx + r * 0.82f, cy - r * 0.96f)
                    lineTo(cx + r * 0.28f, cy - r * 0.72f)
                    close()
                }
                drawPath(leftTuft, Color(0xFF6D28D9))
                drawPath(rightTuft, Color(0xFF6D28D9))
                // Body/head
                drawCircle(Color(0xFF8B5CF6), radius = r * 0.82f, center = Offset(cx, cy))
                // Big owl eyes
                drawCircle(Color.White, radius = r * 0.34f, center = Offset(cx - r * 0.34f, cy - r * 0.08f))
                drawCircle(Color.White, radius = r * 0.34f, center = Offset(cx + r * 0.34f, cy - r * 0.08f))
                drawCircle(Color(0xFF1E1B4B), radius = r * 0.16f, center = Offset(cx - r * 0.34f, cy - r * 0.08f))
                drawCircle(Color(0xFF1E1B4B), radius = r * 0.16f, center = Offset(cx + r * 0.34f, cy - r * 0.08f))
                // Golden beak
                val beak = Path().apply {
                    moveTo(cx - r * 0.16f, cy + r * 0.12f)
                    lineTo(cx + r * 0.16f, cy + r * 0.12f)
                    lineTo(cx, cy + r * 0.38f)
                    close()
                }
                drawPath(beak, Color(0xFFFBBF24))
            }

            AnimalSpecies.ZEBRA -> {
                // Ears
                drawOval(Color(0xFF334155), topLeft = Offset(cx - r * 0.68f, cy - r * 1.05f), size = Size(r * 0.34f, r * 0.60f))
                drawOval(Color(0xFF334155), topLeft = Offset(cx + r * 0.34f, cy - r * 1.05f), size = Size(r * 0.34f, r * 0.60f))
                // Head
                drawCircle(Color(0xFFF8FAFC), radius = r * 0.82f, center = Offset(cx, cy))
                // Stripes on forehead
                drawRoundRect(
                    Color(0xFF1E293B),
                    topLeft = Offset(cx - r * 0.10f, cy - r * 0.78f),
                    size = Size(r * 0.20f, r * 0.38f),
                    cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
                )
                drawRoundRect(
                    Color(0xFF1E293B),
                    topLeft = Offset(cx - r * 0.44f, cy - r * 0.64f),
                    size = Size(r * 0.16f, r * 0.30f),
                    cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                )
                drawRoundRect(
                    Color(0xFF1E293B),
                    topLeft = Offset(cx + r * 0.28f, cy - r * 0.64f),
                    size = Size(r * 0.16f, r * 0.30f),
                    cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                )
                // Snout
                drawOval(Color(0xFFE2E8F0), topLeft = Offset(cx - r * 0.38f, cy + r * 0.12f), size = Size(r * 0.76f, r * 0.46f))
                drawAnimalFaceDetails(cx, cy, r, Color(0xFF0F172A), isCelebrating)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnimalFaceDetails(
    cx: Float,
    cy: Float,
    r: Float,
    noseColor: Color,
    happyEyes: Boolean,
    drawNose: Boolean = true
) {
    val eyeColor = Color(0xFF1E293B)
    if (happyEyes) {
        drawArc(
            color = eyeColor,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.46f, cy - r * 0.24f),
            size = Size(r * 0.26f, r * 0.20f),
            style = Stroke(width = size.width * 0.045f, cap = StrokeCap.Round)
        )
        drawArc(
            color = eyeColor,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx + r * 0.20f, cy - r * 0.24f),
            size = Size(r * 0.26f, r * 0.20f),
            style = Stroke(width = size.width * 0.045f, cap = StrokeCap.Round)
        )
    } else {
        drawCircle(eyeColor, radius = r * 0.11f, center = Offset(cx - r * 0.32f, cy - r * 0.16f))
        drawCircle(eyeColor, radius = r * 0.11f, center = Offset(cx + r * 0.32f, cy - r * 0.16f))
        drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx - r * 0.35f, cy - r * 0.19f))
        drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx + r * 0.29f, cy - r * 0.19f))
    }
    if (drawNose) {
        drawOval(noseColor, topLeft = Offset(cx - r * 0.12f, cy + r * 0.04f), size = Size(r * 0.24f, r * 0.15f))
    }
    drawArc(
        color = eyeColor,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.24f, cy + r * 0.18f),
        size = Size(r * 0.48f, r * 0.24f),
        style = Stroke(width = size.width * 0.04f, cap = StrokeCap.Round)
    )
}

@Composable
fun ChunkyMcqButton(
    text: String,
    containerColor: Color,
    shadowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isCorrectHighlight: Boolean = false,
    isWrongHighlight: Boolean = false,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val effectiveBg = when {
        isCorrectHighlight -> ZooColors.AdditionGreen
        isWrongHighlight -> ZooColors.SubtractionCoral
        else -> containerColor
    }
    val effectiveShadow = when {
        isCorrectHighlight -> ZooColors.AdditionGreenShadow
        isWrongHighlight -> ZooColors.SubtractionCoralShadow
        else -> shadowColor
    }

    val yOffset by animateFloatAsState(
        targetValue = if (isPressed) 5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "mcqPressOffset"
    )

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(isWrongHighlight) {
        if (isWrongHighlight) {
            for (dx in listOf(-12f, 12f, -8f, 8f, 0f)) {
                shakeAnim.animateTo(dx, animationSpec = tween(45))
            }
        }
    }

    Box(
        modifier = modifier
            .height(84.dp)
            .graphicsLayer { translationX = shakeAnim.value }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        // 3D bottom ledge
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 6.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(effectiveShadow)
        )
        // Tactile face
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(0, yOffset.roundToInt()) }
                .clip(RoundedCornerShape(24.dp))
                .background(effectiveBg)
                .border(2.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val fontSize = when {
                text.length >= 5 -> 24.sp
                text.length >= 4 -> 27.sp
                else -> 32.sp
            }
            Text(
                text = text,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = fontSize),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StarRow(
    earnedStars: Int,
    maxStars: Int = 3,
    starSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxStars) { idx ->
            val filled = idx < earnedStars
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = if (filled) "Earned star" else "Empty star",
                tint = if (filled) ZooColors.StarYellow else Color(0xFFD6CEC0),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val particles = remember(triggerKey) {
        val palette = listOf(
            ZooColors.StarYellow,
            ZooColors.AdditionGreen,
            ZooColors.SkyBlue,
            ZooColors.SubtractionCoral,
            ZooColors.DivisionPurple
        )
        List(26) { i ->
            ConfettiParticle(
                angle = Random.nextFloat() * 360f,
                speed = 160f + Random.nextFloat() * 340f,
                size = 8f + Random.nextFloat() * 10f,
                color = palette[i % palette.size]
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
        }
    }

    if (triggerKey > 0 && progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val t = progress.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            for (p in particles) {
                val rad = Math.toRadians(p.angle.toDouble())
                val dist = p.speed * t
                val x = cx + (dist * cos(rad)).toFloat()
                val y = cy + (dist * sin(rad)).toFloat() + (t * t * 140f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size * (1f - t * 0.35f),
                    center = Offset(x, y)
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color
)
